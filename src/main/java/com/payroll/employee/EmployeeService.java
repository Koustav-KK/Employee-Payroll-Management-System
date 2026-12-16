package com.payroll.employee;

import com.payroll.employee.model.Employee;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import com.payroll.employee.model.Manager;
import com.payroll.employee.model.Developer;
import com.payroll.employee.model.Intern;
import com.payroll.employee.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.math.BigDecimal;

@Service
public class EmployeeService
{
    private static final Logger logger =
            LoggerFactory.getLogger(EmployeeService.class);
    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository)
    {
        this.employeeRepository = employeeRepository;
    }

    public Employee createEmployee(EmployeeRequest request)
    {
        if(employeeRepository.existsById(request.getId()))
        {
            throw new DuplicateEmployeeException();
        }
        if(request.getBaseSalary() < 0){
            throw new InvalidEmployeeException();
        }

        if(request.getType().equals("manager"))
        {
            if(request.getTeamSize() == null || request.getTeamSize() < 0)
            {
                throw new InvalidEmployeeException();
            }
            Manager manager = new Manager(
                    request.getName(),
                    request.getId(),
                    request.getBaseSalary(),
                    request.getTeamSize()
            );

            applyDetails(manager, request);
            employeeRepository.save(manager);
            logger.info("Manager created successfully with ID: {}", manager.getId());

            return manager;
        }

        if(request.getType().equals("developer"))
        {
            if(request.getProjectsCompleted() == null || request.getProjectsCompleted() < 0)
            {
                throw new InvalidEmployeeException();
            }
            Developer developer = new Developer(
                    request.getName(),
                    request.getId(),
                    request.getBaseSalary(),
                    request.getProjectsCompleted()
            );

            applyDetails(developer, request);
            employeeRepository.save(developer);
            logger.info("Developer created successfully with ID: {}",developer.getId());
            return developer;
        }

        if(request.getType().equals("intern"))
        {
            Intern intern = new Intern(
                    request.getName(),
                    request.getId(),
                    request.getBaseSalary()
            );

            applyDetails(intern, request);
            employeeRepository.save(intern);
            logger.info("Intern created successfully with ID: {}", intern.getId());
            return intern;
        }

        if(request.getType().equals("employee")) {
            Employee employee = new Employee(
                    request.getName(),
                    request.getId(),
                    request.getBaseSalary()
            );

            applyDetails(employee, request);
            employeeRepository.save(employee);
            logger.info("Employee created successfully with ID: {}", employee.getId());

            return employee;
        }
        throw new InvalidEmployeeException();
    }
    private void applyDetails(Employee employee, EmployeeRequest request)
    {
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setJoiningDate(request.getJoiningDate());
    }

    public List<Employee> getEmployees()
    {
        return employeeRepository.findByActiveTrue();
    }

    public Employee getEmployeeById(int id)
    {
        return employeeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(EmployeeNotFoundException::new);

    }

    public void deleteEmployee(int id)
    {
        Employee employee = employeeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(EmployeeNotFoundException::new);

        employee.setActive(false);
        employeeRepository.save(employee);

        logger.info("Employee deactivated with ID: {}", id);
    }

    @Transactional
    public Employee updateEmployee(int id, EmployeeUpdateRequest request)
    {
        Employee employee = employeeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(EmployeeNotFoundException::new);

        if(request.getBaseSalary() < 0){
            throw new InvalidEmployeeException();
        }


        employee.setName(request.getName());
        employee.setBaseSalary(BigDecimal.valueOf(request.getBaseSalary()));

        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setJoiningDate(request.getJoiningDate());
        if (employee instanceof Manager manager && request.getTeamSize() != null) {
            manager.setTeamSize(request.getTeamSize());
        }
        if (employee instanceof Developer developer && request.getProjectsCompleted() != null) {
            developer.setProjectsCompleted(request.getProjectsCompleted());
        }

        logger.info("Employee updated successfully with ID: {}", id);

        return employee;
    }

    @Transactional
    public Employee raiseSalary(int id, RaiseRequest request)
    {
        Employee employee = employeeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(EmployeeNotFoundException::new);

        if (request.getValue() < 0) {
            throw new InvalidEmployeeException();
        }

        if (request.getType().equals("fixed")) {
            employee.raiseSalary(request.getValue());
        } else if (request.getType().equals("percentage")) {
            employee.raiseSalaryPercentage(request.getValue());
        } else {
            throw new InvalidEmployeeException();
        }
        logger.info("Salary raised successfully for employee ID: {}", id);
        return employee;
    }
}