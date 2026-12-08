
package Caru4u.Order_Servivce.services;

import Caru4u.Order_Servivce.dto.*;
import Caru4u.Order_Servivce.entity.*;
import Caru4u.Order_Servivce.repository.*;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionWashRepository washRepository;

    // =====================================================
    // 1. GET ALL SUBSCRIPTIONS OF LOGGED-IN CUSTOMER
    // =====================================================

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getMySubscriptions(
            Long customerId) {

        if (customerId == null) {
            throw new IllegalArgumentException(
                    "Customer ID is required"
            );
        }

        return subscriptionRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // =====================================================
    // 2. GET SINGLE SUBSCRIPTION DETAILS
    // =====================================================

    @Transactional(readOnly = true)
    public SubscriptionDetailsResponse getDetails(
            Long subscriptionId,
            Long customerId) {

        if (subscriptionId == null || customerId == null) {
            throw new IllegalArgumentException(
                    "Subscription ID and Customer ID are required"
            );
        }

        Subscription subscription = subscriptionRepository
                .findByIdAndCustomerId(
                        subscriptionId,
                        customerId
                )
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Subscription not found"
                        )
                );

        List<WashScheduleResponse> schedule =
                washRepository
                        .findBySubscriptionIdOrderByScheduledDateAsc(
                                subscription.getId()
                        )
                        .stream()
                        .map(wash -> new WashScheduleResponse(
                                wash.getId(),
                                wash.getScheduledDate(),
                                Boolean.TRUE.equals(
                                        wash.getCompleted()
                                ),
                                wash.getCompletedAt()
                        ))
                        .toList();

        return new SubscriptionDetailsResponse(
                toResponse(subscription),
                schedule
        );
    }

    // =====================================================
    // 3. CONVERT SUBSCRIPTION ENTITY TO RESPONSE
    // =====================================================

    private SubscriptionResponse toResponse(
            Subscription subscription) {

        List<SubscriptionWash> washes =
                washRepository
                        .findBySubscriptionIdOrderByScheduledDateAsc(
                                subscription.getId()
                        );

        LocalDate today = LocalDate.now();

        // Total scheduled washes
        int totalWashes = washes.size();

        // Completed washes
        int usedWashes = (int) washes.stream()
                .filter(wash ->
                        Boolean.TRUE.equals(
                                wash.getCompleted()
                        )
                )
                .count();

        // Remaining washes
        int remainingWashes =
                totalWashes - usedWashes;

        // Next upcoming wash
        LocalDate nextWashDate = washes.stream()
                .filter(wash ->
                        !Boolean.TRUE.equals(
                                wash.getCompleted()
                        )
                )
                .map(SubscriptionWash::getScheduledDate)
                .filter(date -> !date.isBefore(today))
                .findFirst()
                .orElse(null);

        // Days remaining in subscription
        long daysRemaining = Math.max(
                0,
                ChronoUnit.DAYS.between(
                        today,
                        subscription.getEndDate()
                ) + 1
        );

        // Subscription status
        String status =
                subscription.getStatus().name();

        // Display expired subscriptions as completed
        if (subscription.getStatus()
                == SubscriptionStatus.ACTIVE
                && today.isAfter(
                subscription.getEndDate()
        )) {

            status = SubscriptionStatus.COMPLETED.name();
            nextWashDate = null;
        }

        // Cancelled/completed subscriptions have no next wash
        if (subscription.getStatus()
                == SubscriptionStatus.CANCELLED
                || subscription.getStatus()
                == SubscriptionStatus.COMPLETED) {

            nextWashDate = null;
        }

        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getOrderId(),
                subscription.getProductName(),
                subscription.getPackageName(),
                subscription.getVehicleType(),
                subscription.getFrequency(),
                subscription.getStartDate(),
                subscription.getEndDate(),
                nextWashDate,
                totalWashes,
                usedWashes,
                remainingWashes,
                daysRemaining,
                status,
                subscription.getPaymentStatus(),
                subscription.getAmount()
        );
    }

    // =====================================================
    // 4. ACTIVATE SUBSCRIPTION
    // INTERNAL TRUSTED PAYMENT WORKFLOW ONLY
    // =====================================================

    @Transactional
    public Subscription activate(
            Long customerId,
            ActivateSubscriptionRequest request) {

        if (customerId == null || request == null) {
            throw new IllegalArgumentException(
                    "Customer ID and request are required"
            );
        }

        if (request.orderId() == null) {
            throw new IllegalArgumentException(
                    "Order ID is required"
            );
        }

        if (request.startDate() == null) {
            throw new IllegalArgumentException(
                    "Start date is required"
            );
        }

        if (request.frequency() == null ||
                request.frequency().isBlank()) {

            throw new IllegalArgumentException(
                    "Frequency is required"
            );
        }

        if (request.amount() == null ||
                request.amount().signum() <= 0) {

            throw new IllegalArgumentException(
                    "Subscription amount must be greater than zero"
            );
        }

        // Prevent duplicate subscriptions
        if (subscriptionRepository
                .findByOrderId(request.orderId())
                .isPresent()) {

            throw new IllegalStateException(
                    "Subscription already exists for order"
            );
        }

        // Calculate subscription dates
        LocalDate startDate =
                request.startDate();

        LocalDate endDate =
                startDate.plusMonths(1).minusDays(1);

        // Normalize frequency
        String frequency = request.frequency()
                .trim()
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);

        // Calculate wash interval
        int intervalDays = switch (frequency) {

            case "DAILY" -> 1;

            case "ALTERNATE_DAYS",
                 "ALTERNATE_DAY" -> 2;

            case "WEEKLY" -> 7;

            case "ONCE_PER_MONTH" -> 0;

            default -> throw new IllegalArgumentException(
                    "Unsupported frequency: " + frequency
            );
        };

        // Determine subscription status
        SubscriptionStatus status =
                startDate.isAfter(LocalDate.now())
                        ? SubscriptionStatus.UPCOMING
                        : SubscriptionStatus.ACTIVE;

        // Create subscription
        Subscription subscription =
                Subscription.builder()
                        .orderId(request.orderId())
                        .customerId(customerId)
                        .productName(request.productName())
                        .packageName(request.packageName())
                        .vehicleType(request.vehicleType())
                        .frequency(frequency)
                        .startDate(startDate)
                        .endDate(endDate)
                        .status(status)
                        .paymentStatus("PAID")
                        .amount(request.amount())
                        .build();

        // Save subscription
        subscription =
                subscriptionRepository.saveAndFlush(
                        subscription
                );

        // Generate wash schedule
        if (intervalDays == 0) {

            saveWash(subscription, startDate);

        } else {

            for (LocalDate date = startDate;
                 !date.isAfter(endDate);
                 date = date.plusDays(intervalDays)) {

                saveWash(subscription, date);
            }
        }

        return subscription;
    }

    // =====================================================
    // 5. SAVE INDIVIDUAL WASH SCHEDULE
    // =====================================================

    private void saveWash(
            Subscription subscription,
            LocalDate date) {

        SubscriptionWash wash =
                SubscriptionWash.builder()
                        .subscriptionId(
                                subscription.getId()
                        )
                        .scheduledDate(date)
                        .completed(false)
                        .build();

        washRepository.save(wash);
    }
}
