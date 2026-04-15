package com.taskflow.dto.response;
import java.time.LocalDateTime;
import java.util.*;
import com.taskflow.entity.Project;
import lombok.*;
@Getter 
@Builder
public class ProjectResponse {
    private UUID id;
    private String name;
    private String description;
    private UUID ownerId;
    private LocalDateTime createdAt;
    private List<TaskResponse> tasks;
    public static ProjectResponse fromEntity(Project p, List<TaskResponse> tasks) {
        return ProjectResponse.builder().id(p.getId()).name(p.getName()).description(p.getDescription())
            .ownerId(p.getOwner().getId()).createdAt(p.getCreatedAt()).tasks(tasks).build();
    }
    public static ProjectResponse fromEntity(Project p) { return fromEntity(p, List.of()); }
}
