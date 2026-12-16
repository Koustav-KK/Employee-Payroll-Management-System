package com.payroll.employee.repository;

import com.payroll.employee.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer>
{
    List<Employee> findByActiveTrue();

    Optional<Employee> findByIdAndActiveTrue(int id);
}