package com.example.javaproject.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Enumeration;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

@Component
public class RequestHeaderFilter extends OncePerRequestFilter {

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
            token = token.substring(6);
            byte[] decodedBytes = Base64.getDecoder().decode(token);
            String decodedString = new String(decodedBytes,StandardCharsets.UTF_8);
            String[] parts = decodedString.split(":", 2);
            basic_username =parts[0];
            basic_password =parts[1];
            System.out.println("Basic Token Received: " + token + ". And username is:"+basic_username+" and password is:"+basic_password);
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