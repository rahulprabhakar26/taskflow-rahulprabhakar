package com.taskflow.repository;
import java.util.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import com.taskflow.entity.Project;
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    @Query("""
            select distinct p from Project p
            left join Task t on t.project.id = p.id
            where p.owner.id = :userId or t.assignee.id = :userId
            """)
    Page<Project> findVisibleProjects(UUID userId, Pageable pageable);
}
