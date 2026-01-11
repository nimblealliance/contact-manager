package com.scm.controller;

import com.scm.DTO.UserForm;
import com.scm.entity.User;
import com.scm.helper.LoggedInUserInfo;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/user")
@Slf4j
public class UserController {


    private final UserService userService;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String userDashboard(){
        return "user/dashboard";
    }

    @GetMapping("/profile")
    public String userProfile(Authentication authentication , Model model){

        return "user/profile";
    }

    @GetMapping("/edit")
    public String editProfile(Model model , Authentication authentication){

        String userName= LoggedInUserInfo.getEmailOfLoggedInUser(authentication);
        User user = userService.getUserByEmail(userName);

        UserForm userForm = new UserForm();

        userForm.setName(user.getName());
        userForm.setEmail(user.getEmail());
        userForm.setPassword(user.getPassword());
        userForm.setPhoneNumber(user.getPhoneNumber());
        userForm.setAbout(user.getAbout());

        model.addAttribute("userForm" , userForm);

        return "user/update_profile_view";


    }


    @PostMapping("/update-profile")
    public String updateProfile(@Valid @ModelAttribute UserForm userForm , BindingResult bindingResult , Authentication authentication , HttpSession httpSession){

        if (bindingResult.hasErrors()){
            httpSession.setAttribute("message", Message.builder().content("Please correct the following errors").type(MessageType.red).build());
            return "user/update_profile_view";
        }

        String userName= LoggedInUserInfo.getEmailOfLoggedInUser(authentication);

        User existingUser = userService.getUserByEmail(userName);
        existingUser.setEmail(userForm.getEmail());
        existingUser.setName(userForm.getName());
        existingUser.setPassword(userForm.getPassword());
        existingUser.setPhoneNumber(userForm.getPhoneNumber());
        existingUser.setAbout(userForm.getAbout());

        userService.updateUser(existingUser);

        return "user/profile";
    }




}
