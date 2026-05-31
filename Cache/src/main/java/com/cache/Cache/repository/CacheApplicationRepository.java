package com.cache.Cache.repository;

import com.cache.Cache.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CacheApplicationRepository extends JpaRepository<Employee, Long> {


}
