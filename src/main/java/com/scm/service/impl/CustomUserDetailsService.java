package com.scm.service.impl;

import com.scm.config.CustomUserDetails;
import com.scm.entity.User;
import com.scm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private UserRepository userRepository;

    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        //getting user from db
        User user = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User with " + username + " not found"));

        //setting the user inside SecurityContext
        return new CustomUserDetails(user);
    }
}
