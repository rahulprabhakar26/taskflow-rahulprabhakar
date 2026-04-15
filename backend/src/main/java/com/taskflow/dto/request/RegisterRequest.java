package com.taskflow.dto.request;
import jakarta.validation.constraints.*;
import lombok.*;
@Getter @Setter
public class RegisterRequest {
    @NotBlank 
    private String name;
    @NotBlank 
    @Email 
    private String email;
    @NotBlank 
    private String password;
}
