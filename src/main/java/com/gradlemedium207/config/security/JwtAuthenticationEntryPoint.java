package com.gradlemedium207.config.security;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Serializable;

/**
 * JWT Authentication Entry Point for handling unauthorized requests.
 * This class is used to send 401 Unauthorized response when a user tries 
 * to access a protected resource without proper authentication.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint, Serializable {

    private static final long serialVersionUID = -7858869558953243875L;

    /**
     * This method is invoked when a user tries to access a secured REST resource without 
     * providing any credentials. We send a 401 Unauthorized response in this case.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param authException the exception that occurred during authentication
     * @throws IOException if an I/O error occurs during the response
     */
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        
        // FIXME: Consider adding more details to the error response for better client handling
        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized: Authentication token is missing or invalid");
    }
}