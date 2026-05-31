package com.cache.Cache.service;


import com.cache.Cache.exception.EmployeeNotFoundException;
import com.cache.Cache.model.Employee;
import com.cache.Cache.repository.CacheApplicationRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CacheApplicationService {

    private static  CacheApplicationRepository cacheApplicationRepository;

    public CacheApplicationService(CacheApplicationRepository cacheApplicationRepository) {
        this.cacheApplicationRepository = cacheApplicationRepository;
    }
    @Cacheable(cacheNames = "employees",key="'allEmployees'")
    public List<Employee> getAllEmployees() {

        return cacheApplicationRepository.findAll();
    }
    @CachePut(cacheNames = "employees",key = "result.id")
    public Employee addEmployee(Employee employee) {

        return cacheApplicationRepository.save(employee);
    }
//    @Cacheable(cacheNames = "employees",key="#id")
    public Employee getEmployeeById(Long id) {
        Employee employee= cacheApplicationRepository.findById(id).orElse(null);
        if(employee == null) {
            throw new EmployeeNotFoundException("Employee with id: "+id+" not found");
        }
        return employee;
    }
    @CachePut(cacheNames = "employees",key="#employee.i/d")
    public String updatEmployee(Employee employee) {
        Employee existingEmployee = cacheApplicationRepository.findById(employee.getId()).orElse(null);
        System.out.println("Employee from DB: "+existingEmployee);
        if(existingEmployee == null) {
            throw new EmployeeNotFoundException("Employee with id: "+employee.getId()+" not found");
        }
        cacheApplicationRepository.save(employee);
        return "Employee updated successfully";
    }
    @CacheEvict(cacheNames = "employees",key="#id")
    public void deleteEmployee(Long id) {
        Employee employee = cacheApplicationRepository.findById(id).orElse(null);
        if(employee == null) {
            throw new EmployeeNotFoundException("Employee with id: "+id+" not found");
        }
        cacheApplicationRepository.deleteById(id);
    }
}
