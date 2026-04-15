package com.taskflow.dto.response;
import java.time.*;
import java.util.UUID;
import com.taskflow.entity.Task;
import com.taskflow.enums.*;
import lombok.*;
@Getter 
@Builder
public class TaskResponse {
    private UUID id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private UUID projectId;
    private UUID assigneeId;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    public static TaskResponse fromEntity(Task task) {
        return TaskResponse.builder().id(task.getId()).title(task.getTitle()).description(task.getDescription())
            .status(task.getStatus()).priority(task.getPriority()).projectId(task.getProject().getId())
            .assigneeId(task.getAssignee()==null?null:task.getAssignee().getId()).dueDate(task.getDueDate())
            .createdAt(task.getCreatedAt()).updatedAt(task.getUpdatedAt()).build();
    }
}
