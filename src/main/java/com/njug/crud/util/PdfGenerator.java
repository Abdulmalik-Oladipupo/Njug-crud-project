package com.njug.crud.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.njug.crud.model.Employee;


import java.io.ByteArrayOutputStream;
import java.util.List;


public class PdfGenerator {

    public static byte[] generateEmployeePdf(List<Employee> employees) {

        try {
            Document document = new Document();
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            PdfWriter.getInstance(document, out);
            document.open();

            // ==========================
            // TITLE
            // ==========================
            Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph title = new Paragraph("Employee Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" ")); // spacing

            // ==========================
            // TABLE
            // ==========================
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            // Headers
            table.addCell("ID");
            table.addCell("Name");
            table.addCell("Email");
            table.addCell("Department");
            table.addCell("Salary");

            // Data
            for (Employee emp : employees) {
                table.addCell(String.valueOf(emp.getId()));
                table.addCell(emp.getFirstName() + " " + emp.getLastName());
                table.addCell(emp.getEmail());
                table.addCell(emp.getDepartment());
                table.addCell(emp.getSalary().toString());
            }

            document.add(table);
            document.close();

            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF");
        }
    }
}
