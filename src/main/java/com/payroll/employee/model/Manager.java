package com.payroll.employee.model;

import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("MANAGER")
public class Manager extends Employee
{
    private int teamSize;

    public Manager()
    {
        super();
    }

    public Manager(String name, int id, double baseSalary, int teamSize)
    {
        super(name,id,baseSalary);
        this.teamSize = teamSize;

    }

    public int getTeamSize() {
        return teamSize;
    }

    @Override
    public String getType()
    {
        return "manager";
    }

    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }

    @Override
    protected BigDecimal calculateSalary() {
        return getBaseSalary().add(
                BigDecimal.valueOf(teamSize).multiply(BigDecimal.valueOf(500))
        );
    }
}