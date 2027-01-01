package com.example.javaproject.config;

import com.example.javaproject.service.HelperService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Enumeration;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

@Component
public class RequestHeaderFilter extends OncePerRequestFilter {

    @Value("${spring.application.bas64encryption}")
    Boolean bas64encryption;

    @Autowired
    HelperService helperService;

    @Autowired
    private ObjectMapper objectMapper;

    private final AuthenticationManager authenticationManager;

    public RequestHeaderFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }
    //for skip url
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String servletPath = request.getServletPath();
        // Apply this filter only to REST API requests and skip web/ URL
        return servletPath.startsWith("/web/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        // 1. BASIC AUTHENTICATION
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
            basic_username =parts[0];//helperService.base64decode(parts[0]);
            basic_password =parts[1];//helperService.base64decode(parts[1]);
            // Create authentication request
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(basic_username,basic_password);
            authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // Authenticate using DaoAuthenticationProvider
            Authentication authentication =authenticationManager.authenticate(authenticationToken);

            // Set authenticated user
            SecurityContextHolder.getContext().setAuthentication(authentication);

            System.out.println("Basic Token Received: " + token + ". And username is:"+basic_username+" and password is:"+basic_password);
            }  catch (AuthenticationException exception) {

            SecurityContextHolder.clearContext();
            System.out.println("Authentication failed: " + exception.getClass().getSimpleName());
            System.out.println("Reason: " + exception.getMessage());

            }catch (Exception exception) {
                SecurityContextHolder.clearContext();
                System.out.println("Failed in doFilterInternal! Reason: " + exception.getMessage());
            }
        }
//        Enumeration<String> headerNames = request.getHeaderNames();
//        while (headerNames != null && headerNames.hasMoreElements()) {
//            String headerName = headerNames.nextElement();
//            String headerValue = request.getHeader(headerName);
//            System.out.println(headerName + " : " + headerValue);
//        }
        System.out.println("======================================");

        // 2. REQUEST BASE64 DECODING
        HttpServletRequest processedRequest = request;

        if (bas64encryption && helperService.isJsonRequest(request)) {
            try {
                byte[] requestBytes = request.getInputStream().readAllBytes();
                if (requestBytes.length > 0) {
                    JsonNode jsonNode = objectMapper.readTree(requestBytes);
                    if (jsonNode != null && jsonNode.has("request_data")) {
                        String encodedData = jsonNode.get("request_data").asText();
                        byte[] decodedData = Base64.getDecoder().decode(encodedData);
                        if(decodedData.length > 0){
                            processedRequest =  new CachedBodyHttpServletRequest(request, decodedData);
                            System.out.println("Request Base64 decoding successful.");
                        } else {
                            // Request empty content.
                            processedRequest = new CachedBodyHttpServletRequest(request, requestBytes);
                            System.out.println("Request empty content.");
                        }
                    } else {
                        // Normal JSON request: preserve original body
                        processedRequest = new CachedBodyHttpServletRequest(request, requestBytes);
                        System.out.println("Normal JSON request received.");
                    }
                }
            } catch (Exception exception) {
                System.out.println("Request decoding failed: " + exception.getMessage());
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,"Invalid Base64 request data");
                return;
            }
        }
            // 3. RESPONSE BASE64 ENCODING
            if (!Boolean.TRUE.equals(bas64encryption)) {// Normal response when Base64 encryption is disabled
                     filterChain.doFilter(processedRequest, response);
                     return;
            }
            ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(response);
            try {
                filterChain.doFilter(processedRequest, wrappedResponse);
                byte[] originalResponse = wrappedResponse.getContentAsByteArray();
//                String contentType = wrappedResponse.getContentType();
//                int status = wrappedResponse.getStatus();
                if (bas64encryption && originalResponse.length > 0 &&
                        wrappedResponse.getContentType() != null &&
                        wrappedResponse.getContentType().contains("application/json") &&
                        wrappedResponse.getStatus() != HttpServletResponse.SC_NO_CONTENT) {
                    String encodedResponse = Base64.getEncoder().encodeToString(originalResponse);
                    String responseJson = objectMapper.writeValueAsString(
                            java.util.Map.of("response_data", encodedResponse)
                    );
                    wrappedResponse.resetBuffer();
                    wrappedResponse.setContentType("application/json");
                    wrappedResponse.setCharacterEncoding("UTF-8");
                    wrappedResponse.getOutputStream().write( responseJson.getBytes(StandardCharsets.UTF_8));
                    System.out.println("Response Base64 encoding successful.");
                }
                wrappedResponse.copyBodyToResponse();
            } catch (Exception exception) {
                System.out.println("Response encoding failed: " + exception.getMessage());
                response.sendError( HttpServletResponse.SC_BAD_REQUEST,"Invalid Base64 request data");
                return;
            }

            System.out.println("========== REQUEST COMPLETED ==========");

    }

    // Custom request wrapper containing the decoded JSON body
    private static class CachedBodyHttpServletRequest extends HttpServletRequestWrapper {

        private final byte[] cachedBody;

        public CachedBodyHttpServletRequest(
                HttpServletRequest request,
                byte[] decodedBody
        ) {
            super(request);
            this.cachedBody = decodedBody;
        }

        @Override
        public ServletInputStream getInputStream() {

            ByteArrayInputStream inputStream = new ByteArrayInputStream(cachedBody);

            return new ServletInputStream() {

                @Override
                public int read() {
                    return inputStream.read();
                }

                @Override
                public boolean isFinished() {
                    return inputStream.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                    throw new UnsupportedOperationException();
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(
                    new InputStreamReader(getInputStream(), StandardCharsets.UTF_8)
            );
        }

        @Override
        public int getContentLength() {
            return cachedBody.length;
        }

        @Override
        public long getContentLengthLong() {
            return cachedBody.length;
        }
    }
}


