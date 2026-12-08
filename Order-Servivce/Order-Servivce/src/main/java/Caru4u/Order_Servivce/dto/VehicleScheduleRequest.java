
package Caru4u.Order_Servivce.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record VehicleScheduleRequest(
        @NotNull Long cartItemId,
        @NotNull Long vehicleId,
        @NotNull @FutureOrPresent LocalDate preferredDate,
        @NotBlank String preferredTime
) {}
