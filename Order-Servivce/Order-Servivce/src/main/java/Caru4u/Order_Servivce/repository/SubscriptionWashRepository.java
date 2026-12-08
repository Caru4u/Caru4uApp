
package Caru4u.Order_Servivce.repository;

import Caru4u.Order_Servivce.entity.SubscriptionWash;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubscriptionWashRepository
        extends JpaRepository<SubscriptionWash, Long> {

    List<SubscriptionWash>
    findBySubscriptionIdOrderByScheduledDateAsc(
            Long subscriptionId
    );
}
