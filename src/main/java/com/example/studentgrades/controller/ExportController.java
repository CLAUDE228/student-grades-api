package com.example.studentgrades.controller;

import com.example.studentgrades.service.ExportService;
import com.lowagie.text.DocumentException;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exports")
public class ExportController {

    private final ExportService exportService;

    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }

    @GetMapping("/students.xlsx")
    public ResponseEntity<byte[]> exportStudents() throws IOException {
        byte[] data = exportService.exportStudentsXlsx();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=students.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/courses-students.xlsx")
    public ResponseEntity<byte[]> exportCoursesStudents() throws IOException {
        byte[] data = exportService.exportCoursesStudentsXlsx();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=courses_students.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/enrollments.xlsx")
    public ResponseEntity<byte[]> exportEnrollments() throws IOException {
        byte[] data = exportService.exportEnrollmentsXlsx();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=enrollments.xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

    @GetMapping("/bulletin/{studentId}.pdf")
    public ResponseEntity<byte[]> exportBulletin(@PathVariable Long studentId) throws DocumentException {
        byte[] data = exportService.exportStudentBulletinPdf(studentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=bulletin_" + studentId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }

    @GetMapping("/all.zip")
    public ResponseEntity<byte[]> exportAll() throws IOException, DocumentException {
        byte[] data = exportService.exportAllZip();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=exports.zip")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }
}
