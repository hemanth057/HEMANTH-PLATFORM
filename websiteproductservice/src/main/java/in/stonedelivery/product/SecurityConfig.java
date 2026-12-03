package in.stonedelivery.product;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    // Prevent the JWT filter from running twice.
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter) {

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>();

        registration.setFilter(filter);
        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout.disable())

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Browser preflight requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public website pages
                .requestMatchers(
                    "/",
                    "/index.html",
                    "/admin.html",
                    "/delivery-tracking.html",
                    "/delivery-agent-location.html",
                    "/delivery-admin.html",
                    "/marketplace.html",
                    "/marketplace.html/**",
                    "/restaurants.html",
                    "/marketplace-product.html",
                    "/grocery.html",
                    "/fashion.html",
                    "/electronics.html",
                    "/furniture.html",
                    "/homeeliving.html",
                    "/agriculture.html",
                    "/local-delivery.html",
                    "/delivery-partner-marketplace.html",
                    "/local-delivery-partner-marketplace.html",
                    "/goods-transport.html",
                    "/category-catalog.html",
                    "/movies.html",
                    "/movie-booking.html",
                    "/movie-seat-selection.html",
                    "/movie-booking-success.html",
                    "/movie-my-bookings.html",

                    // Movie demo payment pages
                    "/movie-demo-payment.html",
                    "/movie-booking-confirmation.html",

                    "/marketplace-shared-cart.html",
                    "/customer-auth.html",
                    "/customer-account.html",
                    "/customer-profile.html",
                    "/customer-addresses.html",
                    "/customer-wishlist.html",
                    "/customer-cart.html",
                    "/customer-checkout.html",
                    "/order-success.html",
                    "/customer-order-details.html",
                    "/customer-dashboard.html",
                    "/bus-search.html",
                    "/bus-results.html",
                    "/bus-details.html",
                    "/bus-seat-selection.html",
                    "/bus-booking.html",
                    "/bus-booking-confirmation.html",
                    "/bus-my-bookings.html",
                    "/bus-ticket.html",
                    "/train-booking.html",
                    "/flight-booking.html"
                ).permitAll()

                // Public static resources
                .requestMatchers(
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/uploads/**",
                    "/fonts/**",
                    "/favicon.ico"
                ).permitAll()

                // Health endpoints
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info"
                ).permitAll()

                // Public product browsing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/products",
                    "/api/products/**"
                ).permitAll()

                // Public catalogue and marketplace browsing
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/categories",
                    "/api/categories/**",
                    "/api/marketplace/landing",
                    "/api/marketplace/search",
                    "/api/marketplace/product/**",
                    "/api/movies",
                    "/api/movies/**",
                    "/api/movie-shows",
                    "/api/movie-shows/**"
                ).permitAll()

                // Public movie seat availability — keep before general booking rule
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/movie-bookings/availability/**"
                ).permitAll()

                // Internal payment-service callbacks
                .requestMatchers(
                    "/api/movie-bookings/internal/**"
                ).permitAll()

                // Guest marketplace demo checkout
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/marketplace/guest-checkout/demo/complete"
                ).permitAll()

                // Agriculture demo catalogue bookings
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/agriculture/**"
                ).permitAll()
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/agriculture/bookings"
                ).permitAll()

                // Admin-only marketplace catalogue imports
                .requestMatchers(
                    "/api/admin/catalog/**"
                ).hasRole("ADMIN")

                // Admin-only image operations
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/admin/products/*/images/upload"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/admin/products/*/images"
                ).hasRole("ADMIN")

                // Admin-only product writes
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/products",
                    "/api/products/**"
                ).hasRole("ADMIN")

                // Admin-only movie writes
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/movies",
                    "/api/movies/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/movies",
                    "/api/movies/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.PATCH,
                    "/api/movies",
                    "/api/movies/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    HttpMethod.DELETE,
                    "/api/movies",
                    "/api/movies/**"
                ).hasRole("ADMIN")

                // Customer cart APIs
                .requestMatchers(
                    "/api/cart/**"
                ).authenticated()

                // Grocery demo payment and checkout
                .requestMatchers(
                    "/api/marketplace/demo-checkout/**"
                ).authenticated()

                // Marketplace orders and payments
                .requestMatchers(
                    "/api/marketplace/orders/**",
                    "/api/marketplace/payments/**"
                ).authenticated()

                // Customer APIs
                .requestMatchers(
                    "/api/customers/**"
                ).authenticated()

                // Reviews
                .requestMatchers(
                    "/api/reviews/**"
                ).authenticated()

                // Public available local-delivery orders
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/local-delivery/marketplace-orders/available"
                ).permitAll()

                // Public partner-order list
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/local-delivery/marketplace-orders/partner/**"
                ).permitAll()

                // Public restaurant demo checkout submission
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/local-delivery/marketplace-orders"
                ).permitAll()

                // Demo delivery dashboard actions
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/local-delivery/marketplace-orders/*/accept",
                    "/api/local-delivery/marketplace-orders/*/status"
                ).permitAll()

                // Demo customer tracking and notifications
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/local-delivery/marketplace-orders/*",
                    "/api/local-delivery/marketplace-orders/customer/**",
                    "/api/local-delivery/notifications/**"
                ).permitAll()

                // Delivery operations administration
                .requestMatchers(
                    "/api/admin/marketplace/delivery/**"
                ).hasRole("ADMIN")

                // Other delivery and delivery-agent endpoints
                .requestMatchers(
                    "/api/delivery/**",
                    "/api/drivers/**",
                    "/api/driver/**",
                    "/api/local-delivery/**",
                    "/api/delivery/bookings/**"
                ).authenticated()

                // Goods transport
                .requestMatchers(
                    "/api/goods-transport/**"
                ).authenticated()

                // Product asset file URLs generated by ProductAssetUploadController.
                // Only GET is public; photo/model uploads remain seller-authenticated.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/product-assets/files/**"
                ).permitAll()

                // Legacy product listing image URLs.
                // Upload and delete operations remain protected by seller authentication.
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/sellers/*/products/*/images/files/**"
                ).permitAll()

                // Seller APIs
                .requestMatchers(
                    "/api/sellers/**"
                ).authenticated()

                // Restaurant orders
                .requestMatchers(
                    "/api/restaurant-orders/**"
                ).authenticated()

                // Restaurant administration
                .requestMatchers(
                    "/api/restaurant-profiles/**"
                ).hasRole("ADMIN")

                // Movie booking operations, including demo payment
                .requestMatchers(
                    "/api/movie-bookings/**"
                ).authenticated()

                // Block all unlisted routes
                .anyRequest().denyAll()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}