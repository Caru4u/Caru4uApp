
package Caru4u.Order_Servivce.kafka;

public interface PaymentVerificationClient {

    boolean isPaymentCapturedForOrder(
            Long orderId,
            String razorpayPaymentId
    );
}
