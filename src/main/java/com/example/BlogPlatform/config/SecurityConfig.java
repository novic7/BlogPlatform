package com.example.BlogPlatform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                http
                                .authorizeHttpRequests(authorize -> authorize
                                                // Разрешаем доступ к статике, главной странице и регистрации
                                                .requestMatchers("/register", "/css/**", "/js/**", "/", "/posts",
                                                                "/posts/{id}")
                                                .permitAll()
                                                // Все остальные запросы требуют аутентификации
                                                .anyRequest().authenticated())
                                .formLogin(form -> form
                                                .loginPage("/login")
                                                .defaultSuccessUrl("/home", true) // Перенаправляем после успешного
                                                                                  // входа
                                                .permitAll())
                                .logout(logout -> logout
                                                .logoutSuccessUrl("/") // Перенаправляем после выхода
                                                .permitAll());

                return http.build();
        }
}
