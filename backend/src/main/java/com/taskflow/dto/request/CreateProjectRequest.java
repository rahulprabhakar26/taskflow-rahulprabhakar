package com.taskflow.dto.request;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
@Getter
@Setter
public class CreateProjectRequest {
    @NotBlank private String name;
    private String description;
}
