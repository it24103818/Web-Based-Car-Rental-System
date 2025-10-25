package com.quick.carrentify.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.rememberme.JdbcTokenRepositoryImpl;
import org.springframework.security.web.authentication.rememberme.PersistentTokenRepository;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private CustomAuthenticationSuccessHandler successHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((requests) -> requests
                        // Public pages
                        .requestMatchers("/", "/home", "/browse-cars", "/faq", "/contact",
                                "/offers", "/about-us", "/feedback/**",
                                "/register-customer", "/register-admin",
                                "/login-customer", "/login-admin").permitAll()

                        // Customer can access their own bookings (FULL CRUD)
                        .requestMatchers("/bookings/**").hasRole("CUSTOMER")

                        // Admin and agents full access
                        .requestMatchers("/admin/**").hasAnyRole("ADMIN", "RENTAL_AGENT",
                                "FINANCE_MANAGER", "SYSTEM_ADMINISTRATOR",
                                "MECHANIC", "FLEET_MANAGER")

                        // System admin only for users
                        .requestMatchers("/users/**").hasRole("SYSTEM_ADMINISTRATOR")

                        // Cars management
                        .requestMatchers("/cars/**").hasAnyRole("ADMIN", "RENTAL_AGENT")

                        // Availability management
                        .requestMatchers("/availability/**").hasRole("RENTAL_AGENT")

                        // Incidents management
                        .requestMatchers("/incidents/**").hasAnyRole("ADMIN", "FINANCE_MANAGER")

                        // Maintenance management
                        .requestMatchers("/maintenance/**").hasAnyRole("MECHANIC", "FLEET_MANAGER", "RENTAL_AGENT")

                        .anyRequest().authenticated()
                )
                .formLogin((form) -> form
                        .loginPage("/login-customer").permitAll()
                        .loginProcessingUrl("/perform-login")
                        .successHandler(successHandler)
                        .failureUrl("/login-customer?error=true")
                )
                .logout((logout) -> logout
                        .permitAll()
                        .logoutUrl("/perform-logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .logoutSuccessUrl("/login-customer?logout=true")
                )
                .rememberMe((remember) -> remember
                        .tokenRepository(persistentTokenRepository())
                        .tokenValiditySeconds(86400)); // 24 hours

        return http.build();
    }

    @Bean
    public PersistentTokenRepository persistentTokenRepository() {
        JdbcTokenRepositoryImpl tokenRepository = new JdbcTokenRepositoryImpl();
        tokenRepository.setDataSource(dataSource);
        return tokenRepository;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
}