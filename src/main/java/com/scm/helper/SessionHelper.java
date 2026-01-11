package com.scm.helper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class SessionHelper {

    public static void removeMessage(){

        /*
        *  this class is used to remove the message "Registration successful" once it is show and the page is refreshed , we remove the attribute named "message" that we set page controller
        *  this class's object is used in message.html
        *
        */
        try{
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            HttpSession session = request.getSession();
            session.removeAttribute("message");
        }catch (Exception e){

        }

    }

}
