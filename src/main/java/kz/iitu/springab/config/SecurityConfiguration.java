package kz.iitu.springab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/css/**")
                        .permitAll()

                        // REST API: создание книги — только для администратора
                        .requestMatchers(HttpMethod.POST, "/api/books")
                        .hasRole("ADMIN")

                        // REST API: список книг, поиск по автору и чтение по ID
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/books",
                                "/api/books/{id:[0-9]+}"
                        )
                        .hasAnyRole("USER", "ADMIN")

                        // Страницы каталога
                        .requestMatchers(HttpMethod.GET, "/books", "/books/**")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/books/*/edit")
                        .hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/books", "/books/**")
                        .hasRole("ADMIN")

                        // Административные страницы
                        .requestMatchers("/admin", "/admin/**")
                        .hasRole("ADMIN")

                        // Лаба 13: просмотр списка кэшей
                        .requestMatchers(HttpMethod.GET, "/actuator/caches")
                        .hasRole("ADMIN")

                        .anyRequest()
                        .denyAll()
                )
                .formLogin(form -> form
                        .defaultSuccessUrl("/books", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/?logout")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}