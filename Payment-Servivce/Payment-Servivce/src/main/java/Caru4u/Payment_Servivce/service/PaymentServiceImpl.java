
package Caru4u.Payment_Servivce.service;

import Caru4u.Payment_Servivce.dto.CreatePaymentRequest;
import Caru4u.Payment_Servivce.dto.CreatePaymentResponse;
import Caru4u.Payment_Servivce.dto.VerifyPaymentRequest;
import Caru4u.Payment_Servivce.entity.Payment;
import Caru4u.Payment_Servivce.kafka.PaymentEventProducer;
import Caru4u.Payment_Servivce.repository.PaymentRepository;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import lombok.RequiredArgsConstructor;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final RazorpayClient razorpayClient;
    private final PaymentRepository paymentRepository;
    private final PaymentEventProducer paymentEventProducer;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    // =========================================================
    // CREATE PAYMENT
    // =========================================================

    @Override
    @Transactional
    public CreatePaymentResponse createPayment(
            CreatePaymentRequest request) throws Exception {

        if (request == null ||
                request.getOrderId() == null ||
                request.getCustomerId() == null ||
                request.getAmount() == null) {

            throw new IllegalArgumentException(
                    "Order ID, Customer ID and amount are required"
            );
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        // INR -> Paise
        long amountInPaise = request.getAmount()
                .multiply(BigDecimal.valueOf(100))
                .longValueExact();

        // Create Razorpay order
        JSONObject orderRequest = new JSONObject();

        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put(
                "receipt",
                "CARU4U_" + request.getOrderId()
        );

        Order razorpayOrder =
                razorpayClient.orders.create(orderRequest);

        String razorpayOrderId = razorpayOrder.get("id");

        LocalDateTime now = LocalDateTime.now();

        // Save payment
        Payment payment = Payment.builder()
                .customerId(request.getCustomerId())
                .orderId(request.getOrderId())
                .amount(request.getAmount())
                .currency("INR")
                .razorpayOrderId(razorpayOrderId)
                .status("CREATED")
                .createdAt(now)
                .updatedAt(now)
                .build();

        payment = paymentRepository.saveAndFlush(payment);

        return CreatePaymentResponse.builder()
                .paymentId(payment.getId())
                .razorpayOrderId(razorpayOrderId)
                .keyId(keyId)
                .amount(amountInPaise)
                .currency("INR")
                .status("CREATED")
                .build();
    }

    // =========================================================
    // VERIFY PAYMENT
    // =========================================================

    @Override
    @Transactional
    public String verifyPayment(
            VerifyPaymentRequest request) throws Exception {

        if (request == null ||
                request.getRazorpayOrderId() == null ||
                request.getRazorpayPaymentId() == null ||
                request.getRazorpaySignature() == null) {

            throw new IllegalArgumentException(
                    "Razorpay payment details are required"
            );
        }

        Payment payment = paymentRepository
                .findByRazorpayOrderId(
                        request.getRazorpayOrderId()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Payment not found"
                        )
                );

        // Verify signature
        JSONObject attributes = new JSONObject();

        attributes.put(
                "razorpay_order_id",
                request.getRazorpayOrderId()
        );

        attributes.put(
                "razorpay_payment_id",
                request.getRazorpayPaymentId()
        );

        attributes.put(
                "razorpay_signature",
                request.getRazorpaySignature()
        );

        boolean valid = Utils.verifyPaymentSignature(
                attributes,
                keySecret
        );

        if (!valid) {
            throw new SecurityException(
                    "Invalid Razorpay signature"
            );
        }

        // Fetch payment details directly from Razorpay
        com.razorpay.Payment razorpayPayment =
                razorpayClient.payments.fetch(
                        request.getRazorpayPaymentId()
                );

        String gatewayOrderId =
                razorpayPayment.get("order_id");

        String gatewayStatus =
                razorpayPayment.get("status");

        String gatewayCurrency =
                razorpayPayment.get("currency");

        Number gatewayAmount =
                razorpayPayment.get("amount");

        long expectedAmount = payment.getAmount()
                .multiply(BigDecimal.valueOf(100))
                .longValueExact();

        // Validate Razorpay order
        if (!payment.getRazorpayOrderId()
                .equals(gatewayOrderId)) {

            throw new SecurityException(
                    "Razorpay order ID mismatch"
            );
        }

        // Validate amount
        if (gatewayAmount == null ||
                gatewayAmount.longValue() != expectedAmount) {

            throw new SecurityException(
                    "Payment amount mismatch"
            );
        }

        // Validate currency
        if (!"INR".equals(gatewayCurrency)) {
            throw new SecurityException(
                    "Invalid payment currency"
            );
        }

        // Validate payment status
        if (!"captured".equalsIgnoreCase(gatewayStatus)) {
            throw new IllegalStateException(
                    "Payment has not been captured"
            );
        }

        // Prevent duplicate updates
        if ("PAID".equals(payment.getStatus())) {

            if (!request.getRazorpayPaymentId()
                    .equals(payment.getRazorpayPaymentId())) {

                throw new SecurityException(
                        "Payment ID mismatch"
                );
            }

            return "Payment already verified";
        }

        // Update payment
        payment.setRazorpayPaymentId(
                request.getRazorpayPaymentId()
        );

        payment.setStatus("PAID");
        payment.setUpdatedAt(LocalDateTime.now());

        paymentRepository.saveAndFlush(payment);

        // Publish payment success to Kafka
        paymentEventProducer.paymentSuccess(
                payment.getOrderId(),
                payment.getRazorpayPaymentId()
        );

        return "Payment verified successfully";
    }
}
