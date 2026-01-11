package com.scm;

import com.scm.entity.Roles;
import com.scm.entity.User;
import com.scm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

@SpringBootApplication
public class ScmApplication implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(ScmApplication.class, args);

	}

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public ScmApplication(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setName("admin");
        user.setEmail("admin@gmail.com");
        user.setPassword(passwordEncoder.encode("admin"));
        user.setUserRoles(Roles.ADMIN);
        user.setEnabled(true);
        user.setEmailVerified(true);
        user.setPhoneVerified(true);
        user.setPhoneNumber("0000000000");
        user.setAbout("Dummy user created initially");

        userRepository.findByEmail("admin@gmail.com").ifPresentOrElse( user1 -> {} , () -> {
            userRepository.save(user);
        });

    }
}
