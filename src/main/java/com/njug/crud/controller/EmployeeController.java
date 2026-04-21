package com.njug.crud.controller;

import com.njug.crud.dto.EmployeeRequestDto;
import com.njug.crud.dto.EmployeeResponseDto;
import com.njug.crud.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@RequestMapping("/api/v1/employees")
@RestController
@RequiredArgsConstructor
@Tag(name = "Employee API", description = "Operations on employees")
public class EmployeeController {

    private final EmployeeService service;

    // ==========================
    // CREATE
    // ==========================
    @Operation(summary = "Create a new employee")
    @PostMapping
    public ResponseEntity<EmployeeResponseDto> create(
            @Valid @RequestBody EmployeeRequestDto dto) {

        return ResponseEntity
                .status(201)
                .body(service.create(dto));
    }

    // ==========================
    // GET ALL (PAGINATION)
    // ==========================
    @Operation(summary = "Get all employees (paginated)")
    @GetMapping
    public ResponseEntity<Page<EmployeeResponseDto>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "Engineer") String department,
            @RequestParam(defaultValue = "true") Boolean active) {

        return ResponseEntity.ok(service.getAll(page, size, department, active));
    }

    // ==========================
    // GET BY ID
    // ==========================
    @Operation(summary = "Get employee by ID")
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDto> getById(@PathVariable Long id) {

        return ResponseEntity.ok(service.getById(id));
    }

    // ==========================
    // UPDATE (FULL)
    // ==========================
    @Operation(summary = "Update employee بالكامل (PUT)")
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDto dto) {

        return ResponseEntity.ok(service.update(id, dto));
    }

    // ==========================
    // PATCH (PARTIAL)
    // ==========================
    @Operation(summary = "Partially update employee (salary, department, active only)")
    @PatchMapping("/{id}")
    public ResponseEntity<EmployeeResponseDto> patch(
            @PathVariable Long id,
            @RequestBody EmployeeRequestDto dto) {

        return ResponseEntity.ok(service.patch(id, dto));
    }

    // ==========================
    // DELETE (SOFT)
    // ==========================
    @Operation(summary = "Soft delete employee")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {

        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    // ==========================
    // FILTER: DEPARTMENT
    // ==========================
    @Operation(summary = "Get employees by department")
    @GetMapping("/department")
    public ResponseEntity<List<EmployeeResponseDto>> getByDepartment(
            @RequestParam String department) {

        return ResponseEntity.ok(service.getByDepartment(department));
    }

    // ==========================
    // FILTER: ACTIVE
    // ==========================
    @Operation(summary = "Get active employees")
    @GetMapping("/active")
    public ResponseEntity<List<EmployeeResponseDto>> getActive() {

        return ResponseEntity.ok(service.getActiveEmployees(true));
    }

    // ==========================
    // FILTER: SALARY RANGE
    // ==========================
    @Operation(summary = "Get employees by salary range")
    @GetMapping("/salary-range")
    public ResponseEntity<List<EmployeeResponseDto>> getBySalaryRange(
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {

        return ResponseEntity.ok(service.getBySalaryRange(min, max));
    }

    // ==========================
    // EXCEL UPLOAD
    // ==========================
    @Operation(summary = "Upload employees via Excel file")
    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(
            @RequestParam("file") MultipartFile file) {

        service.uploadExcel(file);
        return ResponseEntity.ok("File uploaded successfully");
    }

    // ==========================
    // PDF EXPORT
    // ==========================
    @Operation(summary = "Download employees as PDF")
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf() {

        byte[] pdf = service.exportToPdf();

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=employees.pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel() {

        byte[] data = service.exportToExcel();

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=employees.xlsx")
                .header("Content-Type", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .body(data);
    }

    }

