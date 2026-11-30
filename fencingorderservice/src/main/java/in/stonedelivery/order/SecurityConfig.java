
package in.stonedelivery.order;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${app.jwt.secret}") String secret)
            throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(secret);

        http
            .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .exceptionHandling(exceptions -> exceptions

                .authenticationEntryPoint(
                    (request, response, exception) -> {
                        response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "Unauthorized"
                        );
                    }
                )

                .accessDeniedHandler(
                    (request, response, exception) -> {
                        response.sendError(
                            HttpServletResponse.SC_FORBIDDEN,
                            "Forbidden"
                        );
                    }
                )
            )

            .authorizeHttpRequests(auth -> auth

                // PUBLIC STATIC RESOURCES
                .requestMatchers(
                    "/bus-search.html",
                    "/bus-seat-selection.html",
                    "/images/**",
                    "/css/**",
                    "/js/**",
                    "/favicon.ico"
                ).permitAll()

                // PUBLIC ACTUATOR ENDPOINTS
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info"
                ).permitAll()

                // EXISTING INTERNAL PAYMENT CALLBACKS
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/internal/orders/*/mock-payment-confirmation"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/internal/orders/*/real-payment-confirmation"
                ).permitAll()

                // MARKETPLACE INTERNAL ORDER CREATION
                // InternalMarketplaceOrderController validates
                // X-Internal-Service-Key before creating an order.
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/internal/marketplace-orders"
                ).permitAll()

                // ADMIN SECURITY
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/orders/*/status"
                ).hasRole("ADMIN")

                // CUSTOMER ORDER SECURITY
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/orders"
                ).authenticated()

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/orders/**"
                ).authenticated()

                // BUS INTERNAL CALLBACKS AND GPS ACCESS
                // Existing controllers validate their own credentials.
                .requestMatchers(
                    "/internal/bus/bookings/**",
                    "/api/tracking/driver/**",
                    "/api/tracking/public/**"
                ).permitAll()

                // PUBLIC BUS SEARCH
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/bus/search"
                ).permitAll()

                // OTHER BUS APIs REQUIRE JWT
                .requestMatchers(
                    "/api/bus/**"
                ).authenticated()

                // DENY UNMATCHED REQUESTS
                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
