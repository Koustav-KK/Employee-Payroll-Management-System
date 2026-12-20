package com.payroll.employee;
import org.springframework.stereotype.Service;

import com.payroll.employee.model.Employee;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@Service
public class PayrollService {
    private final PayrollRepository payrollRepository;
    private final EmployeeService employeeService;
    private final AuditService auditService;

    public PayrollService(
            PayrollRepository payrollRepository,
            EmployeeService employeeService,
            AuditService auditService) {

        this.payrollRepository = payrollRepository;
        this.employeeService = employeeService;
        this.auditService = auditService;
    }

    @Transactional
    public List<Payroll> processMonthlyPayroll(int month, int year) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException(
                    "Month must be between 1 (January) and 12 (December)"
            );
        }

        if (year < 2000 || year > YearMonth.now().getYear() + 1) {
            throw new IllegalArgumentException("Invalid payroll year");
        }

        List<Employee> employees = employeeService.getEmployees();

        List<Payroll> processedPayrolls = new ArrayList<>();

        LocalDate lastDayOfMonth = YearMonth.of(year, month).atEndOfMonth();

        for(Employee employee : employees)
        {
            if (employee.getJoiningDate() != null
                    && employee.getJoiningDate().isAfter(lastDayOfMonth))
            {
                continue;
            }
            if (payrollRepository.existsByEmployee_IdAndMonthAndYear(
                    employee.getId(), month, year))
            {
                continue;
            }

            Payroll payroll = new Payroll();

            payroll.setEmployee(employee);
            payroll.setMonth(month);
            payroll.setYear(year);
            payroll.setBaseSalary(employee.getBaseSalary());

            BigDecimal calculatedSalary = employee.getCalculatedSalary();
            payroll.setCalculatedSalary(calculatedSalary);

            processedPayrolls.add(payrollRepository.save(payroll));
        }
        auditService.record(AuditAction.PAYROLL_PROCESSED, "PAYROLL",
                String.format("%d-%02d", year, month),
                processedPayrolls.size() + " new payroll records");
        return processedPayrolls;
    }


    public List<Payroll> getPayrollHistory(int employeeId) {
        return payrollRepository
                .findByEmployee_IdOrderByYearDescMonthDesc(employeeId);
    }
}

