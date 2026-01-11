package com.scm.controller;

import com.scm.entity.User;
import com.scm.helper.LoggedInUserInfo;
import com.scm.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@Slf4j
public class RootController {

    private final UserService userService;

    @Autowired
    public RootController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute
    public void addLoggedInUserInfo(Model model , Authentication authentication){

        if (authentication==null){
            return;
        }

        String username = LoggedInUserInfo.getEmailOfLoggedInUser(authentication);
        log.info("User name : " + username);

        User user = userService.getUserByEmail(username);

        model.addAttribute("loggedInUser" , user);
    }

}
