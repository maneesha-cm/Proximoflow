package com.worktrack;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsernameIgnoreCase(String username);
    List<User> findByActiveTrueOrderByName();
    List<User> findByActiveTrueAndCompanyIdOrderByName(Long companyId);

    /** People a task of this company can be given to: its own staff and the admins. */
    @Query("select u from User u left join u.company c "
            + "where u.active = true and (c.id = :companyId or u.role = :admin) order by u.name")
    List<User> assignable(@Param("companyId") Long companyId, @Param("admin") Role admin);
}