
package com.payroll.employee;

import com.payroll.employee.model.Employee;
import com.payroll.employee.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createEmployeeShouldSaveEmployee() {
        EmployeeRequest request = new EmployeeRequest();
        request.setId(101);
        request.setName("Rahul");
        request.setBaseSalary(25000.0);
        request.setType("employee");

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Employee result = employeeService.createEmployee(request);

        assertNotNull(result);
        assertEquals("Rahul", result.getName());
        assertEquals(0, new BigDecimal("25000")
                .compareTo(result.getBaseSalary()));
    }

    @Test
    void createEmployeeShouldRejectNegativeSalary() {
        EmployeeRequest request = new EmployeeRequest();
        request.setId(105);
        request.setName("Rahul");
        request.setBaseSalary(-5000.0);
        request.setType("employee");

        assertThrows(
                InvalidEmployeeException.class,
                () -> employeeService.createEmployee(request)
        );
    }

    @Test
    void createEmployeeShouldRejectInvalidType() {
        EmployeeRequest request = new EmployeeRequest();
        request.setId(106);
        request.setName("Rahul");
        request.setBaseSalary(25000.0);
        request.setType("unknown");

        assertThrows(
                InvalidEmployeeException.class,
                () -> employeeService.createEmployee(request)
        );
    }


    @Test
    void createEmployeeShouldRejectDuplicateId() {
        EmployeeRequest request = new EmployeeRequest();
        request.setId(101);
        request.setName("Rahul");
        request.setBaseSalary(25000.0);
        request.setType("employee");

        when(employeeRepository.existsById(101)).thenReturn(true);

        assertThrows(
                DuplicateEmployeeException.class,
                () -> employeeService.createEmployee(request)
        );

        verify(employeeRepository).existsById(101);
    }


    @Test
    void percentageRaiseShouldUpdateEmployeeSalary() {
        Employee employee = new Employee("Rahul", 110, 25000.0);

        employee.raiseSalaryPercentage(7.5);

        assertEquals(
                0,
                new BigDecimal("26875.00").compareTo(employee.getBaseSalary())
        );
    }

    @Test
    void percentageRaiseShouldHandleDecimalSalary() {
        Employee employee = new Employee("Rahul", 111, 1000.0);

        employee.raiseSalaryPercentage(10.25);

        assertEquals(
                0,
                new BigDecimal("1102.50").compareTo(employee.getBaseSalary())
        );
    }


}
