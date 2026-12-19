package com.payroll.employee;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;



public interface UserRepository extends JpaRepository<User, Long>
{
        Optional<User> findByUsername(String username);
        boolean existsByEmployee_Id(int employeeId);
        Optional<User> findByEmployee_Id(int employeeId);

}

