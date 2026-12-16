package com.payroll.employee.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.DiscriminatorColumn;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "employee_type")
public class Employee
{

    private String name;
    private String photoUrl;

    @Id
    private int id;
    private BigDecimal baseSalary;
    private static int totalEmployees = 0;
    private boolean active = true;
    private String email;
    private String phone;
    private String department;
    private String designation;
    private LocalDate joiningDate;

    public Employee(String name, int id, double baseSalary)
    {
        this.name = name;
        this.id = id;
        this.baseSalary = BigDecimal.valueOf(baseSalary);
        totalEmployees++;

    }

    public Employee()
    {
        this.name = "Unknown";
        this.id = 0;
        this.baseSalary = BigDecimal.ZERO;
        totalEmployees = totalEmployees + 1;
    }

    public String getName()
    {
        return name;
    }

    public int getId()
    {
        return id;
    }

    public BigDecimal getBaseSalary()
    {
        return baseSalary;
    }

    public static int getTotalEmployees()
    {
        return totalEmployees;
    }

    protected BigDecimal calculateSalary()
    {
        return baseSalary;
    }

    public BigDecimal getCalculatedSalary()
    {
        return calculateSalary();
    }

    public String getPhotoUrl()
    {
        return photoUrl;
    }

    public String getType()
    {
        return "employee";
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

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }

    public boolean isActive()
    {
        return active;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public void setBaseSalary(BigDecimal baseSalary)
    {
        this.baseSalary = baseSalary;
    }

    public void setPhotoUrl(String photoUrl)
    {
        this.photoUrl = photoUrl;
    }

    public void setActive(boolean active)
    {
        this.active = active;
    }

    public void raiseSalary(double amount) {
        baseSalary = baseSalary.add(BigDecimal.valueOf(amount));
    }

    public void raiseSalaryPercentage(double percent) {
        BigDecimal increment = baseSalary
                .multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        baseSalary = baseSalary.add(increment);
    }
}