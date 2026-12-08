
package Caru4u.Order_Servivce.services;

import Caru4u.Order_Servivce.client.CartClient;
import Caru4u.Order_Servivce.client.CustomerClient;

import Caru4u.Order_Servivce.dto.AddressResponse;
import Caru4u.Order_Servivce.dto.CartItemResponse;
import Caru4u.Order_Servivce.dto.CartResponse;
import Caru4u.Order_Servivce.dto.CheckoutItemResponse;
import Caru4u.Order_Servivce.dto.CheckoutResponse;
import Caru4u.Order_Servivce.dto.PlaceOrderRequest;
import Caru4u.Order_Servivce.dto.PlaceOrderResponse;

import Caru4u.Order_Servivce.entity.Order;
import Caru4u.Order_Servivce.entity.OrderItem;
import Caru4u.Order_Servivce.entity.OrderStatus;

import Caru4u.Order_Servivce.kafka.OrderEventProducer;
import Caru4u.Order_Servivce.kafka.OrderPlacedEvent;

import Caru4u.Order_Servivce.repository.OrderRepository;
import Caru4u.Order_Servivce.repository.OrderItemRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {

    private final CartClient cartClient;
    private final CustomerClient customerClient;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderEventProducer orderEventProducer;

    // =========================================================
    // GET CHECKOUT DETAILS
    // =========================================================

    @Override
    public CheckoutResponse getCheckout(
            Long customerId,
            String authorization) {

        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer ID is required"
            );
        }

        // 1. Get customer cart
        CartResponse cart =
                cartClient.getCart(authorization);

        if (cart == null) {
            throw new IllegalStateException(
                    "Cart not found"
            );
        }

        if (cart.getItems() == null ||
                cart.getItems().isEmpty()) {
            throw new IllegalStateException(
                    "Cart is empty"
            );
        }

        // 2. Verify cart ownership
        if (cart.getCustomerId() == null ||
                !customerId.equals(cart.getCustomerId())) {

            throw new SecurityException(
                    "Cart does not belong to authenticated customer"
            );
        }

        // 3. Get customer address
        AddressResponse address =
                customerClient.getAddress(authorization);

        if (address == null) {
            throw new IllegalStateException(
                    "Customer address not found"
            );
        }

        // 4. Verify address ownership
        if (address.getCustomerId() == null ||
                !customerId.equals(address.getCustomerId())) {

            throw new SecurityException(
                    "Address does not belong to authenticated customer"
            );
        }

        // 5. Validate apartment
        if (address.getApartmentOrVillaId() == null) {
            throw new IllegalStateException(
                    "Apartment/Villa is not configured"
            );
        }

        // 6. Convert cart items into checkout items
        List<CheckoutItemResponse> items =
                cart.getItems()
                        .stream()
                        .map(item -> {

                            if (item.getTotalPrice() == null ||
                                    item.getTotalPrice()
                                            .compareTo(BigDecimal.ZERO) < 0) {
                                throw new IllegalStateException(
                                        "Invalid cart item price"
                                );
                            }

                            return CheckoutItemResponse.builder()
                                    .cartItemId(item.getCartItemId())
                                    .productId(item.getProductId())
                                    .packageId(item.getPackageId())
                                    .productName(item.getProductName())
                                    .packageName(item.getPackageName())
                                    .vehicleType(item.getVehicleType())
                                    .frequency(item.getFrequency())
                                    .quantity(item.getQuantity())
                                    .unitPrice(item.getUnitPrice())
                                    .totalPrice(item.getTotalPrice())
                                    .build();
                        })
                        .toList();

        // 7. Calculate subtotal
        BigDecimal subtotal = cart.getItems()
                .stream()
                .map(CartItemResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 8. Calculate discount
        BigDecimal discount =
                cart.getDiscount() == null
                        ? BigDecimal.ZERO
                        : cart.getDiscount();

        if (discount.compareTo(BigDecimal.ZERO) < 0 ||
                discount.compareTo(subtotal) > 0) {

            throw new IllegalStateException(
                    "Invalid cart discount"
            );
        }

        // 9. Calculate total
        BigDecimal total = subtotal.subtract(discount);

        // 10. Return checkout response
        return CheckoutResponse.builder()
                .cartId(cart.getCartId())
                .customerId(customerId)
                .address(address)
                .items(items)
                .itemCount(items.size())
                .subtotal(subtotal)
                .discount(discount)
                .total(total)
                .build();
    }

    // =========================================================
    // PLACE ORDER
    // =========================================================

    @Override
    @Transactional
    public PlaceOrderResponse placeOrder(
            Long customerId,
            String authorization,
            PlaceOrderRequest request) {

        // 1. Validate request
        if (request == null) {
            throw new IllegalArgumentException(
                    "Place order request is required"
            );
        }

        if (request.getPreferredDate() == null) {
            throw new IllegalArgumentException(
                    "Preferred date is required"
            );
        }

        if (request.getPreferredDate()
                .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Preferred date cannot be in the past"
            );
        }

        if (request.getPreferredTime() == null ||
                request.getPreferredTime().isBlank()) {

            throw new IllegalArgumentException(
                    "Preferred time is required"
            );
        }

        if (request.getPaymentMethod() == null) {
            throw new IllegalArgumentException(
                    "Payment method is required"
            );
        }

        // 2. Fetch trusted checkout details
        CheckoutResponse checkout =
                getCheckout(customerId, authorization);

        if (checkout.getTotal() == null ||
                checkout.getTotal()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalStateException(
                    "Order total must be greater than zero"
            );
        }

        AddressResponse address =
                checkout.getAddress();

        // 3. Create order
        LocalDateTime now = LocalDateTime.now();

        Order order = new Order();

        order.setCustomerId(customerId);

        order.setAddressId(
                address.getApartmentOrVillaId()
        );

        order.setPreferredDate(
                request.getPreferredDate()
        );

        order.setPreferredTime(
                request.getPreferredTime()
        );

        order.setPaymentMethod(
                request.getPaymentMethod()
        );

        order.setSubtotal(
                checkout.getSubtotal()
        );

        order.setDiscount(
                checkout.getDiscount()
        );

        order.setTotal(
                checkout.getTotal()
        );

        // Important: payment not yet completed
        order.setStatus(
                OrderStatus.PAYMENT_PENDING
        );

        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        // 4. Save order
        Order savedOrder =
                orderRepository.save(order);

        // 5. Save order items
        for (CheckoutItemResponse item : checkout.getItems()) {

            OrderItem orderItem = new OrderItem();

            orderItem.setOrderId(
                    savedOrder.getId()
            );

            orderItem.setProductId(
                    item.getProductId()
            );

            orderItem.setPackageId(
                    item.getPackageId()
            );

            orderItem.setProductName(
                    item.getProductName()
            );

            orderItem.setPackageName(
                    item.getPackageName()
            );

            orderItem.setVehicleType(
                    item.getVehicleType()
            );

            orderItem.setFrequency(
                    item.getFrequency()
            );

            orderItem.setQuantity(
                    item.getQuantity()
            );

            orderItem.setUnitPrice(
                    item.getUnitPrice()
            );

            orderItem.setTotalPrice(
                    item.getTotalPrice()
            );

            orderItemRepository.save(orderItem);
        }

        // 6. Create order event
        OrderPlacedEvent event = new OrderPlacedEvent(
                savedOrder.getId(),
                savedOrder.getCustomerId(),
                savedOrder.getTotal(),
                savedOrder.getStatus().name(),
                savedOrder.getCreatedAt()
        );

        // 7. Publish Kafka event
        // This represents order creation, NOT successful payment.
        orderEventProducer.send(event);

        // Do not activate subscriptions here.
        // Do not clear cart before successful payment.

        // 8. Return response
        return new PlaceOrderResponse(
                savedOrder.getId(),
                savedOrder.getStatus(),
                savedOrder.getTotal(),
                "Order created. Complete payment to confirm."
        );
    }
}
