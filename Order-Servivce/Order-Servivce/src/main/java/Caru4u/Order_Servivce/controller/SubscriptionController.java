
package Caru4u.Order_Servivce.controller;

import Caru4u.Order_Servivce.dto.*;
import Caru4u.Order_Servivce.services.SubscriptionService;
import Caru4u.Order_Servivce.security.CustomerPrincipal;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    // GET http://localhost:8085/api/subscriptions/my

    @GetMapping("/my")
    public ResponseEntity<List<SubscriptionResponse>> getMySubscriptions(
            Authentication authentication) {

        Long customerId = getCustomerId(authentication);

        return ResponseEntity.ok(
                subscriptionService.getMySubscriptions(customerId)
        );
    }

    // GET http://localhost:8085/api/subscriptions/23

    @GetMapping("/{subscriptionId}")
    public ResponseEntity<SubscriptionDetailsResponse> getDetails(
            @PathVariable Long subscriptionId,
            Authentication authentication) {

        Long customerId = getCustomerId(authentication);

        return ResponseEntity.ok(
                subscriptionService.getDetails(
                        subscriptionId,
                        customerId
                )
        );
    }

    private Long getCustomerId(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof CustomerPrincipal principal)) {

            throw new org.springframework.web.server
                    .ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED,
                    "Customer is not authenticated"
            );
        }

        return principal.getCustomerId();
    }
}
