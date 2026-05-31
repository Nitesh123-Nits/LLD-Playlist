package com.cache.Cache.controller;

import com.cache.Cache.model.Employee;
import com.cache.Cache.service.CacheApplicationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CacheAplplicationController {

    private static CacheApplicationService cacheApplicationService;

    public CacheAplplicationController(CacheApplicationService cacheApplicationService) {
        this.cacheApplicationService = cacheApplicationService;
    }

    @GetMapping
    public String health() {
        return "Running healthy on port 8000";
    }

    @GetMapping("/allEmployees")
    public List<Employee> getAllEmployees() {
        return cacheApplicationService.getAllEmployees();
    }

    @PostMapping("/addEmployee")
    public String addEmployee( @RequestBody Employee employee) {
        System.out.println(employee);
        cacheApplicationService.addEmployee(employee);
        return "Employee added successfully";
    }

    @GetMapping("/employeeById/{id}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return cacheApplicationService.getEmployeeById(id);
    }

    @PutMapping("/updateEmployee")
    public String updateEmployee(@RequestBody Employee employee) {
        cacheApplicationService.updatEmployee(employee);
        return "Employee updated successfully";
    }


    @DeleteMapping("/deleteEmployee/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        cacheApplicationService.deleteEmployee(id);
        return "Employee with  id: "+ id+"  deleted successfully";
    }

}
