package com.scm.config;

import com.scm.helper.Message;
import com.scm.helper.MessageType;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AuthenticationFailureHandlerImpl implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {

        if (exception instanceof DisabledException){

            // user is disabled atm
            HttpSession session = request.getSession();
            session.setAttribute("message", Message.builder().content("Account is disabled and needs verification, an email with verification link has been sent to your email address!").type(MessageType.red).build());
            response.sendRedirect("/login");

        }else {
            response.sendRedirect("/login?error=true");
        }

    }
}
