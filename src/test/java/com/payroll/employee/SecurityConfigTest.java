package com.payroll.employee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Test
    void dashboardWithoutTokenShouldReturn401() throws Exception {
        mockMvc.perform(get("/dashboard")
                        .param("month", "10")
                        .param("year", "2026"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void employeesWithoutTokenShouldReturn401() throws Exception {
        mockMvc.perform(get("/employees"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void employeeTokenShouldNotAccessDashboard() throws Exception {
        String token = jwtService.generateToken("rahul", "EMPLOYEE");

        mockMvc.perform(get("/dashboard")
                        .param("month", "10")
                        .param("year", "2026")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminTokenShouldAccessDashboard() throws Exception {
        String token = jwtService.generateToken("admin", "ADMIN");

        mockMvc.perform(get("/dashboard")
                        .param("month", "10")
                        .param("year", "2026")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void employeeShouldNotAccessAnotherEmployeesPayrollHistory()
            throws Exception {

        String token = jwtService.generateToken("rahul", "EMPLOYEE");

        mockMvc.perform(get("/payroll/employee/102/history")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void employeeShouldNotAccessAnotherEmployeesPayslip() throws Exception {
        String token = jwtService.generateToken("rahul", "EMPLOYEE");

        mockMvc.perform(get("/payroll/2/payslip")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}