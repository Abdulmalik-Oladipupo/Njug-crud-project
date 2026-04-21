package com.njug.crud.mapper;
import com.njug.crud.dto.*;
import com.njug.crud.model.Employee;
import org.springframework.stereotype.Component;

@Component


public class EmployeeMapper {


       // ==========================
        public Employee toEntity(EmployeeRequestDto dto) {

            if (dto == null) return null;

            return Employee.builder()
                    .firstName(dto.getFirstName())
                    .lastName(dto.getLastName())
                    .email(dto.getEmail())
                    .department(dto.getDepartment())
                    .salary(dto.getSalary())
                    .dateOfJoining(dto.getDateOfJoining())
                    .active(dto.getActive() != null ? dto.getActive() : true)
                    .build();
        }

        // ==========================
        // ENTITY → RESPONSE DTO
        // ==========================
        public EmployeeResponseDto toDto(Employee emp) {

            if (emp == null) return null;

            return EmployeeResponseDto.builder()
                    .id(emp.getId())
                    .fullName(emp.getFirstName() + " " + emp.getLastName())
                    .email(emp.getEmail())
                    .department(emp.getDepartment())
                    .salary(emp.getSalary())
                    .dateOfJoining(emp.getDateOfJoining())
                    .active(emp.getActive())
                    .build();
        }

}
