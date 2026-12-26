
import React, { useState, useEffect, useRef } from "react";

import {
  useNavigate,
  useLocation
} from "react-router-dom";

import {
  MapPin,
  ShoppingCart,
  ChevronDown,
  UserRound,
  CalendarDays,
  MapPinned,
  Settings,
  LogOut
} from "lucide-react";

import "./Header.css";

function Header() {

  const navigate = useNavigate();
  const location = useLocation();
  const profileRef = useRef(null);

  const [isLoggedIn, setIsLoggedIn] = useState(
    () => Boolean(localStorage.getItem("token"))
  );

  const [customerName, setCustomerName] = useState("Customer");

  const [profileOpen, setProfileOpen] = useState(false);

  const [cartCount, setCartCount] = useState(0);

  // ==========================================
  // CHECK CUSTOMER LOGIN
  // ==========================================

  useEffect(() => {

    const checkLogin = () => {

      const token = localStorage.getItem("token");

      setIsLoggedIn(Boolean(token));

      try {

        const customer = JSON.parse(
          localStorage.getItem("customer") || "{}"
        );

        const name =
          customer.firstname ||
          customer.firstName ||
          customer.name ||
          customer.customer?.firstname ||
          "Customer";

        setCustomerName(name);

      } catch (error) {

        setCustomerName("Customer");

      }

    };

    checkLogin();

    window.addEventListener("authChanged", checkLogin);
    window.addEventListener("storage", checkLogin);

    return () => {
      window.removeEventListener("authChanged", checkLogin);
      window.removeEventListener("storage", checkLogin);
    };

  }, []);

  // ==========================================
  // FETCH CART COUNT
  // ==========================================

  useEffect(() => {

    if (!isLoggedIn) {
      setCartCount(0);
      return;
    }

    const fetchCart = async () => {

      try {

        const token = localStorage.getItem("token");

        if (!token) return;

        const response = await fetch(
          "http://localhost:8086/api/cart",
          {
            method: "GET",
            headers: {
              Authorization: `Bearer ${token}`
            }
          }
        );

        if (!response.ok) {
          setCartCount(0);
          return;
        }

        const data = await response.json();

        const count = (data.items || []).reduce(
          (total, item) =>
            total + Number(item.quantity || 0),
          0
        );

        setCartCount(count);

      } catch (error) {

        console.error("Cart Count Error:", error);

      }

    };

    fetchCart();

    window.addEventListener("cartUpdated", fetchCart);

    return () => {
      window.removeEventListener("cartUpdated", fetchCart);
    };

  }, [isLoggedIn]);

  // ==========================================
  // CLOSE PROFILE WHEN CLICKING OUTSIDE
  // ==========================================

  useEffect(() => {

    const handleClickOutside = (event) => {

      if (
        profileRef.current &&
        !profileRef.current.contains(event.target)
      ) {
        setProfileOpen(false);
      }

    };

    document.addEventListener("mousedown", handleClickOutside);

    return () => {
      document.removeEventListener(
        "mousedown",
        handleClickOutside
      );
    };

  }, []);

  // ==========================================
  // LOGOUT
  // ==========================================

  const handleLogout = () => {

    localStorage.removeItem("token");
    localStorage.removeItem("customerId");
    localStorage.removeItem("customer");

    setIsLoggedIn(false);
    setProfileOpen(false);
    setCartCount(0);

    window.dispatchEvent(new Event("authChanged"));

    navigate("/");

  };

  // ==========================================
  // NAVIGATION
  // ==========================================

  const navigateToSection = (sectionId) => {

    setProfileOpen(false);

    if (location.pathname !== "/") {

      navigate(`/#${sectionId}`);

    } else {

      document.getElementById(sectionId)?.scrollIntoView({
        behavior: "smooth"
      });

    }

  };

  // ==========================================
  // MY BOOKINGS / ORDER HISTORY
  // ==========================================

  const handleMyBookings = () => {

    setProfileOpen(false);

    // Navigate to Order History page
    navigate("/orders");

  };

  return (

    <header className="caru-header">

      {/* LOGO */}

      <div
        className="caru-header-logo"
        onClick={() => navigate("/")}
      >

        <img
          src="/images/logo.png"
          alt="Caru4u"
        />

      </div>

      {/* NAVIGATION */}

      <nav className="caru-header-nav">

        <button
          className={location.pathname === "/" ? "active" : ""}
          onClick={() => navigate("/")}
        >
          Home
        </button>

        <button
          onClick={() => navigateToSection("services")}
        >
          Our Services
        </button>

        <button
          onClick={() => navigateToSection("how-it-works")}
        >
          How It Works
        </button>

        <button
          onClick={() => navigateToSection("about")}
        >
          About Us
        </button>

        <button
          onClick={() => navigateToSection("contact")}
        >
          Contact
        </button>

      </nav>

      {/* RIGHT SIDE */}

      <div className="caru-header-actions">

        {/* LOCATION */}

        <div className="caru-location">

          <MapPin size={18} />

          <span>Bengaluru</span>

          <span className="location-arrow">
            ⌄
          </span>

        </div>

        {/* BEFORE LOGIN */}

        {!isLoggedIn ? (

          <>

            <button
              className="caru-login-button"
              onClick={() => navigate("/login")}
            >
              Login
            </button>

            <button
              className="caru-signup-button"
              type="button"
              onClick={() => navigate("/login")}
            >
              Sign Up
            </button>

          </>

        ) : (

          <>

            {/* CART ICON */}

            <button
              type="button"
              className="caru-cart-button"
              onClick={() => navigate("/cart")}
              aria-label={`Cart with ${cartCount} items`}
            >

              <ShoppingCart size={25} />

              {cartCount > 0 && (
                <span className="caru-cart-badge">
                  {cartCount}
                </span>
              )}

            </button>

            {/* CUSTOMER PROFILE */}

            <div
              className="caru-profile-wrapper"
              ref={profileRef}
            >

              <button
                type="button"
                className="caru-profile-button"
                onClick={() => setProfileOpen(!profileOpen)}
                aria-expanded={profileOpen}
              >

                <span className="caru-profile-avatar">
                  <UserRound size={20} />
                </span>

                <span className="caru-profile-name">
                  {customerName}
                </span>

                <ChevronDown size={15} />

              </button>

              {/* PROFILE DROPDOWN */}

              {profileOpen && (

                <div className="caru-profile-menu">

                  {/* MY PROFILE */}

                  <button
                    onClick={() => {
                      setProfileOpen(false);
                      navigate("/profile");
                    }}
                  >
                    <UserRound size={19} />
                    My Profile
                  </button>

                  {/* MY BOOKINGS - UPDATED */}

                  <button
                    className={
                      location.pathname === "/orders"
                        ? "active"
                        : ""
                    }
                    onClick={handleMyBookings}
                  >
                    <CalendarDays size={19} />
                    My Bookings
                  </button>

                  {/* MY ADDRESSES */}

                  <button
                    onClick={() => {
                      setProfileOpen(false);
                      navigate("/my-addresses");
                    }}
                  >
                    <MapPinned size={19} />
                    My Addresses
                  </button>

                  {/* SETTINGS */}

                  <button
                    onClick={() => {
                      setProfileOpen(false);
                      navigate("/settings");
                    }}
                  >
                    <Settings size={19} />
                    Settings
                  </button>

                  <div className="caru-profile-divider" />

                  {/* LOGOUT */}

                  <button
                    className="caru-logout-button"
                    onClick={handleLogout}
                  >
                    <LogOut size={19} />
                    Logout
                  </button>

                </div>

              )}

            </div>

          </>

        )}

      </div>

    </header>

  );

}

export default Header;
