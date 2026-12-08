
import React from "react";

const PAYMENT_METHODS = [
  {
    id: "CARD",
    icon: "💳",
    title: "Credit / Debit Card",
    description: "Visa, Mastercard, RuPay, Amex"
  },
  {
    id: "UPI",
    icon: "📱",
    title: "UPI Payment",
    description: "Google Pay, PhonePe, Paytm and other UPI apps"
  },
  {
    id: "NET_BANKING",
    icon: "🏦",
    title: "Net Banking",
    description: "Pay using your bank account"
  },
  {
    id: "WALLET",
    icon: "👛",
    title: "Wallet",
    description: "Pay using a supported wallet"
  }
];

const PaymentMethod = ({
  selectedPayment,
  setSelectedPayment,
  disabled = false
}) => {
  const handleSelection = (paymentId) => {
    if (!disabled) {
      setSelectedPayment(paymentId);
    }
  };

  return (
    <section className="checkout-box payment-box">
      <div className="checkout-box-header">
        <div>
          <h2>💳 Payment Method</h2>
          <p>Choose your preferred payment method</p>
        </div>
      </div>

      <div className="payment-list">
        {PAYMENT_METHODS.map((payment) => {
          const selected =
            selectedPayment === payment.id;

          return (
            <label
              key={payment.id}
              className={`payment-row ${
                selected ? "selected" : ""
              }`}
              style={{
                cursor: disabled ? "not-allowed" : "pointer"
              }}
            >
              <input
                type="radio"
                name="paymentMethod"
                value={payment.id}
                checked={selected}
                disabled={disabled}
                onChange={() =>
                  handleSelection(payment.id)
                }
              />

              <div className="payment-icon">
                {payment.icon}
              </div>

              <div className="payment-content">
                <strong>{payment.title}</strong>
                <span>{payment.description}</span>
              </div>

              {payment.id === "CARD" && (
                <div className="payment-brands">
                  VISA &nbsp; Mastercard &nbsp; RuPay
                </div>
              )}
            </label>
          );
        })}
      </div>
    </section>
  );
};

export default PaymentMethod;
