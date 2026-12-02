package in.stonedelivery.product;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final SecretKey signingKey;

    public JwtAuthenticationFilter(
            @Value("${app.jwt.secret}") String jwtSecret) {

        this.signingKey = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        String method = request.getMethod();

        /*
         * Public movie-seat availability.
         * Skip JWT parsing for this GET request.
         */
        if ("GET".equalsIgnoreCase(method)
                && path.startsWith("/api/movie-bookings/availability/")) {
            return true;
        }

        /*
         * Public delivery dashboard partner-order list.
         */
        if ("GET".equalsIgnoreCase(method)
                && path.matches(
                        "/api/local-delivery/marketplace-orders/partner/[^/]+")) {
            return true;
        }

        /*
         * Restaurant checkout creates a delivery request as a public endpoint.
         */
        if ("POST".equalsIgnoreCase(method)
                && "/api/local-delivery/marketplace-orders".equals(path)) {
            return true;
        }

        /*
         * Public demo marketplace delivery dashboard actions.
         */
        if ("PUT".equalsIgnoreCase(method)
                && path.matches(
                        "/api/local-delivery/marketplace-orders/[^/]+/(accept|status)")) {
            return true;
        }

        /*
         * Public product/category/movie/show browsing skips JWT parsing for GET.
         */
        if (!"GET".equalsIgnoreCase(method)) {
            return false;
        }

        return path.equals("/api/products")
                || path.startsWith("/api/products/")
                || path.equals("/api/categories")
                || path.startsWith("/api/categories/")
                || path.equals("/api/movies")
                || path.startsWith("/api/movies/")
                || path.equals("/api/movie-shows")
                || path.startsWith("/api/movie-shows/")
                || path.startsWith("/api/theatres/")
                || path.equals("/api/marketplace/landing")
                || path.equals("/api/marketplace/search")
                || path.startsWith("/api/marketplace/product/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader = request.getHeader("Authorization");

        // No bearer token: let SecurityConfig decide whether access is allowed.
        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7).trim();

        if (token.isEmpty()) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Bearer token is empty."
            );
            return;
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String subject = claims.getSubject();
            Object roleClaim = claims.get("role");

            if (subject == null || subject.isBlank() || roleClaim == null) {
                response.sendError(
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Token is missing subject or role."
                );
                return;
            }

            String role = roleClaim.toString()
                    .trim()
                    .replaceFirst("(?i)^ROLE_", "")
                    .toUpperCase(Locale.ROOT);

            /*
             * The auth service issues CUSTOMER tokens for normal movie buyers.
             * Also accept verified legacy/customer aliases used by the older
             * customer login pages, while keeping all other roles protected.
             */
            if ("USER".equals(role) || "BUYER".equals(role)) {
                role = "CUSTOMER";
            }

            if (!"CUSTOMER".equals(role) && !"ADMIN".equals(role)) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "This role is not permitted."
                );
                return;
            }

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            subject,
                            null,
                            Collections.singletonList(
                                    new SimpleGrantedAuthority("ROLE_" + role)
                            )
                    );

            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

        } catch (JwtException | IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid or expired token. Please log in again."
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}