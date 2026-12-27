
package BugTrackingSystem.BugTracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import BugTrackingSystem.BugTracker.security.CustomUserDetailsService;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authenticationProvider(authenticationProvider())

            .authorizeHttpRequests(auth -> auth

                // Admin only
                .requestMatchers(
                    "/addUser",
                    "/saveUser",
                    "/users",
                    "/editUser/**",
                    "/deleteUser/**",
                    "/addProject",
                    "/saveProject",
                    "/editProject/**",
                    "/deleteProject/**",
                    "/deleteBug/**"
                ).hasRole("ADMIN")

                // Admin, Developer and Tester
                .requestMatchers(
                    "/addBug",
                    "/saveBug",
                    "/editBug/**",
                    "/dashboard",
                    "/projects",
                    "/bugs",
                    "/closeBug/**",
                    "/reopenBug/**"
                ).hasAnyRole("ADMIN", "DEVELOPER", "TESTER")

                .anyRequest().authenticated()
            )

            .formLogin(Customizer.withDefaults())

            .logout(logout -> logout.permitAll());

        return http.build();
    }
}
