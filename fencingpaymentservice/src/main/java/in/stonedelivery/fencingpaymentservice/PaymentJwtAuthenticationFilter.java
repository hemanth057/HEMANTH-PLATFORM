
package in.stonedelivery.fencingpaymentservice;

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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class PaymentJwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(PaymentJwtAuthenticationFilter.class);

    private final SecretKey signingKey;

    public PaymentJwtAuthenticationFilter(
            @Value("${app.jwt.secret}") String secret) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException(
                    "app.jwt.secret is missing or empty.");
        }

        try {
            this.signingKey = Keys.hmacShaKeyFor(
                    Decoders.BASE64.decode(secret));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "app.jwt.secret must contain a valid Base64-encoded signing key.",
                    ex);
        }

        logger.info("Payment JWT filter initialized.");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            String token = header.substring(7);

            try {
                Claims claims = Jwts.parser()
                        .verifyWith(signingKey)
                        .build()
                        .parseSignedClaims(token)
                        .getPayload();

                String email = claims.getSubject();
                String role = claims.get("role", String.class);

                if (email != null && !email.isBlank()
                        && role != null && !role.isBlank()
                        && SecurityContextHolder.getContext()
                                .getAuthentication() == null) {

                    String authority =
                            "ROLE_" + role.toUpperCase(Locale.ROOT);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    email,
                                    null,
                                    List.of(new SimpleGrantedAuthority(
                                            authority)));

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request));

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);

                    logger.debug("Payment JWT validated successfully.");
                }

            } catch (JwtException | IllegalArgumentException ex) {

                logger.warn(
                        "Payment JWT validation failed: {}",
                        ex.getClass().getSimpleName());

                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
