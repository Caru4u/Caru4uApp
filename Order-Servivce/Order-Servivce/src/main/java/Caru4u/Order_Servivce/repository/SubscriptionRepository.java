
package Caru4u.Order_Servivce.repository;

import Caru4u.Order_Servivce.entity.Subscription;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository
        extends JpaRepository<Subscription, Long> {

    // Get all subscriptions of a customer,
    // newest subscriptions first
    List<Subscription> findByCustomerIdOrderByCreatedAtDesc(
            Long customerId
    );

    // Get all subscriptions of a customer
    List<Subscription> findByCustomerId(
            Long customerId
    );

    // Find subscription by order ID
    Optional<Subscription> findByOrderId(
            Long orderId
    );

    // Get subscription belonging to a specific customer
    Optional<Subscription> findByIdAndCustomerId(
            Long subscriptionId,
            Long customerId
    );
}
