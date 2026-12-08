
package Caru4u.Order_Servivce.kafka;

import Caru4u.Order_Servivce.services.SubscriptionActivationService;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    private final ObjectMapper objectMapper;

    private final PaymentVerificationClient
            paymentVerificationClient;

    private final SubscriptionActivationService
            subscriptionActivationService;

    @KafkaListener(
            topics = "payment-events",
            groupId = "caru4u-checkout-payment-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consume(String message) throws Exception {

        log.info("Payment event received: {}", message);

        JsonNode event = objectMapper.readTree(message);

        String eventType =
                event.path("event").asText("");

        long orderId =
                event.path("orderId").asLong(0);

        String paymentId =
                event.path("paymentId").asText("");

        if (!"PAYMENT_SUCCESS".equals(eventType)) {
            log.info("Ignoring event: {}", eventType);
            return;
        }

        if (orderId <= 0 || paymentId.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid payment event"
            );
        }

        boolean verified =
                paymentVerificationClient
                        .isPaymentCapturedForOrder(
                                orderId,
                                paymentId
                        );

        if (!verified) {
            throw new IllegalStateException(
                    "Payment verification failed: " + orderId
            );
        }

        subscriptionActivationService
                .activateSubscription(orderId);

        log.info(
                "Subscription activated for orderId={}",
                orderId
        );
    }
}
