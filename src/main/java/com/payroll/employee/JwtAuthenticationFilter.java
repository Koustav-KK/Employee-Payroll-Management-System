package com.payroll.employee;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.time.Instant;
import java.time.Duration;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                String username = jwtService.extractUsername(token);

                if (SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

                    User account = userRepository
                            .findByUsername(username)
                            .orElse(null);

                    if (account != null && !issuedBeforePasswordChange(token, account)) {

                        String role = account.getRole();

                        if (!role.equals("ADMIN")
                                && !role.equals("EMPLOYEE")) {
                            response.sendError(
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "Invalid account role"
                            );
                            return;
                        }

                        var authority =
                                new SimpleGrantedAuthority("ROLE_" + role);

                        var authentication =
                                new UsernamePasswordAuthenticationToken(
                                        username,
                                        null,
                                        List.of(authority)
                                );

                        authentication.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(request)
                        );

                        SecurityContextHolder.getContext()
                                .setAuthentication(authentication);

                        touchLastSeen(account);
                    }
                }
            } catch (io.jsonwebtoken.JwtException |
                     IllegalArgumentException exception) {

                System.err.println("JWT validation failed: "
                        + exception.getClass().getSimpleName()
                        + " - " + exception.getMessage());

                SecurityContextHolder.clearContext();
            }


        }
        filterChain.doFilter(request, response);


    }
    private void touchLastSeen(User account) {
        Instant now = Instant.now();
        Instant last = account.getLastSeenAt();
        if (last == null || last.isBefore(now.minus(Duration.ofMinutes(5)))) {
            try {
                userRepository.touchLastSeen(account.getId(), now);
            } catch (Exception e) {
                System.err.println("Could not update last seen: " + e.getMessage());
            }
        }
    }
    private boolean issuedBeforePasswordChange(String token, User account) {
        Instant changedAt = account.getPasswordChangedAt();
        if (changedAt == null) {
            return false;
        }
        return jwtService.extractIssuedAt(token).isBefore(changedAt);
    }

}