
package Caru4u.Order_Servivce.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record WashScheduleResponse(
        Long id,
        LocalDate scheduledDate,
        boolean completed,
        LocalDateTime completedAt
) {}
