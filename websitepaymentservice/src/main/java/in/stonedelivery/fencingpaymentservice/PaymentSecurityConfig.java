package in.stonedelivery.fencingpaymentservice;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class PaymentSecurityConfig {

    private final PaymentJwtAuthenticationFilter jwtAuthenticationFilter;

    public PaymentSecurityConfig(
            PaymentJwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain paymentSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session -> session
                    .sessionCreationPolicy(
                            SessionCreationPolicy.STATELESS
                    )
            )

            .authorizeHttpRequests(auth -> auth

                    .requestMatchers(
                            "/actuator/health",
                            "/actuator/info"
                    ).permitAll()

                    .requestMatchers(
                            "/goods-payment.html"
                    ).permitAll()

                    .requestMatchers(
                            HttpMethod.GET,
                            "/api/payments/my"
                    ).authenticated()

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/payments/test-order"
                    ).authenticated()

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/payments/*/confirm-mock"
                    ).authenticated()

                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/bus/payments/confirm"
                    ).authenticated()

                    .requestMatchers(
                            "/api/payments/create-order",
                            "/api/payments/verify",
                            "/api/payments/webhook"
                    ).permitAll()

                    .requestMatchers(
                            "/api/payments/goods-transport/**"
                    ).authenticated()

                    /*
                     * MOVIE PAYMENT ENDPOINTS
                     */
                    .requestMatchers(
                            "/api/payments/movie/**"
                    ).authenticated()

                    .requestMatchers(
                            "/api/payments/**"
                    ).authenticated()

                    .anyRequest().denyAll()
            )

            .addFilterBefore(
                    jwtAuthenticationFilter,
                    UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}