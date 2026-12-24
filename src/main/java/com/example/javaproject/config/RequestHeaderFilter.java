package com.example.javaproject.config;

import com.example.javaproject.service.HelperService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

@Component
public class RequestHeaderFilter extends OncePerRequestFilter {

    @Value("${spring.application.bas64encryption}")
    String bas64encryption;

    @Autowired
    HelperService helperService;

    private final AuthenticationManager authenticationManager;

    public RequestHeaderFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }
//    //for skip url
//    @Override
//    protected boolean shouldNotFilter(HttpServletRequest request) {
//        return request.getRequestURI().equals("/user/create");
//    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        System.out.println("========== INCOMING REQUEST ==========");
        System.out.println("Request URL: " + request.getRequestURL());
        System.out.println("HTTP Method: " + request.getMethod());
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            System.out.println("Bearer Token Received: " + token);
        }
        String basic_username ="";
        String basic_password ="";
        if (token != null && token.startsWith("Basic ")) {
            try {
            token = token.substring(6);
            String decodedString = helperService.base64decode(token);
            String[] parts = decodedString.split(":", 2);
            if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                throw new IllegalArgumentException("Invalid credentials format");
            }
            basic_username =helperService.base64decode(parts[0]);
            basic_password =helperService.base64decode(parts[1]);
            // Create authentication request
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(basic_username,basic_password);
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Authenticate using DaoAuthenticationProvider
            Authentication authentication =authenticationManager.authenticate(authenticationToken);

            // Set authenticated user
            SecurityContextHolder.getContext().setAuthentication(authentication);
            System.out.println("Basic Token Received: " + token + ". And username is:"+basic_username+" and password is:"+basic_password);
            } catch (Exception exception) {
                SecurityContextHolder.clearContext();
            }
        }
//        Enumeration<String> headerNames = request.getHeaderNames();
//        while (headerNames != null && headerNames.hasMoreElements()) {
//            String headerName = headerNames.nextElement();
//            String headerValue = request.getHeader(headerName);
//            System.out.println(headerName + " : " + headerValue);
//        }
        System.out.println("======================================");
        filterChain.doFilter(request, response);
    }
}