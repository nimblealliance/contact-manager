package com.scm.service.impl;

import com.scm.entity.Roles;
import com.scm.entity.User;
import com.scm.exception.ResourceNotFoundException;
import com.scm.helper.EmailVerificationHelper;
import com.scm.repository.UserRepository;
import com.scm.service.EmailService;
import com.scm.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EmailService emailService;


    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Autowired
    public UserServiceImpl(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }


    @Override
    public User saveUser(User user) {

        String userId = UUID.randomUUID().toString();
        user.setUserId(userId);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setUserRoles(Roles.USER);

        String emailToken = UUID.randomUUID().toString();
        String emailLink = EmailVerificationHelper.getLinkForEmailVerification(emailToken);
        user.setEmailToken(emailToken);

        User savedUser = userRepository.save(user);
        emailService.sendEmail(user.getEmail() , "Verify Your Account | Smart Contact Manager" , emailLink);

        return savedUser;

    }

    @Override
    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<User> updateUser(User user) {
        User existingUser = userRepository.findById(user.getUserId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        existingUser.setAbout(user.getAbout());
        existingUser.setPhoneNumber(user.getPhoneNumber());
        existingUser.setProfilePic(user.getProfilePic());
        existingUser.setEnabled(user.isEnabled());
        existingUser.setEmailVerified(user.isEmailVerified());
        existingUser.setPhoneVerified(user.isPhoneVerified());
        existingUser.setProvider(user.getProvider());

        User savedUser = userRepository.save(existingUser);
        return Optional.ofNullable(savedUser);
    }

    @Override
    public void deleteUser(String id) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(existingUser);
    }

    @Override
    public boolean isUserExist(String userId) {
        return userRepository.existsById(userId);
    }

    @Override
    public boolean isUserExistByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User getUserByEmail(String email) {
       return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    public User getUserByToken(String token) {
        return userRepository.findByEmailToken(token).orElse(null);
    }


}
