
package com.Caru4u.Customer_Registration.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import io.jsonwebtoken.JwtException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        // Step 1: Check whether Authorization header exists
        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        // Step 2: Extract JWT token
        String token = authorizationHeader.substring(7);

        try {

            // Step 3: Extract customer information
            Long customerId =
                    jwtService.extractCustomerId(token);

            String email =
                    jwtService.extractEmail(token);

            // Step 4: Avoid replacing existing authentication
            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                // Step 5: Create authenticated principal
                CustomerPrincipal principal =
                        new CustomerPrincipal(
                                customerId,
                                email
                        );

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                principal,
                                null,
                                Collections.emptyList()
                        );

                // Step 6: Store authentication
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                log.debug("JWT authentication successful");
            }

        } catch (JwtException | IllegalArgumentException e) {

            // Step 7: Invalid or expired JWT
            log.warn("JWT authentication failed");

            SecurityContextHolder.clearContext();

            response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
            );

            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"message\":\"Invalid or expired JWT token\"}"
            );

            return;
        }

        // Step 8: Continue request
        filterChain.doFilter(request, response);
    }
}
