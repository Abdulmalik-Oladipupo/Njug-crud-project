package com.njug.crud.util;

import com.njug.crud.exception.ExcelProcessingException;
import com.njug.crud.model.Employee;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class ExcelHelper {
    // ==========================
    // VALIDATE FILE TYPE
    // ==========================
    public static boolean isExcelFile(String fileName) {
        return fileName.endsWith(".xlsx");
    }

    // ==========================
    // CONVERT EXCEL → EMPLOYEES
    // ==========================
    public static  List<Employee> excelToEmployees(InputStream is) {

        try (Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            List<Employee> employees = new ArrayList<>();

            int rowNumber = 0;

            while (rows.hasNext()) {

                Row currentRow = rows.next();

                // skip header
                if (rowNumber == 0) {
                    rowNumber++;
                    continue;
                }

                Employee emp = new Employee();

                emp.setFirstName(getCellValue(currentRow.getCell(0)));
                emp.setLastName(getCellValue(currentRow.getCell(1)));
                emp.setEmail(getCellValue(currentRow.getCell(2)));
                emp.setDepartment(getCellValue(currentRow.getCell(3)));
                emp.setSalary(new BigDecimal(getCellValue(currentRow.getCell(4))));
                emp.setDateOfJoining(LocalDate.parse(getCellValue(currentRow.getCell(5))));
                emp.setActive(true);

                employees.add(emp);
            }

            return employees;

        } catch (Exception e) {
            throw new ExcelProcessingException("Error processing Excel file");
        }
    }

    // ==========================
    // SAFE CELL READING
    // ==========================
    private static String getCellValue(Cell cell) {

        if (cell == null) return "";

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> "";
        };
    }
    public static byte[] generateExcel(List<Employee> employees) {

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Employees");

            // Header
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("First Name");
            header.createCell(1).setCellValue("Last Name");
            header.createCell(2).setCellValue("Email");
            header.createCell(3).setCellValue("Department");
            header.createCell(4).setCellValue("Salary");
            header.createCell(5).setCellValue("Date Of Joining");

            // Data
            int rowNum = 1;
            for (Employee emp : employees) {
                Row row = sheet.createRow(rowNum++);

                row.createCell(0).setCellValue(emp.getFirstName());
                row.createCell(1).setCellValue(emp.getLastName());
                row.createCell(2).setCellValue(emp.getEmail());
                row.createCell(3).setCellValue(emp.getDepartment());
                row.createCell(4).setCellValue(emp.getSalary().doubleValue());
                row.createCell(5).setCellValue(emp.getDateOfJoining().toString());
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating Excel file");
        }
    }
}

