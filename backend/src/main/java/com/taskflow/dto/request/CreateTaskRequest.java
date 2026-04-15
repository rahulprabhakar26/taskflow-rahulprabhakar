package com.taskflow.dto.request;
import java.time.LocalDate;
import java.util.UUID;
import com.taskflow.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
@Getter 
@Setter
public class CreateTaskRequest {
    @NotBlank 
    private String title;
    private String description;
    private TaskPriority priority;
    private UUID assigneeId;
    private LocalDate dueDate;
}
