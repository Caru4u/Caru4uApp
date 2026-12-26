
package com.Caru4u.Customer_Registration.Dao;

import com.Caru4u.Customer_Registration.Model.CustomerRegistor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRegistorRepository
        extends JpaRepository<CustomerRegistor, Long> {

    // LOGIN / REGISTRATION
    Optional<CustomerRegistor> findByMobileNumber(String mobileNumber);

    Optional<CustomerRegistor> findByMailid(String mailid);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByMailid(String mailid);

    // OTP VERIFICATION
    Optional<CustomerRegistor> findByMailidAndOtp(
            String mailid, String otp);

    Optional<CustomerRegistor> findByMobileNumberAndOtp(
            String mobileNumber, String otp);

    // GET CUSTOMER EMAIL
    @Query(
            value = "SELECT mailid FROM customer_registor WHERE customer_id = :id",
            nativeQuery = true
    )
    String getCustomerEmail(Long id);

    // CASE-INSENSITIVE EMAIL SEARCH
    Optional<CustomerRegistor> findByMailidIgnoreCase(String mailid);

    // PROFILE UPDATE VALIDATION
    boolean existsByMailidAndCustomerIdNot(
            String mailid, Long customerId);

    boolean existsByMobileNumberAndCustomerIdNot(
            String mobileNumber, Long customerId);
}
