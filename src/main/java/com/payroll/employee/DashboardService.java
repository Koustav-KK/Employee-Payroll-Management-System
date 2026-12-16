
package com.payroll.employee;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    private final PayrollRepository payrollRepository;
    private final EmployeeService employeeService;

    public DashboardService(
            PayrollRepository payrollRepository,
            EmployeeService employeeService) {
        this.payrollRepository = payrollRepository;
        this.employeeService = employeeService;
    }

    public BigDecimal getTotalPayrollExpenditure(int month, int year) {
        List<Payroll> payrolls =
                payrollRepository.findByMonthAndYear(month, year);

        BigDecimal total = BigDecimal.ZERO;

        for (Payroll payroll : payrolls) {
            total = total.add(payroll.getCalculatedSalary());
        }

        return total;
    }

    public Payroll getHighestPaidEmployee(int month, int year) {
        List<Payroll> payrolls =
                payrollRepository.findByMonthAndYear(month, year);

        return payrolls.stream()
                .max((p1, p2) ->
                        p1.getCalculatedSalary()
                                .compareTo(p2.getCalculatedSalary()))
                .orElse(null);
    }

    public int getTotalEmployees() {
        return employeeService.getEmployees().size();
    }

    public DashboardResponse getDashboard(int month, int year) {

        List<Payroll> payrolls =
                payrollRepository.findByMonthAndYear(month, year);

        BigDecimal totalExpenditure =
                getTotalPayrollExpenditure(month, year);

        Payroll highestPaid =
                getHighestPaidEmployee(month, year);

        String highestPaidName = null;
        BigDecimal highestSalary = BigDecimal.ZERO;

        if (highestPaid != null) {
            highestPaidName = highestPaid.getEmployee().getName();
            highestSalary = highestPaid.getCalculatedSalary();
        }

        return new DashboardResponse(
                getTotalEmployees(),
                totalExpenditure,
                highestPaidName,
                highestSalary,
                payrolls.size()
        );
    }
}
