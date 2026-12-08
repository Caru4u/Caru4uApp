
const PAYMENT_BASE_URL =
  "http://localhost:8087/api/payments";

// =====================================================
// GET JWT TOKEN
// =====================================================
const getToken = () => {
  return localStorage.getItem("token");
};

// =====================================================
// COMMON HEADERS
// =====================================================
const getHeaders = () => {
  const token = getToken();

  return {
    "Content-Type": "application/json",
    ...(token && {
      Authorization: `Bearer ${token}`
    })
  };
};

// =====================================================
// HANDLE API RESPONSE
// =====================================================
const handleResponse = async (response) => {
  const responseText = await response.text();

  let data = null;

  if (responseText) {
    try {
      data = JSON.parse(responseText);
    } catch {
      data = responseText;
    }
  }

  if (!response.ok) {
    const message =
      typeof data === "object" && data !== null
        ? data.message || data.error || `HTTP ${response.status}`
        : data || `HTTP ${response.status}`;

    throw new Error(message);
  }

  return data;
};

// =====================================================
// CREATE RAZORPAY PAYMENT
// =====================================================
export const createPayment = async (
  orderId,
  customerId,
  amount,
  paymentMethod
) => {
  if (!orderId || !customerId) {
    throw new Error(
      "Order ID and Customer ID are required."
    );
  }

  if (!Number.isFinite(Number(amount)) ||
      Number(amount) <= 0) {
    throw new Error(
      "Payment amount must be greater than zero."
    );
  }

  const allowedMethods = [
    "CARD",
    "UPI",
    "NET_BANKING",
    "WALLET"
  ];

  const selectedMethod =
    String(paymentMethod || "").toUpperCase();

  if (!allowedMethods.includes(selectedMethod)) {
    throw new Error(
      "Unsupported payment method: " + paymentMethod
    );
  }

  const request = {
    orderId,
    customerId,
    amount,
    paymentMethod: selectedMethod
  };

  console.log(
    "Creating payment for order:",
    orderId
  );

  const response = await fetch(
    `${PAYMENT_BASE_URL}/create`,
    {
      method: "POST",
      headers: getHeaders(),
      body: JSON.stringify(request)
    }
  );

  return handleResponse(response);
};

// =====================================================
// VERIFY RAZORPAY PAYMENT
// =====================================================
export const verifyPayment = async (
  razorpayResponse
) => {
  const {
    razorpay_order_id,
    razorpay_payment_id,
    razorpay_signature
  } = razorpayResponse || {};

  if (
    !razorpay_order_id ||
    !razorpay_payment_id ||
    !razorpay_signature
  ) {
    throw new Error(
      "Missing Razorpay payment verification details."
    );
  }

  const request = {
    razorpayOrderId: razorpay_order_id,
    razorpayPaymentId: razorpay_payment_id,
    razorpaySignature: razorpay_signature
  };

  const response = await fetch(
    `${PAYMENT_BASE_URL}/verify`,
    {
      method: "POST",
      headers: getHeaders(),
      body: JSON.stringify(request)
    }
  );

  return handleResponse(response);
};
