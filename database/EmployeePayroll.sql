CREATE DATABASE EmployeePayroll;

USE EmployeePayroll;
GO

CREATE USER payroll_app for LOGIN payroll_app;
GO

ALTER ROLE db_datareader ADD MEMBER payroll_app;
ALTER ROLE db_datawriter ADD MEMBER payroll_app;
GO