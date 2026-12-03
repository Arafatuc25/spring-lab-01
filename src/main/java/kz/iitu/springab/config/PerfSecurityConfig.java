package kz.iitu.springab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration(proxyBeanMethods = false)
@Profile("perf")
public class PerfSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain perfFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/slow")
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/slow").permitAll()
                        .anyRequest().denyAll()
                );

        return http.build();
    }
}