package com.example.javaproject.config;

import com.example.javaproject.service.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
@EnableWebSecurity
public class SpringSecurity {
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

//    @Autowired
//    private RequestHeaderFilter requestHeaderFilter;

    @Autowired
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    // Password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication provider
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        // Allow UsernameNotFoundException to reach the entry point
        provider.setHideUserNotFoundExceptions(false);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationProvider authenticationProvider
    ) {
        return new ProviderManager(authenticationProvider);
        //return new org.springframework.security.authentication.ProviderManager(authenticationProvider());
    }

    ///////////// create request header filter @Bean for user basic token decode and get the username and password. So that I added below 2 methods requestHeaderFilter() and requestHeaderFilterRegistration(). To disable automatic header token validation and set decrypt username and password. And comment .httpBasic() in securityFilterChain() method add "RequestHeaderFilter requestHeaderFilter" parameter./////////////
    // Request header filter
    @Bean
    public RequestHeaderFilter requestHeaderFilter(AuthenticationManager authenticationManager) {
        return new RequestHeaderFilter(authenticationManager);
    }
    // Disable automatic servlet registration
    @Bean
    public FilterRegistrationBean<RequestHeaderFilter>
    requestHeaderFilterRegistration(RequestHeaderFilter filter) {
        FilterRegistrationBean<RequestHeaderFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
    ///////////// create request header filter @Bean for user basic token decode and get the username and password. So that I added below 2 methods requestHeaderFilter() and requestHeaderFilterRegistration(). To disable automatic header token validation and set decrypt username and password. And comment .httpBasic() in securityFilterChain() method add "RequestHeaderFilter requestHeaderFilter" parameter./////////////

    // Security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            RequestHeaderFilter requestHeaderFilter)  throws Exception {
        http.csrf(csrf -> csrf.disable())
        .authenticationProvider(authenticationProvider())
        .addFilterBefore(
               requestHeaderFilter, UsernamePasswordAuthenticationFilter.class
        )
        .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/user/create").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/jouranl-v2/**", "/user/**").authenticated()
                        .anyRequest().permitAll()
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(customAuthenticationEntryPoint)
                )
//                // Enable HTTP Basic Authentication
//                .httpBasic(basic -> basic
//                        .authenticationEntryPoint(customAuthenticationEntryPoint)
//                )
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );
        return http.build();
    }
}
