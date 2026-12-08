
package Caru4u.Order_Servivce.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubscriptionResponse(
        Long id,
        Long orderId,
        String productName,
        String packageName,
        String vehicleType,
        String frequency,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate nextWashDate,
        int totalWashes,
        int usedWashes,
        int remainingWashes,
        long daysRemaining,
        String status,
        String paymentStatus,
        BigDecimal amount
) {}
