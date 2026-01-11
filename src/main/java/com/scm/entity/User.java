package com.scm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Table(name="users")
public class User {

    @Id
    private String userId;

    @Column(name = "user_name" , nullable = false)
    private String name;

    @Column(unique = true , nullable = false)
    private String email;

    private String password;

    @Column(length = 10000)
    private String about;

    @Column(length = 10000)
    private String profilePic;

    private String phoneNumber;

    private boolean enabled=false;

    private boolean emailVerified=false;

    private boolean phoneVerified=false;

    @Enumerated(EnumType.STRING)
    private Providers provider=Providers.SELF;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL , fetch = FetchType.LAZY , orphanRemoval = true)
    private List<Contacts> contactList = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Roles userRoles=Roles.USER;

    private String emailToken;


}
