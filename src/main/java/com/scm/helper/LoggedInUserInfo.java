package com.scm.helper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Slf4j
public class LoggedInUserInfo {

    public static String getEmailOfLoggedInUser(Authentication authentication){

        if (authentication instanceof OAuth2AuthenticationToken) {

            var aOAuth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;
            var clientId = aOAuth2AuthenticationToken.getAuthorizedClientRegistrationId();

            var oauth2User = (OAuth2User) authentication.getPrincipal();
            String username = "";

            if (clientId.equalsIgnoreCase("google")) {

                // signed in with google
                log.info("Getting email from google");
                username = oauth2User.getAttribute("email").toString();

            } else if (clientId.equalsIgnoreCase("github")) {

                // signed in with github
                log.info("Getting email from github");
                username = oauth2User.getAttribute("email").toString();
            }

            // sign with facebook
            return username;

        }

        // otherwise , the user logged in using email ID
        return authentication.getName();
    }




}
