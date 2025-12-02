package com.kelompok1.pizzadelivery.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();

    // Allow all origins for Railway deployment
    configuration.setAllowedOriginPatterns(List.of("*"));

    // Allow common HTTP methods
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));

    // Allow common headers including Authorization
    configuration.setAllowedHeaders(Arrays.asList("*"));

    // Expose headers that the browser can access
    configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));

    // Allow credentials - diperlukan untuk cookies dan Authorization headers
    configuration.setAllowCredentials(true);

    // Max age for preflight requests (1 hour)
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);

    return source;
  }
}
