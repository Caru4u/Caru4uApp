
package Caru4u.Order_Servivce.services;

import Caru4u.Order_Servivce.entity.Order;
import Caru4u.Order_Servivce.entity.OrderItem;
import Caru4u.Order_Servivce.entity.OrderStatus;
import Caru4u.Order_Servivce.entity.Subscription;
import Caru4u.Order_Servivce.entity.SubscriptionStatus;
import Caru4u.Order_Servivce.entity.SubscriptionWash;

import Caru4u.Order_Servivce.repository.OrderRepository;
import Caru4u.Order_Servivce.repository.OrderItemRepository;
import Caru4u.Order_Servivce.repository.SubscriptionRepository;
import Caru4u.Order_Servivce.repository.SubscriptionWashRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubscriptionActivationService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionWashRepository washRepository;

    // =====================================================
    // ACTIVATE SUBSCRIPTION AFTER VERIFIED PAYMENT
    // =====================================================

    @Transactional
    public void activateSubscription(Long orderId) {

        if (orderId == null) {
            throw new IllegalArgumentException(
                    "Order ID is required"
            );
        }

        // 1. Fetch order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Order not found: " + orderId
                        )
                );

        // Only call this from a trusted payment-success handler.
        // Do not expose this method through an unauthenticated API.

        // 2. Prevent duplicate subscriptions
        if (subscriptionRepository.findByOrderId(orderId)
                .isPresent()) {
            return;
        }

        // 3. Fetch order items
        List<OrderItem> items =
                orderItemRepository.findByOrderId(orderId);

        if (items == null || items.isEmpty()) {
            throw new IllegalStateException(
                    "No order items found for order: " + orderId
            );
        }

        // Current schema allows one subscription per order
        if (items.size() != 1) {
            throw new IllegalStateException(
                    "Only one subscription item per order is supported"
            );
        }

        OrderItem item = items.get(0);

        if (item.getQuantity() == null ||
                item.getQuantity() != 1) {
            throw new IllegalStateException(
                    "Subscription quantity must be exactly 1"
            );
        }

        // 4. Determine subscription period
        LocalDate startDate = order.getPreferredDate();

        if (startDate == null) {
            throw new IllegalStateException(
                    "Preferred start date is missing"
            );
        }

        LocalDate endDate =
                startDate.plusMonths(1).minusDays(1);

        // 5. Determine subscription status
        SubscriptionStatus subscriptionStatus;

        if (startDate.isAfter(LocalDate.now())) {
            subscriptionStatus = SubscriptionStatus.UPCOMING;
        } else {
            subscriptionStatus = SubscriptionStatus.ACTIVE;
        }

        // 6. Create subscription
        Subscription subscription = new Subscription();

        subscription.setOrderId(order.getId());
        subscription.setCustomerId(order.getCustomerId());

        subscription.setProductName(item.getProductName());
        subscription.setPackageName(item.getPackageName());
        subscription.setVehicleType(item.getVehicleType());
        subscription.setFrequency(item.getFrequency());

        subscription.setStartDate(startDate);
        subscription.setEndDate(endDate);

        // FIX: SubscriptionStatus enum
        subscription.setStatus(subscriptionStatus);

        // FIX: paymentStatus is String
        subscription.setPaymentStatus("PAID");

        subscription.setAmount(item.getTotalPrice());
        subscription.setCreatedAt(LocalDateTime.now());

        Subscription savedSubscription =
                subscriptionRepository.saveAndFlush(subscription);

        // 7. Generate wash schedule
        int intervalDays =
                getWashIntervalDays(item.getFrequency());

        LocalDate scheduledDate = startDate;

        while (!scheduledDate.isAfter(endDate)) {

            SubscriptionWash wash = new SubscriptionWash();

            wash.setSubscriptionId(savedSubscription.getId());
            wash.setScheduledDate(scheduledDate);
            wash.setCompleted(false);
            wash.setCompletedAt(null);

            washRepository.save(wash);

            scheduledDate =
                    scheduledDate.plusDays(intervalDays);
        }

        // 8. Confirm order
        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());

        orderRepository.save(order);
    }

    // =====================================================
    // FREQUENCY RULES
    // =====================================================

    private int getWashIntervalDays(String frequency) {

        if (frequency == null || frequency.isBlank()) {
            throw new IllegalArgumentException(
                    "Wash frequency is required"
            );
        }

        String value = frequency.trim();

        if ("Daily".equalsIgnoreCase(value)) {
            return 1;
        }

        if ("Alternate Days".equalsIgnoreCase(value)
                || "Alternate Day".equalsIgnoreCase(value)) {
            return 2;
        }

        if ("Weekly".equalsIgnoreCase(value)) {
            return 7;
        }

        throw new IllegalArgumentException(
                "Unsupported wash frequency: " + frequency
        );
    }
}
