package com.taskflow.repository;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import com.taskflow.entity.Task;
import com.taskflow.enums.TaskStatus;
public interface TaskRepository extends JpaRepository<Task, UUID> {
    @Query("""
            select t from Task t
            where t.project.id = :projectId
            and (:status is null or t.status = :status)
            and (:assigneeId is null or t.assignee.id = :assigneeId)
            """)
    Page<Task> findByProjectWithFilters(UUID projectId, TaskStatus status, UUID assigneeId, Pageable pageable);
    List<Task> findByProjectId(UUID projectId);
    @Query(value = "select status, count(*) from tasks where project_id = :projectId group by status", nativeQuery = true)
    List<Object[]> countByStatus(@Param("projectId") UUID projectId);
    @Query(value = """
            select t.assignee_id, coalesce(u.name, 'Unassigned') as assignee_name, count(*)
            from tasks t left join users u on t.assignee_id = u.id
            where t.project_id = :projectId
            group by t.assignee_id, assignee_name
            """, nativeQuery = true)
    List<Object[]> countByAssignee(@Param("projectId") UUID projectId);
    long countByProjectId(UUID projectId);
}
