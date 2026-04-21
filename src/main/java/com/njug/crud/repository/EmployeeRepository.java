package com.njug.crud.repository;

import com.njug.crud.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByDepartment(String department);

    Optional<Employee> findEmployeeByEmail(String email);

    List<Employee> findByActiveTrue();
    @Query("Select e From Employee e WHERE e.salary BETWEEN : min AND : max")
    List<Employee> findEmployeeBySalaryRange(@Param("min")BigDecimal min, @Param("max")BigDecimal max);
        }
