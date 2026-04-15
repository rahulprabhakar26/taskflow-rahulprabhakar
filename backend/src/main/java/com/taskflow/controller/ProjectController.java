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

import com.taskflow.dto.request.CreateProjectRequest;
import com.taskflow.dto.request.UpdateProjectRequest;
import com.taskflow.dto.response.ProjectResponse;
import com.taskflow.service.ProjectService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getProjects(Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(projectService.listVisibleProjects(UUID.fromString(authentication.getName()), page, limit));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(Authentication authentication, @Valid @RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.createProject(UUID.fromString(authentication.getName()), request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProject(Authentication authentication, @PathVariable UUID id) {
        return ResponseEntity.ok(projectService.getProjectById(UUID.fromString(authentication.getName()), id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ProjectResponse> updateProject(Authentication authentication, @PathVariable UUID id,
            @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(UUID.fromString(authentication.getName()), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(Authentication authentication, @PathVariable UUID id) {
        projectService.deleteProject(UUID.fromString(authentication.getName()), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> getStats(Authentication authentication, @PathVariable UUID id) {
        return ResponseEntity.ok(projectService.projectStats(UUID.fromString(authentication.getName()), id));
    }
}
