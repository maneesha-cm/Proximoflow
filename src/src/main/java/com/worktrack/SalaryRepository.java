package com.worktrack;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalaryRepository extends JpaRepository<Salary, Long> {
    List<Salary> findByCompanyIdAndPeriod(Long companyId, String period);
    List<Salary> findByUserIdAndCompanyIdOrderByPeriodDesc(Long userId, Long companyId);
    Optional<Salary> findByUserIdAndPeriod(Long userId, String period);
}