package com.worktrack;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByCompanyIdOrderByDueAsc(Long companyId);
    long countByCompanyIdAndStatusNot(Long companyId, Status status);
}