package com.example.javaproject.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class HelperService {
    public String base64decode(String str) {
        String decodedString ="";
        try {
            if(str==null || str.equals("")){
                System.out.println("base64decode empty string." );
            } else {
                byte[] decodedBytes = Base64.getDecoder().decode(str);
                decodedString = new String(decodedBytes, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            System.out.println("base64decode error. "+e.getMessage());
        }
        return decodedString;
    }

    public String base64encode(String str) {
        String encodedString = "";
        try {
            if(str==null || str.equals("")){
                System.out.println("base64encode empty string." );
            } else {
                byte[] encodedBytes = str.getBytes(StandardCharsets.UTF_8);
                encodedString = Base64.getEncoder().encodeToString(encodedBytes);
            }
        } catch (Exception e) {
            System.out.println("base64encode error: " + e.getMessage());
        }
        return encodedString;
    }

    public boolean isJsonRequest(HttpServletRequest request) {
        Boolean contentType = false;
        try {
            String contentTypeis = request.getContentType();
            contentType = contentTypeis != null && contentTypeis.toLowerCase().contains("application/json");
        } catch (Exception e) {
            System.out.println("isJsonRequest error: " + e.getMessage());
        }
        return contentType;
    }

}
