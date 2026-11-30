package in.stonedelivery.order;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final SecretKey signingKey;

    public JwtAuthenticationFilter(String secret) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException(
                    "AUTH_JWT_SECRET is missing or empty.");
        }

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret));

        logger.info("Order JWT filter initialized.");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            if ("POST".equalsIgnoreCase(request.getMethod())
                    && request.getRequestURI().equals("/api/orders")) {
                logger.warn(
                        "ORDER JWT ERROR: Authorization Bearer header is missing.");
            }

            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String email = claims.getSubject();
            String role = claims.get("role", String.class);

            if (email == null || email.isBlank()
                    || role == null || role.isBlank()) {

                logger.warn(
                        "ORDER JWT ERROR: subject or role claim is missing.");
                SecurityContextHolder.clearContext();

            } else if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                String authority =
                        "ROLE_" + role.toUpperCase(Locale.ROOT);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(authority)));

                authentication.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request));

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                logger.debug("Order JWT validated successfully.");
            }

        } catch (JwtException | IllegalArgumentException ex) {
            logger.error(
                    "ORDER JWT ERROR: {} - {}",
                    ex.getClass().getSimpleName(),
                    ex.getMessage());

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}