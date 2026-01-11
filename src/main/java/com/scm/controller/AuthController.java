package com.scm.controller;

import com.scm.entity.User;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.service.EmailService;
import com.scm.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final EmailService emailService;

    @Autowired
    public AuthController(UserService userService, EmailService emailService) {
        this.userService = userService;
        this.emailService = emailService;
    }


    @GetMapping("/verify-email")
    public String verifyEmail(@RequestParam String token , HttpSession session){

        User user = userService.getUserByToken(token);

        if (user != null){
            if (user.getEmailToken().equalsIgnoreCase(token)){
                user.setEmailVerified(true);
                user.setEnabled(true);
                userService.updateUser(user);
                session.setAttribute("message" , Message.builder().content("Your Email has been verified! You can now log in to your account.").type(MessageType.green).build());
                return "success_page";
            }

            session.setAttribute("message" , Message.builder().content("Email not verified! Token is not associated with the user").type(MessageType.red).build());
            return "error_page";
        }

        session.setAttribute("message" , Message.builder().content("Email could not be verified! Click the below button to resend verification link to your email address.").type(MessageType.red).build());
        return "error_page";
    }


}
