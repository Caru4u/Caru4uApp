
package Caru4u.Order_Servivce.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record MultiVehiclePlaceOrderRequest(
        @NotEmpty List<@Valid VehicleScheduleRequest> schedules
) {}
