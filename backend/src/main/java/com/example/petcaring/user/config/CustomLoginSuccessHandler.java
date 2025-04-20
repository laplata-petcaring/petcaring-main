package com.example.petcaring.user.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class CustomLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication)
      throws IOException {
        String redirectURL = request.getParameter("redirect");
        System.out.println("Redirect target: " + redirectURL);

        if (redirectURL != null && !redirectURL.isBlank()) {
            response.sendRedirect(redirectURL);
        } else {
            response.sendRedirect("/main");
        }
    }
}

