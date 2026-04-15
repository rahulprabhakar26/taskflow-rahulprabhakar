package com.taskflow.security;
import java.io.IOException;
import java.util.*;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain) throws ServletException, IOException {
        String requestPath = req.getRequestURI();
        if (requestPath != null && requestPath.startsWith("/auth/")) {
            chain.doFilter(req, res);
            return;
        }
        String h = req.getHeader("Authorization");
        if (h == null || !h.startsWith("Bearer ")) { unauthorized(res); return; }
        String token = h.substring(7);
        if (!jwtService.isTokenValid(token)) { unauthorized(res); return; }
        Claims claims = jwtService.extractAllClaims(token);
        UUID userId;
        try { userId = UUID.fromString(claims.getSubject()); } catch (Exception e) { unauthorized(res); return; }
        if (userRepository.findById(userId).isEmpty()) { unauthorized(res); return; }
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userId.toString(), null, java.util.Collections.emptyList());
        auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
        SecurityContextHolder.getContext().setAuthentication(auth);
        chain.doFilter(req, res);
    }
    private void unauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(Map.of("error", "unauthorized")));
    }
}
