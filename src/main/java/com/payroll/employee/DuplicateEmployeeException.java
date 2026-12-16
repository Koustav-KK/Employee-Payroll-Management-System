
package com.payroll.employee;

public class DuplicateEmployeeException extends RuntimeException {

    public DuplicateEmployeeException() {
        super("Employee ID already exists");
    }
}
