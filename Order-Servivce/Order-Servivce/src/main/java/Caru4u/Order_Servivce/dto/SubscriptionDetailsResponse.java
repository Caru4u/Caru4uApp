
package Caru4u.Order_Servivce.dto;

import java.util.List;

public record SubscriptionDetailsResponse(
        SubscriptionResponse subscription,
        List<WashScheduleResponse> washSchedule
) {}
