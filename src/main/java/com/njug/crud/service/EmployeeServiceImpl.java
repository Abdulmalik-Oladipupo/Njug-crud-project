package com.njug.crud.service;

import com.njug.crud.dto.EmployeeRequestDto;
import com.njug.crud.dto.EmployeeResponseDto;
import com.njug.crud.exception.DuplicateEmailException;
import com.njug.crud.exception.EmployeeNotFoundException;
import com.njug.crud.exception.ExcelProcessingException;
import com.njug.crud.exception.InvalidFileFormatException;
import com.njug.crud.mapper.EmployeeMapper;
import com.njug.crud.model.Employee;
import com.njug.crud.repository.EmployeeRepository;
import com.njug.crud.util.ExcelHelper;
import com.njug.crud.util.PdfGenerator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService{
    private final EmployeeRepository repo;
    private final EmployeeMapper mapper;

    // ==========================
    // CREATE EMPLOYEE
    // ==========================
    @Override
    public EmployeeResponseDto create(@Valid EmployeeRequestDto dto) {

        // 🔴 CHECK DUPLICATE EMAIL
        repo.findEmployeeByEmail(dto.getEmail()).ifPresent(e -> {
            throw new DuplicateEmailException("Email already exists");
        });

        // 🔴 SALARY VALIDATION
        validateSalary(dto);

        // 🔄 MAP DTO → ENTITY
        Employee emp = mapper.toEntity(dto);

        // default active
        emp.setActive(true);

        return mapper.toDto(repo.save(emp));
    }

    // ==========================
    // GET ALL WITH PAGINATION
    // ==========================
    @Override
    public Page<EmployeeResponseDto> getAll(int page, int size, String dept, Boolean active) {

        Pageable pageable = PageRequest.of(page, size);

        Page<Employee> employees = repo.findAll(pageable);

        return employees.map(mapper::toDto);
    }

    // ==========================
    // GET BY ID
    // ==========================
    @Override
    public EmployeeResponseDto getById(Long id) {

        Employee emp = repo.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));

        return mapper.toDto(emp);
    }

    // ==========================
    // UPDATE
    // ==========================
    @Override
    public EmployeeResponseDto update(Long id, EmployeeRequestDto dto) {

        Employee emp = repo.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));

        validateSalary(dto);

        // update fields
        emp.setFirstName(dto.getFirstName());
        emp.setLastName(dto.getLastName());
        emp.setEmail(dto.getEmail());
        emp.setDepartment(dto.getDepartment());
        emp.setSalary(dto.getSalary());
        emp.setDateOfJoining(dto.getDateOfJoining());

        return mapper.toDto(repo.save(emp));
    }
    @Override
    public EmployeeResponseDto patch(Long id, EmployeeRequestDto dto) {

        Employee emp = repo.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));

        // 👉 Update Department
        if (dto.getDepartment() != null) {
            emp.setDepartment(dto.getDepartment());
        }

        // 👉 Update Salary (with validation)
        if (dto.getSalary() != null) {

            BigDecimal min = (dto.getDepartment() != null
                    ? dto.getDepartment()
                    : emp.getDepartment())
                    .equalsIgnoreCase("Intern")
                    ? new BigDecimal("15000")
                    : new BigDecimal("30000");

            if (dto.getSalary().compareTo(min) < 0) {
                throw new RuntimeException("Salary below allowed minimum");
            }

            emp.setSalary(dto.getSalary());
        }

        // 👉 Update Active
        if (dto.getActive() != null) {
            emp.setActive(dto.getActive());
        }

        return mapper.toDto(repo.save(emp));
    }


    // ==========================
    // SOFT DELETE
    // ==========================
    @Override
    public void softDelete(Long id) {

        Employee emp = repo.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));

        emp.setActive(false); // 👈 soft delete
        repo.save(emp);
    }

    @Override
    public void uploadExcel(MultipartFile file) {

        if (!ExcelHelper.isExcelFile(file.getOriginalFilename())) {
            throw new InvalidFileFormatException("Only Excel files are allowed");
        }

        try {
            List<Employee> employees = ExcelHelper.excelToEmployees(file.getInputStream());
            repo.saveAll(employees);

        } catch (Exception e) {
            throw new ExcelProcessingException("Failed to upload file");
        }

    }

    @Override
    public List<EmployeeResponseDto> getBySalaryRange(BigDecimal salary, BigDecimal dto) {
        return List.of();
    }

    @Override
    public List<EmployeeResponseDto> getByDepartment(String department) {
        return List.of();
    }

    @Override
    public List<EmployeeResponseDto> getActive() {
        return List.of();
    }

    @Override
    public List<EmployeeResponseDto> getActiveEmployees(Boolean active) {
        return List.of();
    }

    @Override
    public byte[] exportToPdf() {
        List<Employee>employees = repo.findAll();
        return PdfGenerator.generateEmployeePdf(employees);
    }

    @Override
    public byte[] exportToExcel() {
        List<Employee>employees = repo.findAll();
        return ExcelHelper.generateExcel(employees);
    }

    // ==========================
    // SALARY RULE
    // ==========================
    private void validateSalary(EmployeeRequestDto dto) {

        BigDecimal min = dto.getDepartment().equalsIgnoreCase("Intern")
                ? new BigDecimal("15000")
                : new BigDecimal("30000");

        if (dto.getSalary().compareTo(min) < 0) {
            throw new RuntimeException("Salary below allowed minimum");

        }
    }

}
