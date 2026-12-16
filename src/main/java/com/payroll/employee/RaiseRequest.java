package com.payroll.employee;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public class RaiseRequest
{
    @NotBlank
    private String type;

    @NotNull
    @PositiveOrZero
    private Double value;

    public String getType()
    {
        return type;
    }

    public Double getValue() {
        return value;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setValue(Double value) {
        this.value = value;
    }
}
