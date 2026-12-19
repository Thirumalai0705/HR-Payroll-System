package com.hrpayroll.hr_payroll_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll()

                .requestMatchers("/employees/my-profile")
                    .hasAnyRole("ADMIN", "EMPLOYEE")
                .requestMatchers("/employees/**").hasRole("ADMIN")

                .requestMatchers("/salary-structures/**").hasRole("ADMIN")

                .requestMatchers(
                    "/attendance/add", "/attendance/save",
                    "/attendance/edit/**", "/attendance/delete/**"
                ).hasRole("ADMIN")

                .requestMatchers(
                    "/leaves/approve/**", "/leaves/reject/**"
                ).hasRole("ADMIN")

                .requestMatchers("/payroll/my-payslips")
                    .hasAnyRole("ADMIN", "EMPLOYEE")
                .requestMatchers("/payroll/payslip/**")
                    .hasAnyRole("ADMIN", "EMPLOYEE")
                .requestMatchers("/payroll/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}