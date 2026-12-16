package com.payroll.employee;

import jakarta.validation.constraints.*;
import java.time.LocalDate;                                   // NEW

public class EmployeeUpdateRequest
{
    @NotBlank
    private String name;

    @NotNull
    @PositiveOrZero
    private Double baseSalary;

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

    @NotNull(message = "Joining date is required")            // NEW
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;

    @PositiveOrZero(message = "Team size cannot be negative")
    private Integer teamSize;

    @PositiveOrZero(message = "Projects completed cannot be negative")
    private Integer projectsCompleted;

    public String getName()
    {
        return name;
    }

    public Double getBaseSalary()
    {
        return baseSalary;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setBaseSalary(Double baseSalary)
    {
        this.baseSalary = baseSalary;
    }

    public Integer getTeamSize() {
        return teamSize;
    }

    public void setTeamSize(Integer teamSize) {
        this.teamSize = teamSize;
    }

    public Integer getProjectsCompleted() {
        return projectsCompleted;
    }

    public void setProjectsCompleted(Integer projectsCompleted) {
        this.projectsCompleted = projectsCompleted;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public LocalDate getJoiningDate() {                        // NEW
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {        // NEW
        this.joiningDate = joiningDate;
    }
}