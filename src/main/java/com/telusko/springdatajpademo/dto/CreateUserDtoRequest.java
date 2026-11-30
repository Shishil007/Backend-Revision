package com.telusko.springdatajpademo.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Request body for creating/updating a user: no id, the database assigns it
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserDtoRequest {
    @NotBlank(message = "User Name is mandatory")
    @Size(min = 3, max = 100)
    private String name;

    @Email(message = "Email is not valid")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank
    @NotNull
    private String password;
}
