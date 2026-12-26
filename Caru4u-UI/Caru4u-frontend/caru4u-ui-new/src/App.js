
import React from "react";

import {
  BrowserRouter,
  Routes,
  Route
} from "react-router-dom";

// Existing Pages
import Home from "./pages/Home/Home";

import CarWashPlans
  from "./pages/CarWashPlans/CarWashPlans";

import Booking
  from "./pages/Booking/Booking";

import Login
  from "./pages/Login/Login";

import CartPage
  from "./pages/Cart/CartPage";

import CheckoutPage
  from "./pages/Checkout/CheckoutPage";

import OrderSuccessPage
  from "./pages/OrderSuccess/OrderSuccessPage";

import OrderHistoryPage
  from "./pages/OrderHistoryPage/OrderHistoryPage";

// CUSTOMER PROFILE
import ProfileDashboard
  from "./components/Profile/ProfileDashboard";

// MY ADDRESSES
import MyAddresses
  from "./components/Address/MyAddresses";


function App() {

  return (
    <BrowserRouter>

      <Routes>

        {/* HOME */}
        <Route
          path="/"
          element={<Home />}
        />

        {/* CAR WASH PLANS */}
        <Route
          path="/car-wash"
          element={<CarWashPlans />}
        />

        {/* BOOKING */}
        <Route
          path="/booking"
          element={<Booking />}
        />

        {/* LOGIN */}
        <Route
          path="/login"
          element={<Login />}
        />

        {/* CART */}
        <Route
          path="/cart"
          element={<CartPage />}
        />

        {/* CHECKOUT */}
        <Route
          path="/checkout"
          element={<CheckoutPage />}
        />

        {/* ORDER SUCCESS */}
        <Route
          path="/order-success/:orderId"
          element={<OrderSuccessPage />}
        />

        {/* ORDER HISTORY */}
        <Route
          path="/orders"
          element={<OrderHistoryPage />}
        />

        {/* CUSTOMER PROFILE */}
        <Route
          path="/profile"
          element={<ProfileDashboard />}
        />

        {/* MY ADDRESSES */}
        <Route
          path="/my-addresses"
          element={<MyAddresses />}
        />

      </Routes>

    </BrowserRouter>
  );
}

export default App;
