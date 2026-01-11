package com.scm.DTO;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class UserForm {

    @NotBlank(message = "Username is required")
    @Size(min = 3 , message = "Min 3 characters required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min= 6 , message = "Min 3 characters required")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Size(min = 5 , max = 10 , message = "Invalid Phone number")
    private String phoneNumber;

    private String about;

}
