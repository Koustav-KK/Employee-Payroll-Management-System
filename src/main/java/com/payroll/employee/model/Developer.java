package com.payroll.employee.model;

import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("DEVELOPER")
public class Developer extends Employee
{
    private int projectsCompleted;

    public Developer()
    {
        super();
    }
    public Developer(String name, int id, double baseSalary, int projectsCompleted)
    {
        super(name, id, baseSalary);
        this.projectsCompleted = projectsCompleted;
    }

    @Override
    protected BigDecimal calculateSalary() {
        return getBaseSalary().add(BigDecimal.valueOf(projectsCompleted)
                .multiply(BigDecimal.valueOf(1000)));
    }

    public int getProjectsCompleted()
    {
        return projectsCompleted;
    }

    @Override
    public String getType()
    {
        return "developer";
    }

    public void setProjectsCompleted(int projectsCompleted) { this.projectsCompleted = projectsCompleted; }
}