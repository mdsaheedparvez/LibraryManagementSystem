package com.library.management.service;

import com.library.management.entity.BookIssue;
import com.library.management.entity.Fine;
import com.library.management.repository.BookIssueRepository;
import com.library.management.repository.FineRepository;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportService {

    private final BookIssueRepository bookIssueRepository;
    private final FineRepository fineRepository;

    public ReportService(BookIssueRepository bookIssueRepository, FineRepository fineRepository) {
        this.bookIssueRepository = bookIssueRepository;
        this.fineRepository = fineRepository;
    }

    // Reports data methods
    public List<BookIssue> getIssuedBooksReport(LocalDateTime startDate, LocalDateTime endDate) {
        return bookIssueRepository.findAll().stream()
                .filter(bi -> !bi.getIssueDate().isBefore(startDate) && !bi.getIssueDate().isAfter(endDate))
                .toList();
    }

    public List<BookIssue> getReturnedBooksReport(LocalDateTime startDate, LocalDateTime endDate) {
        return bookIssueRepository.findAll().stream()
                .filter(bi -> bi.getReturnDate() != null
                        && !bi.getReturnDate().isBefore(startDate)
                        && !bi.getReturnDate().isAfter(endDate))
                .toList();
    }

    public List<BookIssue> getOverdueBooksReport() {
        return bookIssueRepository.findOverdueIssues(BookIssue.IssueStatus.ISSUED, LocalDateTime.now());
    }

    public List<Fine> getFineReport(LocalDateTime startDate, LocalDateTime endDate) {
        return fineRepository.findAll().stream()
                .filter(f -> !f.getFineDate().isBefore(startDate) && !f.getFineDate().isAfter(endDate))
                .toList();
    }

    // Excel Export
    public byte[] exportToExcel(String reportType, LocalDateTime startDate, LocalDateTime endDate) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(reportType);

            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            // Create header row
            Row headerRow = sheet.createRow(0);
            String[] headers = getHeaders(reportType);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                sheet.autoSizeColumn(i);
            }

            // Fill data based on report type
            switch (reportType) {
                case "ISSUED_BOOKS":
                    fillIssuedBooksData(sheet, startDate, endDate);
                    break;
                case "RETURNED_BOOKS":
                    fillReturnedBooksData(sheet, startDate, endDate);
                    break;
                case "OVERDUE_BOOKS":
                    fillOverdueBooksData(sheet);
                    break;
                case "FINE_REPORT":
                    fillFineData(sheet, startDate, endDate);
                    break;
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Excel report", e);
        }
    }

    private String[] getHeaders(String reportType) {
        return switch (reportType) {
            case "ISSUED_BOOKS" -> new String[]{"Issue ID", "Book Title", "ISBN", "Student", "Issued By", "Issue Date", "Due Date", "Status"};
            case "RETURNED_BOOKS" -> new String[]{"Issue ID", "Book Title", "ISBN", "Student", "Issue Date", "Return Date", "Fine Amount"};
            case "OVERDUE_BOOKS" -> new String[]{"Issue ID", "Book Title", "ISBN", "Student", "Issue Date", "Due Date", "Days Overdue"};
            case "FINE_REPORT" -> new String[]{"Fine ID", "Student", "Book Title", "Amount", "Days Overdue", "Fine Date", "Status"};
            default -> new String[]{};
        };
    }

    private void fillIssuedBooksData(Sheet sheet, LocalDateTime startDate, LocalDateTime endDate) {
        List<BookIssue> issues = getIssuedBooksReport(startDate, endDate);
        int rowNum = 1;
        for (BookIssue bi : issues) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(bi.getId());
            row.createCell(1).setCellValue(bi.getBook().getTitle());
            row.createCell(2).setCellValue(bi.getBook().getIsbn());
            row.createCell(3).setCellValue(bi.getStudent().getFullName());
            row.createCell(4).setCellValue(bi.getIssuedBy().getFullName());
            row.createCell(5).setCellValue(bi.getIssueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            row.createCell(6).setCellValue(bi.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            row.createCell(7).setCellValue(bi.getStatus().name());
        }
    }

    private void fillReturnedBooksData(Sheet sheet, LocalDateTime startDate, LocalDateTime endDate) {
        List<BookIssue> issues = getReturnedBooksReport(startDate, endDate);
        int rowNum = 1;
        for (BookIssue bi : issues) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(bi.getId());
            row.createCell(1).setCellValue(bi.getBook().getTitle());
            row.createCell(2).setCellValue(bi.getBook().getIsbn());
            row.createCell(3).setCellValue(bi.getStudent().getFullName());
            row.createCell(4).setCellValue(bi.getIssueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            row.createCell(5).setCellValue(bi.getReturnDate() != null ?
                    bi.getReturnDate().format(DateTimeFormatter.ISO_LOCAL_DATE) : "N/A");
            row.createCell(6).setCellValue(bi.getFineAmount() != null ?
                    bi.getFineAmount().doubleValue() : 0);
        }
    }

    private void fillOverdueBooksData(Sheet sheet) {
        List<BookIssue> issues = getOverdueBooksReport();
        int rowNum = 1;
        for (BookIssue bi : issues) {
            Row row = sheet.createRow(rowNum++);
            java.time.temporal.ChronoUnit chrono = java.time.temporal.ChronoUnit.DAYS;
            long daysOverdue = chrono.between(bi.getDueDate(), LocalDateTime.now());

            row.createCell(0).setCellValue(bi.getId());
            row.createCell(1).setCellValue(bi.getBook().getTitle());
            row.createCell(2).setCellValue(bi.getBook().getIsbn());
            row.createCell(3).setCellValue(bi.getStudent().getFullName());
            row.createCell(4).setCellValue(bi.getIssueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            row.createCell(5).setCellValue(bi.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            row.createCell(6).setCellValue(daysOverdue);
        }
    }

    private void fillFineData(Sheet sheet, LocalDateTime startDate, LocalDateTime endDate) {
        List<Fine> fines = getFineReport(startDate, endDate);
        int rowNum = 1;
        for (Fine fine : fines) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(fine.getId());
            row.createCell(1).setCellValue(fine.getUser().getFullName());
            row.createCell(2).setCellValue(fine.getBookIssue().getBook().getTitle());
            row.createCell(3).setCellValue(fine.getAmount().doubleValue());
            row.createCell(4).setCellValue(fine.getDaysOverdue());
            row.createCell(5).setCellValue(fine.getFineDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            row.createCell(6).setCellValue(fine.getStatus().name());
        }
    }
}
