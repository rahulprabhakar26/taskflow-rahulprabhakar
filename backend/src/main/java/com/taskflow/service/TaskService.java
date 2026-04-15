package com.taskflow.service;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import com.taskflow.dto.request.*;
import com.taskflow.dto.response.TaskResponse;
import com.taskflow.entity.*;
import com.taskflow.enums.*;
import com.taskflow.exception.*;
import com.taskflow.repository.*;
import lombok.RequiredArgsConstructor;
@Service
@RequiredArgsConstructor
public class TaskService {
 private final TaskRepository taskRepository; 
 private final ProjectRepository projectRepository; 
 private final UserRepository userRepository;
 public Map<String,Object> getProjectTasks(UUID userId, UUID projectId, TaskStatus status, UUID assigneeId, int page, int limit){ 
    Project p=projectRepository.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("project not found")); 
    ensureVisible(userId,p); Page<Task> tasksPage = taskRepository.findByProjectWithFilters(projectId,status,assigneeId,PageRequest.of(page, limit)); 
    return Map.of("tasks",tasksPage.getContent().stream().map(TaskResponse::fromEntity).toList(), 
    "pagination", Map.of("page", tasksPage.getNumber(), "limit", tasksPage.getSize(), "totalItems", tasksPage.getTotalElements(), "totalPages", tasksPage.getTotalPages())); 
}
 public TaskResponse createTask(UUID userId, UUID projectId, CreateTaskRequest r){ 
    Project p=projectRepository.findById(projectId).orElseThrow(() -> new ResourceNotFoundException("project not found")); 
    ensureVisible(userId,p); User creator=userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("user not found")); 
    Task t=Task.builder().title(r.getTitle()).description(r.getDescription()).status(TaskStatus.todo).priority(r.getPriority()==null?TaskPriority.medium:r.getPriority()).project(p).assignee(getAssignee(r.getAssigneeId())).createdBy(creator).dueDate(r.getDueDate()).build(); 
    return TaskResponse.fromEntity(taskRepository.save(t)); 
}
 public TaskResponse updateTask(UUID userId, UUID id, UpdateTaskRequest r){ 
    Task t=taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("task not found")); 
    ensureVisible(userId,t.getProject()); if(r.getTitle()!=null)t.setTitle(r.getTitle()); if(r.getDescription()!=null)t.setDescription(r.getDescription()); 
    if(r.getStatus()!=null)t.setStatus(r.getStatus()); 
    if(r.getPriority()!=null)t.setPriority(r.getPriority()); 
    if(r.getAssigneeId()!=null)t.setAssignee(getAssignee(r.getAssigneeId())); 
    if(r.getDueDate()!=null)t.setDueDate(r.getDueDate()); 
    return TaskResponse.fromEntity(taskRepository.save(t)); 
}
 public void deleteTask(UUID userId, UUID id){ 
    Task t=taskRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("task not found")); 
    boolean owner=t.getProject().getOwner().getId().equals(userId); boolean creator=t.getCreatedBy()!=null&&t.getCreatedBy().getId().equals(userId); 
    if(!owner&&!creator) throw new ForbiddenException("forbidden"); 
    taskRepository.delete(t); 
}
 public Map<String,Object> getStats(UUID projectId){ Map<String,Long> s=new HashMap<>(Map.of("todo",0L,"in_progress",0L,"done",0L)); 
 taskRepository.countByStatus(projectId).forEach(r->s.put((String)r[0],((Number)r[1]).longValue())); 
 List<Map<String,Object>> a=taskRepository.countByAssignee(projectId).stream().map(r->Map.<String,Object>of("assigneeId",r[0]==null?null:UUID.fromString(r[0].toString()),"assigneeName",r[1].toString(),"count",((Number)r[2]).longValue())).toList(); 
 return Map.of("total",taskRepository.countByProjectId(projectId),"byStatus",s,"byAssignee",a); 
}
 private User getAssignee(UUID id){ 
    if(id==null)return null; 
    return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("assignee not found")); 
}
 private void ensureVisible(UUID userId, Project p){ 
    if(p.getOwner().getId().equals(userId)) return; 
    boolean assigned=taskRepository.findByProjectWithFilters(p.getId(),null,userId,PageRequest.of(0,1)).hasContent(); 
    if(!assigned) throw new ResourceNotFoundException("project not found"); }
}
