package com.Caru4u.Customer_Registration.Controller;


import com.Caru4u.Customer_Registration.Model.AddressRequest;
import com.Caru4u.Customer_Registration.Model.AddressResponse;
import com.Caru4u.Customer_Registration.Model.CustomerProfileResponse;
import com.Caru4u.Customer_Registration.Model.CustomerProfileUpdateRequest;
import com.Caru4u.Customer_Registration.Services.CustomerProfileService;
import com.Caru4u.Customer_Registration.security.CustomerPrincipal;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/auth/Customer")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class CustomerProfileController {

    private final CustomerProfileService profileService;

    private Long getCustomerId(Authentication authentication) {

        if (authentication == null ||
                !(authentication.getPrincipal()
                        instanceof CustomerPrincipal)) {

            throw new RuntimeException("Unauthorized customer");
        }

        CustomerPrincipal principal =
                (CustomerPrincipal) authentication.getPrincipal();

        return principal.getCustomerId();
    }

    @GetMapping("/profile")
    public ResponseEntity<CustomerProfileResponse> getProfile(
            Authentication authentication) {

        Long customerId = getCustomerId(authentication);

        return ResponseEntity.ok(
                profileService.getProfile(customerId));
    }

    @PutMapping("/profile")
    public ResponseEntity<CustomerProfileResponse> updateProfile(
            Authentication authentication,
            @RequestBody CustomerProfileUpdateRequest request) {

        Long customerId = getCustomerId(authentication);

        return ResponseEntity.ok(
                profileService.updateProfile(customerId, request));
    }

    @GetMapping("/addresses")
    public ResponseEntity<List<AddressResponse>> getAddresses(
            Authentication authentication) {

        Long customerId = getCustomerId(authentication);

        return ResponseEntity.ok(
                profileService.getAddresses(customerId));
    }

    @PostMapping("/addresses")
    public ResponseEntity<AddressResponse> addAddress(
            Authentication authentication,
            @RequestBody AddressRequest request) {

        Long customerId = getCustomerId(authentication);

        return ResponseEntity.ok(
                profileService.addAddress(customerId, request));
    }

    @PutMapping("/addresses/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            Authentication authentication,
            @PathVariable Long addressId,
            @RequestBody AddressRequest request) {

        Long customerId = getCustomerId(authentication);

        return ResponseEntity.ok(
                profileService.updateAddress(
                        customerId, addressId, request));
    }

    @DeleteMapping("/addresses/{addressId}")
    public ResponseEntity<String> deleteAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        Long customerId = getCustomerId(authentication);

        profileService.deleteAddress(customerId, addressId);

        return ResponseEntity.ok("Address deleted successfully");
    }

    @PatchMapping("/addresses/{addressId}/default")
    public ResponseEntity<String> setDefaultAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        Long customerId = getCustomerId(authentication);

        profileService.setDefaultAddress(customerId, addressId);

        return ResponseEntity.ok("Default address updated");
    }
}