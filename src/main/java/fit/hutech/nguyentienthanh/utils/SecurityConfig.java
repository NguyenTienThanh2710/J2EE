package fit.hutech.nguyentienthanh.utils;

import fit.hutech.nguyentienthanh.services.CustomOidcUserService;
import fit.hutech.nguyentienthanh.services.OAuthService;
import fit.hutech.nguyentienthanh.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.authentication.OidcIdTokenDecoderFactory;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtDecoderFactory;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.web.SecurityFilterChain;
import java.time.Duration;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

        private final UserService userService;
        private final OAuthService oauthService;
        private final CustomOidcUserService customOidcUserService;

        @Bean
        public UserDetailsService userDetailsService() {
                return userService;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public DaoAuthenticationProvider authenticationProvider() {
                DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
                auth.setUserDetailsService(userDetailsService());
                auth.setPasswordEncoder(passwordEncoder());
                return auth;
        }

        @Bean
        public JwtDecoderFactory<ClientRegistration> idTokenDecoderFactory() {
                OidcIdTokenDecoderFactory factory = new OidcIdTokenDecoderFactory();
                factory.setJwtValidatorFactory(reg -> new DelegatingOAuth2TokenValidator<>(
                                new JwtTimestampValidator(Duration.ofMinutes(5))));
                return factory;
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                // Phân quyền URL
                                .authorizeHttpRequests(auth -> auth
                                                // Công khai - ai cũng vào được
                                                .requestMatchers("/css/**", "/js/**", "/images/**", "/", "/register",
                                                                "/login", "/error", "/favicon.ico")
                                                .permitAll()

                                                // USER và ADMIN đều xem được danh sách sách, giỏ hàng, API
                                                .requestMatchers("/books", "/books/**", "/cart/**", "/api/**", "/invoices/my-invoices", "/invoices/{id}", "/invoices/cancel/**")
                                                .hasAnyAuthority("USER", "ADMIN")

                                                // Chỉ ADMIN mới được thêm/sửa/xóa sách và quản lý thể loại
                                                .requestMatchers("/books/add", "/books/edit/**", "/books/delete/**",
                                                                "/categories/**", "/invoices/**")
                                                .hasAuthority("ADMIN")

                                                // Tất cả các request còn lại phải đăng nhập
                                                .anyRequest().authenticated())

                                // Logout
                                .logout(logout -> logout
                                                .logoutUrl("/logout")
                                                .logoutSuccessUrl("/login?logout")
                                                .deleteCookies("JSESSIONID")
                                                .invalidateHttpSession(true)
                                                .clearAuthentication(true)
                                                .permitAll())

                                // Form login
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .loginProcessingUrl("/login")
                                                .defaultSuccessUrl("/", true)
                                                .failureUrl("/login?error=true")
                                                .permitAll())

                                // OAuth2 / OIDC Login (Google)
                                .oauth2Login(oauth2 -> oauth2
                                                .loginPage("/login")
                                                .defaultSuccessUrl("/", true)
                                                .failureUrl("/login?error=true")
                                                .userInfoEndpoint(userInfo -> userInfo
                                                                .userService(oauthService) // OAuth2 thuần (nếu cần)
                                                                .oidcUserService(customOidcUserService) // Google OIDC
                                                )
                                                // Optional: success handler để debug
                                                .successHandler((request, response, authentication) -> {
                                                        var principal = authentication.getPrincipal();
                                                        System.out.println(
                                                                        "✅ Login thành công - Principal: " + principal);
                                                        response.sendRedirect("/");
                                                }))

                                // Remember Me
                                .rememberMe(rememberMe -> rememberMe
                                                .key("hutech-bookstore-remember-me")
                                                .rememberMeCookieName("hutech-remember-me")
                                                .tokenValiditySeconds(7 * 24 * 60 * 60) // 7 ngày
                                                .userDetailsService(userDetailsService()))

                                // Exception handling
                                .exceptionHandling(ex -> ex
                                                .accessDeniedPage("/403"))

                                // Session
                                .sessionManagement(session -> session
                                                .maximumSessions(1)
                                                .expiredUrl("/login?expired"))

                                // Http Basic (nếu cần API test)
                                .httpBasic(httpBasic -> httpBasic.realmName("Hutech Bookstore"));

                return http.build();
        }
}