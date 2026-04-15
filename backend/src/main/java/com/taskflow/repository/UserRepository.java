package com.taskflow.repository;
import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;
import com.taskflow.entity.User;
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
}
