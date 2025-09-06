package com.example.steganography.filter;

import com.example.steganography.service.CustomUserDetailsService;
import com.example.steganography.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;


@Component
public class JwtFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request , HttpServletResponse response , FilterChain filterChain) throws ServletException , IOException{
        //Skip JWT validation for authentication endpoints
        String path = request.getServletPath();
        if (path.startsWith("/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Get "Authorization" header
        final String authHeader = request.getHeader("Authorization");
        String username = null;
        String token = null;

        // Extract token if present
        if (authHeader != null && authHeader.startsWith("Bearer ")){
            token = authHeader.substring(7); // remove "Bearer "
            username = jwtUtil.extractUsername(token);
        }else {
            log.warn("No Authorization header or Bearer missing");
        }

        // Validate token and set authentication
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null){
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(token , userDetails)){
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails , null , userDetails.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }else {
                log.error("Invalid JWT token for {}", username);
            }
        }

        // Continue filter chain
        filterChain.doFilter(request , response);
    }
}
