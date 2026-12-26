
package com.Caru4u.Customer_Registration.Services;

import com.Caru4u.Customer_Registration.Dao.ApartmentOrVillaRepository;
import com.Caru4u.Customer_Registration.Dao.CustomerRegistorRepository;
import com.Caru4u.Customer_Registration.Model.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class CustomerProfileService {

    private final CustomerRegistorRepository customerRepository;
    private final ApartmentOrVillaRepository apartmentRepository;

    public CustomerProfileService(
            CustomerRegistorRepository customerRepository,
            ApartmentOrVillaRepository apartmentRepository) {

        this.customerRepository = customerRepository;
        this.apartmentRepository = apartmentRepository;
    }

    // 1. GET CUSTOMER PROFILE
    @Transactional(readOnly = true)
    public CustomerProfileResponse getProfile(Long customerId) {

        CustomerRegistor customer = getCustomer(customerId);

        return mapToResponse(customer);
    }

    // 2. UPDATE CUSTOMER PROFILE
    @Transactional
    public CustomerProfileResponse updateProfile(
            Long customerId,
            CustomerProfileUpdateRequest request) {

        CustomerRegistor customer = getCustomer(customerId);

        // Check duplicate email
        if (request.getMailid() != null &&
                customerRepository.existsByMailidAndCustomerIdNot(
                        request.getMailid(), customerId)) {

            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        // Check duplicate mobile number
        if (request.getMobileNumber() != null &&
                customerRepository.existsByMobileNumberAndCustomerIdNot(
                        request.getMobileNumber(), customerId)) {

            throw new IllegalArgumentException(
                    "Mobile number is already registered");
        }

        // Update first name
        if (request.getFirstname() != null) {
            customer.setFirstname(request.getFirstname());
        }

        // Update last name
        if (request.getLastname() != null) {
            customer.setLastname(request.getLastname());
        }

        // Update mobile number
        if (request.getMobileNumber() != null) {
            customer.setMobileNumber(request.getMobileNumber());
        }

        // Update email
        if (request.getMailid() != null) {
            customer.setMailid(request.getMailid());
        }

        // Update apartment or villa
        if (request.getApartmentOrVillaId() != null) {

            ApartmentOrVilla apartment =
                    apartmentRepository.findById(
                                    request.getApartmentOrVillaId())
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "Apartment or villa not found"));

            customer.setApartmentOrVilla(apartment);
        }

        // Update address
        if (request.getBlockOrCrossName() != null) {
            customer.setBlockOrCrossName(
                    request.getBlockOrCrossName());
        }

        if (request.getPlotNumber() != null) {
            customer.setPlotNumber(
                    request.getPlotNumber());
        }

        CustomerRegistor saved =
                customerRepository.save(customer);

        return mapToResponse(saved);
    }

    // 3. GET CUSTOMER ADDRESSES
    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(Long customerId) {

        CustomerRegistor customer = getCustomer(customerId);

        AddressResponse address = mapAddress(customer);

        if (address == null) {
            return Collections.emptyList();
        }

        return Collections.singletonList(address);
    }

    // 4. ADD / REPLACE CUSTOMER ADDRESS
    @Transactional
    public AddressResponse addAddress(
            Long customerId,
            AddressRequest request) {

        CustomerRegistor customer = getCustomer(customerId);

        ApartmentOrVilla apartment =
                apartmentRepository.findById(
                                request.getApartmentOrVillaId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Apartment or villa not found"));

        customer.setApartmentOrVilla(apartment);

        customer.setBlockOrCrossName(
                request.getBlockOrCrossName());

        customer.setPlotNumber(
                request.getPlotNumber());

        customerRepository.save(customer);

        return mapAddress(customer);
    }

    // 5. UPDATE ADDRESS
    @Transactional
    public AddressResponse updateAddress(
            Long customerId,
            Long addressId,
            AddressRequest request) {

        throw new UnsupportedOperationException(
                "Multiple address updates require a separate address table");
    }

    // 6. DELETE ADDRESS
    @Transactional
    public void deleteAddress(
            Long customerId,
            Long addressId) {

        throw new UnsupportedOperationException(
                "Address deletion requires a separate address table");
    }

    // 7. SET DEFAULT ADDRESS
    @Transactional
    public void setDefaultAddress(
            Long customerId,
            Long addressId) {

        throw new UnsupportedOperationException(
                "Default address management requires a separate address table");
    }

    // 8. COMMON CUSTOMER FETCH
    private CustomerRegistor getCustomer(Long customerId) {

        return customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));
    }

    // 9. MAP CUSTOMER TO PROFILE RESPONSE
    private CustomerProfileResponse mapToResponse(
            CustomerRegistor customer) {

        String firstName = customer.getFirstname() != null
                ? customer.getFirstname() : "";

        String lastName = customer.getLastname() != null
                ? customer.getLastname() : "";

        String fullName =
                (firstName + " " + lastName).trim();

        Long apartmentId = null;
        String apartmentName = null;

        if (customer.getApartmentOrVilla() != null) {

            apartmentId = customer.getApartmentOrVilla()
                    .getId().longValue();

            apartmentName = customer.getApartmentOrVilla()
                    .getName();
        }

        return new CustomerProfileResponse(
                customer.getCustomerId(),
                customer.getFirstname(),
                customer.getLastname(),
                fullName,
                customer.getMobileNumber(),
                customer.getMailid(),
                apartmentId,
                apartmentName,
                customer.getBlockOrCrossName(),
                customer.getPlotNumber()
        );
    }

    // 10. MAP CUSTOMER TO ADDRESS RESPONSE
    private AddressResponse mapAddress(
            CustomerRegistor customer) {

        if (customer.getApartmentOrVilla() == null &&
                customer.getBlockOrCrossName() == null &&
                customer.getPlotNumber() == null) {

            return null;
        }

        Long apartmentId = null;
        String apartmentName = null;

        if (customer.getApartmentOrVilla() != null) {

            apartmentId = customer.getApartmentOrVilla()
                    .getId().longValue();

            apartmentName = customer.getApartmentOrVilla()
                    .getName();
        }

        return new AddressResponse(
                customer.getCustomerId(),
                apartmentId,
                apartmentName,
                customer.getBlockOrCrossName(),
                customer.getPlotNumber()
        );
    }
}
