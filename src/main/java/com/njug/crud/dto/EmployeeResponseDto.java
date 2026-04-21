package com.njug.crud.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponseDto {
        private Long id;
        private String fullName; // 👉 combined first + last name
        private String email;
        private String department;
        private BigDecimal salary;
        private LocalDate dateOfJoining;
        private Boolean active;
}
