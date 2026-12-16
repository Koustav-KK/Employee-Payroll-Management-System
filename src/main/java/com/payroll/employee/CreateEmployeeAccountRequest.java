package com.payroll.employee;

public class CreateEmployeeAccountRequest {

    private int employeeId;
    private String username;
    private String password;

    public int getEmployeeId() {
        return employeeId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}