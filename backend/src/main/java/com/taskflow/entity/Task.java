package com.taskflow.entity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import com.taskflow.enums.TaskPriority;
import com.taskflow.enums.TaskStatus;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Table(name = "tasks")
@Getter 
@Setter 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class Task {
    @Id 
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false) 
    private String title;
    @Column(columnDefinition = "TEXT") 
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) 
    private TaskStatus status;
    @Enumerated(EnumType.STRING) @Column(nullable = false) 
    private TaskPriority priority;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "project_id", nullable = false)
    private Project project;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "assignee_id")
    private User assignee;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "created_by")
    private User createdBy;
    @Column(name = "due_date") 
    private LocalDate dueDate;
    @CreationTimestamp @Column(name = "created_at", updatable = false) 
    private LocalDateTime createdAt;
    @UpdateTimestamp @Column(name = "updated_at") 
    private LocalDateTime updatedAt;
}
