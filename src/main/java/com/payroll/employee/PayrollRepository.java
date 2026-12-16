package com.payroll.employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PayrollRepository extends JpaRepository<Payroll, Long>{

    boolean existsByEmployee_IdAndMonthAndYear(
            int employeeId,
            int month,
            int year
    );

    List<Payroll> findByEmployee_IdOrderByYearDescMonthDesc(int employeeId);

    List<Payroll> findByMonthAndYear(int month, int year);

}



