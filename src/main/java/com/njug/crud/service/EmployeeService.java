package com.njug.crud.service;

import com.njug.crud.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;


public interface EmployeeService {
    EmployeeResponseDto create(EmployeeRequestDto dto);

    // GET ALL (with pagination)
    Page<EmployeeResponseDto> getAll(int page, int size, String department, Boolean active);

    // GET BY ID
    EmployeeResponseDto getById(Long id);

    // UPDATE
    EmployeeResponseDto update(Long id, EmployeeRequestDto dto);

    EmployeeResponseDto patch(Long id, EmployeeRequestDto dto);

    // DELETE (SOFT)
    void softDelete(Long id);
    void uploadExcel(MultipartFile file);


    List<EmployeeResponseDto> getBySalaryRange(BigDecimal salary, BigDecimal dto);

    List<EmployeeResponseDto> getByDepartment(String department);


    List<EmployeeResponseDto> getActive();

    List<EmployeeResponseDto> getActiveEmployees(Boolean active);
    byte[] exportToPdf();

    byte[] exportToExcel();
}