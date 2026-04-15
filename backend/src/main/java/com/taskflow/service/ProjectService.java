package com.taskflow.service;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.taskflow.dto.request.*;
import com.taskflow.dto.response.*;
import com.taskflow.entity.*;
import com.taskflow.exception.*;
import com.taskflow.repository.*;
import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class ProjectService {
 private final ProjectRepository projectRepository; 
 private final UserRepository userRepository; 
 private final TaskRepository taskRepository; 
 private final TaskService taskService;
 public Map<String,Object> listVisibleProjects(UUID userId, int page, int limit){
     Page<Project> projectsPage = projectRepository.findVisibleProjects(userId, PageRequest.of(page, limit)); 
       return Map.of("projects", projectsPage.getContent().stream().map(ProjectResponse::fromEntity).toList(), "pagination", Map.of("page", projectsPage.getNumber(), "limit", projectsPage.getSize(), 
       "totalItems", projectsPage.getTotalElements(), "totalPages", projectsPage.getTotalPages()));
 }
 public ProjectResponse createProject(UUID userId, CreateProjectRequest r){ 
    User owner=userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user not found")); 
    return ProjectResponse.fromEntity(projectRepository.save(Project.builder().name(r.getName()).description(r.getDescription()).owner(owner).build())); 
}
 public ProjectResponse getProjectById(UUID userId, UUID id){ 
    Project p=projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("project not found")); 
    ensureVisible(userId,p); return ProjectResponse.fromEntity(p,taskRepository.findByProjectId(id).stream().map(TaskResponse::fromEntity).toList()); 
}
 public ProjectResponse updateProject(UUID userId, UUID id, UpdateProjectRequest r){ 
    Project p=projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("project not found")); 
    ensureOwner(userId,p); if(r.getName()!=null&&!r.getName().isBlank())p.setName(r.getName()); 
    if(r.getDescription()!=null)p.setDescription(r.getDescription()); 
    return ProjectResponse.fromEntity(projectRepository.save(p)); 
}
 public void deleteProject(UUID userId, UUID id){ 
    Project p=projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("project not found")); 
 ensureOwner(userId,p); projectRepository.delete(p); 
}
 public Map<String,Object> projectStats(UUID userId, UUID id){ 
    Project p=projectRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("project not found")); 
    ensureVisible(userId,p); return taskService.getStats(id); 
}
 private void ensureOwner(UUID userId, Project p){ 
    if(!p.getOwner().getId().equals(userId)) throw new ForbiddenException("forbidden"); 
}
 private void ensureVisible(UUID userId, Project p){ 
    if(p.getOwner().getId().equals(userId)) return; 
    boolean assigned=taskRepository.findByProjectWithFilters(p.getId(),null,userId,PageRequest.of(0,1)).hasContent(); if(!assigned) throw new ResourceNotFoundException("project not found"); 
}
}
