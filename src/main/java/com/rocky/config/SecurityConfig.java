package com.rocky.config;

import com.rocky.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AccessTokenFilter accessTokenFilter;

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http,
            DaoAuthenticationProvider provider,
            CustomAuthenticationSuccessHandler successHandler,
            CustomAuthenticationFailureHandler failureHandler,
            CustomLogoutSuccessHandler logoutSuccessHandler,
            CustomAccessDeniedHandler accessDeniedHandler) throws Exception {

        http.authenticationProvider(provider)

                .authorizeHttpRequests(auth->auth

                        .requestMatchers("/login","/logout-success","/access-denied","/css/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/home/**").hasAnyRole("ADMIN","USER")
                        .anyRequest().authenticated()
                )

                .formLogin(form->form
                        .loginPage("/login")
                        .successHandler(successHandler)
                        .failureHandler(failureHandler)
                )

                .logout(logout->logout
                        .logoutSuccessHandler(logoutSuccessHandler)
                )

                .exceptionHandling(ex->ex
                        .accessDeniedHandler(accessDeniedHandler)
                );

        http.addFilterAfter(accessTokenFilter,
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}