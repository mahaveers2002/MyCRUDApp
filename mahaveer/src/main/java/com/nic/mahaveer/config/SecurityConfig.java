package com.nic.mahaveer.config;

import com.nic.mahaveer.filter.JwtFilter;
import com.nic.mahaveer.service.MyUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final MyUserDetailsService myUserDetailsService;
    private final JwtFilter jwtFilter;

    public SecurityConfig(MyUserDetailsService myUserDetailsService, JwtFilter jwtFilter) {
        this.myUserDetailsService = myUserDetailsService;
        this.jwtFilter = jwtFilter;
                                                              //injecting MyUserDetailsService and JwtFilter (by making constructors)
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())                                   // disables CSRF since JWT already protects
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()                                // anyone can login/signup
                        .requestMatchers("/admin/**").hasRole("ADMIN")                          // can be accessed by ADMIN only
                        .requestMatchers("/user/**").hasAnyRole("USER", "ADMIN")         // can be accessed by both USER and ADMIN
                        .anyRequest().authenticated()                                                     // other requests must be authenticated.
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
                                                                                                                 // (No sessions are stored in server memory)
        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(myUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
                                                    // Use MyUserDetailsService to fetch user details from DB.
                                                    // Use BCryptPasswordEncoder for password matching.
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
                                                     //AuthenticationManager → central interface for authentication
                                                     //uses AuthenticationProvider to check credentials.
    }
}
