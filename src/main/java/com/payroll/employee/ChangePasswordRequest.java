package com.payroll.employee;

public record ChangePasswordRequest(String currentPassword, String newPassword) {

}
