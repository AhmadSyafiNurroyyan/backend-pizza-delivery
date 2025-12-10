package com.kelompok1.pizzadelivery.config;

import com.kelompok1.pizzadelivery.security.JwtAuthenticationFilter;
import com.kelompok1.pizzadelivery.security.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  @Autowired
  private UserDetailsServiceImpl userDetailsService;

  @Autowired
  private JwtAuthenticationFilter jwtAuthenticationFilter;

  @Bean
  public PasswordEncoder passwordEncoder() {
    // Plain text password (NO ENCRYPTION) - untuk development only!
    return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
  }

  @Bean
  public DaoAuthenticationProvider authenticationProvider() {
    DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
    authProvider.setUserDetailsService(userDetailsService);
    authProvider.setPasswordEncoder(passwordEncoder());
    return authProvider;
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
    return authConfig.getAuthenticationManager();
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http, CorsConfigurationSource corsConfigurationSource)
      throws Exception {
    http
        // CORS harus diproses PERTAMA sebelum security checks lainnya
        .cors(cors -> cors.configurationSource(corsConfigurationSource))
        // Disable CSRF untuk REST API
        .csrf(csrf -> csrf.disable())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            // Public endpoints - untuk guest (tidak perlu login)
            .requestMatchers(
                "/",
                "/index.html",
                "/api/register",
                "/api/login",
                "/api/auth/**",
                "/api/menu/**",
                "/api/categories/**",
                "/api/outlets",
                "/api/outlets/**",
                "/api/debug/**",
                "/actuator/health",
                "/health",
                "/error")
            .permitAll()
            // Static resources (CSS, JS, images, etc.)
            .requestMatchers("/static/**", "/css/**", "/js/**", "/images/**", "/*.html", "/*.css", "/*.js").permitAll()
            // Staff UI endpoints (temporary public untuk testing)
            .requestMatchers("/api/orders/staff/**", "/api/orders/*/status/staff").permitAll()
            // Driver UI endpoints (temporary public untuk testing)
            .requestMatchers("/api/orders/driver/**").permitAll()
            // USER endpoints - BUTUH LOGIN SEBAGAI USER!
            .requestMatchers("/api/orders/**", "/api/me/**", "/api/user/**").hasRole("USER")
            // STAFF endpoints
            .requestMatchers("/api/staff/**").hasRole("STAFF")
            .anyRequest().permitAll()) // UBAH dari authenticated() ke permitAll() untuk testing
        .authenticationProvider(authenticationProvider())
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
