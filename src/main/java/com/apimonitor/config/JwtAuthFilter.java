package com.apimonitor.config;

import com.apimonitor.model.User;
import com.apimonitor.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Step 1: Read the Authorization header
        String authHeader = request.getHeader("Authorization");

        // Step 2: Check if it starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            // Step 3: Extract the token (remove "Bearer " prefix)
            String token = authHeader.substring(7);

            // Step 4: Validate the token
            if (jwtUtil.validateToken(token)) {

                // Step 5: Extract email from token
                String email = jwtUtil.extractEmail(token);

                // Step 6: Load the user from database
                userRepository.findByEmail(email).ifPresent(user -> {

                    // Step 7: Create authentication object and set it in Spring Security context
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    user,    // principal — the logged in User object
                                    null,    // credentials — not needed after authentication
                                    List.of() // authorities — roles/permissions (empty for now)
                            );

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                });
            }
        }

        // Step 8: Always continue to the next filter regardless
        filterChain.doFilter(request, response);
    }
}