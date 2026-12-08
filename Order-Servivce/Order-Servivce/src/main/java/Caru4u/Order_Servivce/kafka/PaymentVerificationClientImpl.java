
package Caru4u.Order_Servivce.kafka;

import Caru4u.Order_Servivce.entity.Order;
import Caru4u.Order_Servivce.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentVerificationClientImpl
        implements PaymentVerificationClient {

    private final OrderRepository orderRepository;
    private final RestClient.Builder restClientBuilder;

    @Value("${caru4u.payment-service.url}")
    private String paymentServiceUrl;

    @Value("${caru4u.internal-api-token}")
    private String internalApiToken;

    @Override
    public boolean isPaymentCapturedForOrder(
            Long orderId,
            String razorpayPaymentId) {

        if (orderId == null ||
                razorpayPaymentId == null ||
                razorpayPaymentId.isBlank()) {
            return false;
        }

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        PaymentStatusResponse payment =
                restClientBuilder.build()
                        .get()
                        .uri(paymentServiceUrl
                                + "/internal/payments/"
                                + orderId)
                        .header(
                                HttpHeaders.AUTHORIZATION,
                                "Bearer " + internalApiToken
                        )
                        .retrieve()
                        .body(PaymentStatusResponse.class);

        if (payment == null) {
            return false;
        }

        return orderId.equals(payment.orderId())
                && order.getCustomerId()
                .equals(payment.customerId())
                && razorpayPaymentId.equals(
                payment.razorpayPaymentId())
                && "PAID".equals(payment.status())
                && "INR".equals(payment.currency())
                && order.getTotal().compareTo(
                payment.amount()) == 0;
    }

    public record PaymentStatusResponse(
            Long orderId,
            Long customerId,
            BigDecimal amount,
            String currency,
            String status,
            String razorpayPaymentId
    ) {
    }
}
