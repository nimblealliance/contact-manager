package com.scm.controller;

import com.scm.DTO.UserForm;
import com.scm.entity.Providers;
import com.scm.entity.User;
import com.scm.helper.Message;
import com.scm.helper.MessageType;
import com.scm.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class PageController {

    private final UserService userService;

    @Autowired
    public PageController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping("/home")
    public String home(){
        return "home";
    }

    @RequestMapping("/")
    public String index(){
        return "redirect:/home";
    }


    @RequestMapping("/about")
    public String aboutPage(){
        return "about";
    }


    @RequestMapping("/services")
    public String servicesPage(){
        return "services";
    }

    @RequestMapping("/contactus")
    public String contactPage(){
        return "contactus";
    }

    //to login
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    //to send signup view
    @RequestMapping("/signup")
    public String signUP(Model model){
        UserForm userForm = new UserForm();
        model.addAttribute("userForm",userForm);
        return "signup";
    }

    //to send registration view
    @PostMapping("/do-register")
    public String processSignUp(@Valid @ModelAttribute UserForm userForm , BindingResult bindingResult, HttpSession session){
        System.out.println("Processing registration");

        if(bindingResult.hasErrors()){
            return "signup";

        }

        User user= User.builder()
                .name(userForm.getName())
                .email(userForm.getEmail())
                .password(userForm.getPassword())
                .about(userForm.getAbout())
                .phoneNumber(userForm.getPhoneNumber())
                .provider(Providers.SELF)
                .enabled(false)
                .build();

        User savedUser = userService.saveUser(user);

        System.out.println("Saved user :"+ savedUser.toString());

        Message message = Message.builder().content("Registration Successful! You need to verify your email before logging in , an email with verification link has been sent to your email address.").type(MessageType.green).build();
        session.setAttribute("message",message);

        return "redirect:/signup";
    }


}
