package com.worktrack;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByUserIdAndDay(Long userId, LocalDate day);
    List<Attendance> findByCompanyIdAndDayBetween(Long companyId, LocalDate from, LocalDate to);
    List<Attendance> findByUserIdAndDayBetween(Long userId, LocalDate from, LocalDate to);
}