package com.taskflow.dto.response;
import java.util.UUID;
import lombok.*;
@Getter 
@Builder 
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private UserDto user;
    @Getter 
    @Builder 
    @AllArgsConstructor
    public static class UserDto {
        private UUID id;
        private String name;
        private String email;
    }
}
