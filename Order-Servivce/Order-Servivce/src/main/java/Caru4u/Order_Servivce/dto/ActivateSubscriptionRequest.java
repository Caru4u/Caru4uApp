
package Caru4u.Order_Servivce.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record ActivateSubscriptionRequest(
        @NotNull Long orderId,
        @NotBlank String productName,
        @NotBlank String packageName,
        @NotBlank String vehicleType,
        @NotBlank String frequency,
        @NotNull LocalDate startDate,
        @NotNull @DecimalMin("0.00") BigDecimal amount
) {}
