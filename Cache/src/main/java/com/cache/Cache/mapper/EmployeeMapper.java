package com.cache.Cache.mapper;

import com.cache.Cache.model.Employee;
import com.cache.Cache.model.EmployeeDto;

public class EmployeeMapper {

    public static EmployeeDto mapToEmployeeDto(Employee employee) {
        return new EmployeeDto(employee.getName(), employee.getDepartment(), employee.getSalary());
    }
    public static Employee mapToEmployee(EmployeeDto employeeDto) {
        return new Employee(employeeDto.getName(), employeeDto.getDepartment(), employeeDto.getSalary());
    }
}
