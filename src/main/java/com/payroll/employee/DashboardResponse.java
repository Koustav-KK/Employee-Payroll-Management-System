package com.payroll.employee;

import java.math.BigDecimal;

public class DashboardResponse
{
    private int totalEmployees;
    private BigDecimal totalPayrollExpenditure;
    private String highestPaidEmployee;
    private BigDecimal highestSalary;
    private int payrollRecordsProcessed;

    public DashboardResponse(
            int totalEmployees,
            BigDecimal totalPayrollExpenditure,
            String highestPaidEmployee,
            BigDecimal highestSalary,
            int payrollRecordsProcessed
    )
    {
        this.totalEmployees = totalEmployees;
        this.totalPayrollExpenditure = totalPayrollExpenditure;
        this.highestPaidEmployee = highestPaidEmployee;
        this.highestSalary = highestSalary;
        this.payrollRecordsProcessed = payrollRecordsProcessed;
    }

    public int getTotalEmployees() {
        return totalEmployees;
    }

    public BigDecimal getTotalPayrollExpenditure() {
        return totalPayrollExpenditure;
    }

    public String getHighestPaidEmployee() {
        return highestPaidEmployee;
    }

    public BigDecimal getHighestSalary() {
        return highestSalary;
    }

    public int getPayrollRecordsProcessed() {
        return payrollRecordsProcessed;
    }
}
