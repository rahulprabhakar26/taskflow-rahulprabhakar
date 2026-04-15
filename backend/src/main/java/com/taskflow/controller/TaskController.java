package com.taskflow.controller;

import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taskflow.dto.request.CreateTaskRequest;
import com.taskflow.dto.request.UpdateTaskRequest;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.enums.TaskStatus;
import com.taskflow.service.TaskService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/projects/{id}/tasks")
    public ResponseEntity<Map<String, Object>> getProjectTasks(Authentication authentication, @PathVariable UUID id,
            @RequestParam(required = false) TaskStatus status, @RequestParam(required = false) UUID assignee,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(taskService.getProjectTasks(UUID.fromString(authentication.getName()), id, status, assignee, page, limit));
    }

    @PostMapping("/projects/{id}/tasks")
    public ResponseEntity<TaskResponse> createTask(Authentication authentication, @PathVariable UUID id,
            @Valid @RequestBody CreateTaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.createTask(UUID.fromString(authentication.getName()), id, request));
    }

    @PatchMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> updateTask(Authentication authentication, @PathVariable UUID id,
            @RequestBody UpdateTaskRequest request) {
        return ResponseEntity.ok(taskService.updateTask(UUID.fromString(authentication.getName()), id, request));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(Authentication authentication, @PathVariable UUID id) {
        taskService.deleteTask(UUID.fromString(authentication.getName()), id);
        return ResponseEntity.noContent().build();
    }
}
