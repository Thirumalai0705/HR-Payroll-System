
package com.hrpayroll.hrpayrollsystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/login.html",
                    "/register-admin.html",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/auth/register-admin"
                ).permitAll()

                .requestMatchers(
                    "/users.html",
                    "/api/users",
                    "/api/users/**"
                ).hasRole("Admin")

                .requestMatchers(
                    "/",
                    "/index.html",
                    "/employees.html",
                    "/departments.html",
                    "/attendance.html",
                    "/leaves.html",
                    "/salary-structure.html",
                    "/payroll.html",
                    "/reports.html"
                ).hasAnyRole("Admin", "HR")

                .requestMatchers(
                    "/api/employees",
                    "/api/employees/**",
                    "/api/departments",
                    "/api/departments/**",
                    "/api/attendance",
                    "/api/attendance/**",
                    "/api/leaves",
                    "/api/leaves/**",
                    "/api/salary-structures",
                    "/api/salary-structures/**",
                    "/api/payroll",
                    "/api/payroll/**"
                ).hasAnyRole("Admin", "HR")

                .anyRequest().hasRole("Admin")
            )

            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login.html?error=true")
                .permitAll()
            )

            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.html?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )

            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            );

        return http.build();
    }
}
