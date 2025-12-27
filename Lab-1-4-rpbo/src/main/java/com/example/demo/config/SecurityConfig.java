package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        CsrfTokenRequestAttributeHandler requestHandler = new CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName("_csrf");

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(requestHandler)
                        .ignoringRequestMatchers(
                                "/public/**",
                                "/error"
                        )
                )

                .authorizeHttpRequests(authz -> authz
                        //ПУБЛИЧНЫЕ ENDPOINTS
                        .requestMatchers("/public/**", "/error").permitAll()

                        //ДЛЯ ВСЕХ АВТОРИЗОВАННЫХ (USER & ADMIN)
                        .requestMatchers(HttpMethod.GET, "/**").hasAnyRole("USER", "ADMIN")

                        //ДЛЯ USER
                        // 1. Переводы (транзакции)
                        .requestMatchers(HttpMethod.POST, "/transactions").hasAnyRole("USER", "ADMIN")

                        // 2. Кредиты
                        .requestMatchers(HttpMethod.POST, "/loans/take").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/loans/{loanId}/repay").hasAnyRole("USER", "ADMIN")

                        // 3. Конвертация валют
                        .requestMatchers(HttpMethod.POST, "/exchange/convert").hasAnyRole("USER", "ADMIN")

                        // 4. Кредитные карты
                        .requestMatchers(HttpMethod.POST, "/credit-cards/apply").hasAnyRole("USER", "ADMIN")

                        // 5. Депозиты
                        .requestMatchers(HttpMethod.POST, "/deposits/open").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/deposits/{depositId}/close").hasAnyRole("USER", "ADMIN")

                        // 6. Операции со счетами
                        .requestMatchers(HttpMethod.POST, "/accounts/{accountId}/accrue-interest").hasAnyRole("USER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/accounts/{accountId}/close-account").hasAnyRole("USER", "ADMIN")

                        //ТОЛЬКО ДЛЯ ADMIN
                        // 1. Установка курсов валют
                        .requestMatchers(HttpMethod.POST, "/exchange/rate").hasRole("ADMIN")

                        // 2. Управление кредитными картами
                        .requestMatchers(HttpMethod.POST, "/credit-cards/applications/{applicationId}/approve").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/credit-cards/applications/{applicationId}/reject").hasRole("ADMIN")

                        // 3. Управление счетами (CRUD)
                        .requestMatchers(HttpMethod.POST, "/accounts").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/accounts/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/accounts/{id}").hasRole("ADMIN")

                        // 4. Управление картами (CRUD)
                        .requestMatchers(HttpMethod.POST, "/cards").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/cards/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/cards/{id}").hasRole("ADMIN")

                        // 5. Управление клиентами (CRUD)
                        .requestMatchers(HttpMethod.POST, "/customers").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/customers/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/customers/{id}").hasRole("ADMIN")

                        // 6. Управление транзакциями (изменение и удаление)
                        .requestMatchers(HttpMethod.PUT, "/transactions/{id}").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/transactions/{id}").hasRole("ADMIN")

                        // 7. ВСЕ ОСТАЛЬНЫЕ POST/PUT/DELETE
                        .requestMatchers(HttpMethod.POST, "/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/**").hasRole("ADMIN")

                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}