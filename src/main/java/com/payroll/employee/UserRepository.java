package com.payroll.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;



public interface UserRepository extends JpaRepository<User, Long>
{
        Optional<User> findByUsername(String username);
        boolean existsByEmployee_Id(int employeeId);
        Optional<User> findByEmployee_Id(int employeeId);

        @Modifying
        @Transactional
        @Query("update User u set u.lastSeenAt = :now where u.id = :id")
        void touchLastSeen(@Param("id") Long id, @Param("now") Instant now);

}

