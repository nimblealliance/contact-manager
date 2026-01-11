package com.scm.config;

import com.scm.entity.Providers;
import com.scm.entity.Roles;
import com.scm.entity.User;
import com.scm.exception.UserAlreadyExistsException;
import com.scm.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@Slf4j
public class AuthenticationSuccessHandlerImpl implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;

    @Autowired
    public AuthenticationSuccessHandlerImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        
        log.info("Running authentication success handler");

        //identify the provider first
        var oauth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;
        String oauth2ProviderName = oauth2AuthenticationToken.getAuthorizedClientRegistrationId().toString();

        //this info is coming from oauth2 provider , eg. google , github etc . we use authentication object to access it
        DefaultOAuth2User user = (DefaultOAuth2User) authentication.getPrincipal();

        //create a new user
        user.getAttributes().forEach((x ,y) -> log.info("{} {}", x, y));
        User newUser = new User();
        newUser.setUserId(UUID.randomUUID().toString());

        String email = user.getAttribute("email").toString();
        newUser.setEmail(email);

        newUser.setName(user.getAttribute("name").toString());
        newUser.setUserRoles(Roles.USER);
        newUser.setPassword("password"); //dummy password
        newUser.setEnabled(true);
        newUser.setEmailVerified(true);

        if (oauth2ProviderName.equalsIgnoreCase("google")){
            //things specific to google
            String picture = user.getAttribute("picture").toString();
            newUser.setProfilePic(picture);
            newUser.setProvider(Providers.GOOGLE);
            newUser.setAbout("This account is created using google");

        } else { //github stuff
            String picture = user.getAttribute("avatar_url").toString();
            newUser.setProfilePic(picture);
            newUser.setProvider(Providers.GITHUB);
            newUser.setAbout("This account is created using github");
        }

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("User with email : "+email+" already exists in db");
        }
        userRepository.save(newUser);
        log.info("User saved :{}", email);

        new DefaultRedirectStrategy().sendRedirect(request,response,"/user/profile");
    }
}
