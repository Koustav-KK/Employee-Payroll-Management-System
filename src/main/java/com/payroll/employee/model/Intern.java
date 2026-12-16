package com.payroll.employee.model;


import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("INTERN")
public class Intern extends Employee
{

    public Intern()
    {
        super();
    }
    public Intern(String name, int id, double baseSalary)
    {
        super(name, id, baseSalary);
    }

    @Override
    protected BigDecimal calculateSalary() {
        return getBaseSalary();
    }

    @Override
    public String getType() {
        return "intern";
    }
}