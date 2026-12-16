package com.payroll.employee;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class EmployeeRequest {
    @Pattern(
            regexp = "employee|manager|developer|intern",
            message = "Type must be employee, manager, developer, or intern"
    )
    @NotBlank
    private String type;

    @NotBlank(message = "Employee name cannot be blank")
    private String name;

    @NotNull
    @Positive
    private Integer id;

    @NotNull
    @PositiveOrZero
    private Double baseSalary;

    @PositiveOrZero
    private Integer teamSize;

    @PositiveOrZero
    private Integer projectsCompleted;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is not valid")
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
    private String phone;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Designation is required")
    private String designation;

    @NotNull(message = "Joining date is required")
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Integer getId() {
        return id;
    }

    public Double getBaseSalary() {
        return baseSalary;
    }

    public Integer getTeamSize() {
        return teamSize;
    }

    public Integer getProjectsCompleted() {
        return projectsCompleted;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setBaseSalary(Double baseSalary) {
        this.baseSalary = baseSalary;
    }

    public void setTeamSize(Integer teamSize) {
        this.teamSize = teamSize;
    }

    public void setProjectsCompleted(Integer projectsCompleted) {
        this.projectsCompleted = projectsCompleted;
    }
}