package com.taskflow.dto.request;
import java.time.LocalDate;
import java.util.UUID;
import com.taskflow.enums.*;
import lombok.*;
@Getter 
@Setter
public class UpdateTaskRequest {
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private UUID assigneeId;
    private LocalDate dueDate;
}
