package com.example.studentgrades.service;

import com.example.studentgrades.dto.response.CourseStatsResponse;
import com.example.studentgrades.dto.response.StudentRankingResponse;
import com.example.studentgrades.entity.Student;
import com.example.studentgrades.repository.EnrollmentRepository;
import com.example.studentgrades.repository.StudentRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.FontUnderline;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class ExportService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final StudentService studentService;

    public ExportService(StudentRepository studentRepository,
                         EnrollmentRepository enrollmentRepository,
                         CourseService courseService,
                         StudentService studentService) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseService = courseService;
        this.studentService = studentService;
    }

    public byte[] exportStudentsXlsx() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Students");
            CellStyle headerStyle = createHeaderStyle(workbook);
            Row header = sheet.createRow(0);
            createHeaderCell(header, 0, "ID", headerStyle);
            createHeaderCell(header, 1, "First Name", headerStyle);
            createHeaderCell(header, 2, "Last Name", headerStyle);
            createHeaderCell(header, 3, "Email", headerStyle);
            createHeaderCell(header, 4, "Gender", headerStyle);
            createHeaderCell(header, 5, "Nationality", headerStyle);

            List<Student> students = studentRepository.findAll();
            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(s.getId());
                row.createCell(1).setCellValue(s.getFirstName());
                row.createCell(2).setCellValue(s.getLastName());
                row.createCell(3).setCellValue(s.getEmail());
                row.createCell(4).setCellValue(s.getGender().name());
                row.createCell(5).setCellValue(s.getNationality());
            }

            autosize(sheet, 6);
            return writeWorkbook(workbook);
        }
    }

    public byte[] exportCoursesStudentsXlsx() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Courses_Students");
            CellStyle headerStyle = createHeaderStyle(workbook);
            Row header = sheet.createRow(0);
            createHeaderCell(header, 0, "Course", headerStyle);
            createHeaderCell(header, 1, "Student", headerStyle);
            createHeaderCell(header, 2, "Course Grade", headerStyle);
            createHeaderCell(header, 3, "Overall Average", headerStyle);

            String semester = com.example.studentgrades.util.SemesterUtil.normalize(null);
            List<CourseStatsResponse> stats = courseService.getAllCourseStats(semester);
            int rowIndex = 1;
            for (CourseStatsResponse course : stats) {
                for (var student : course.getStudents()) {
                    Row row = sheet.createRow(rowIndex++);
                    row.createCell(0).setCellValue(course.getCourseCode());
                    row.createCell(1).setCellValue(student.getFirstName() + " " + student.getLastName());
                    row.createCell(2).setCellValue(student.getCourseAverage());
                    row.createCell(3).setCellValue(student.getOverallAverage());
                }
            }

            autosize(sheet, 4);
            return writeWorkbook(workbook);
        }
    }

    public byte[] exportEnrollmentsXlsx() throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Enrollments");
            CellStyle headerStyle = createHeaderStyle(workbook);
            Row header = sheet.createRow(0);
            createHeaderCell(header, 0, "ID", headerStyle);
            createHeaderCell(header, 1, "Student", headerStyle);
            createHeaderCell(header, 2, "Course", headerStyle);
            createHeaderCell(header, 3, "Date", headerStyle);

            String semester = com.example.studentgrades.util.SemesterUtil.normalize(null);
            var enrollments = enrollmentRepository.findBySemester(semester);
            for (int i = 0; i < enrollments.size(); i++) {
                var e = enrollments.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(e.getId());
                row.createCell(1).setCellValue(e.getStudent().getFirstName() + " " + e.getStudent().getLastName());
                row.createCell(2).setCellValue(e.getCourse().getCode());
                row.createCell(3).setCellValue(e.getEnrolledAt().toString());
            }

            autosize(sheet, 4);
            return writeWorkbook(workbook);
        }
    }

    public byte[] exportAllZip() throws IOException, DocumentException {
        byte[] students = exportStudentsXlsx();
        byte[] coursesStudents = exportCoursesStudentsXlsx();
        byte[] enrollments = exportEnrollmentsXlsx();
        byte[] sampleBulletin = exportStudentBulletinPdf(getFirstStudentId());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            addZipEntry(zip, "students.xlsx", students);
            addZipEntry(zip, "courses_students.xlsx", coursesStudents);
            addZipEntry(zip, "enrollments.xlsx", enrollments);
            addZipEntry(zip, "bulletin_sample.pdf", sampleBulletin);
        }
        return out.toByteArray();
    }

    public byte[] exportStudentBulletinPdf(Long studentId) throws DocumentException {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        String semester = com.example.studentgrades.util.SemesterUtil.normalize(null);
        var enrollments = enrollmentRepository.findByStudentIdAndSemester(studentId, semester);
        var grades = courseService.getAllCourseStats(semester)
                .stream()
                .flatMap(course -> course.getStudents().stream()
                        .filter(s -> s.getStudentId().equals(studentId))
                        .map(s -> Map.entry(course.getCourseCode(), s)))
                .collect(Collectors.toMap(
                        (java.util.Map.Entry<String, com.example.studentgrades.dto.response.CourseStudentStatsResponse> entry) -> entry.getKey(),
                        (java.util.Map.Entry<String, com.example.studentgrades.dto.response.CourseStudentStatsResponse> entry) -> entry.getValue(),
                        (a, b) -> a
                ));

        List<StudentRankingResponse> ranking = studentService.getRankings(semester);
        StudentRankingResponse rank = ranking.stream()
                .filter(r -> r.getStudentId().equals(studentId))
                .findFirst()
                .orElse(new StudentRankingResponse(studentId, student.getFirstName(), student.getLastName(), 0.0, 0));

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font subtitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

        Paragraph title = new Paragraph("Bulletin de notes", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(new Paragraph(" "));

        document.add(new Paragraph(student.getFirstName() + " " + student.getLastName(), subtitleFont));
        document.add(new Paragraph("Email: " + student.getEmail(), normalFont));
        document.add(new Paragraph("Nationalite: " + student.getNationality(), normalFont));
        document.add(new Paragraph("Moyenne globale: " + String.format("%.2f", rank.getAverage()), normalFont));
        document.add(new Paragraph("Rang: " + rank.getRank(), normalFont));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(3);
        table.setWidthPercentage(100);
        table.setSpacingBefore(6);
        addHeaderCell(table, "Cours");
        addHeaderCell(table, "Notes");
        addHeaderCell(table, "Moyenne cours");

        for (var enrollment : enrollments) {
            var courseStats = grades.get(enrollment.getCourse().getCode());
            if (courseStats == null) {
                table.addCell(createBodyCell(enrollment.getCourse().getCode()));
                table.addCell(createBodyCell("--"));
                table.addCell(createBodyCell("0.00"));
                continue;
            }
            String notes = courseStats.getGrades().stream()
                    .map(g -> String.valueOf(g.getValue()))
                    .collect(Collectors.joining(", "));
            table.addCell(createBodyCell(enrollment.getCourse().getCode()));
            table.addCell(createBodyCell(notes.isEmpty() ? "--" : notes));
            table.addCell(createBodyCell(String.format("%.2f", courseStats.getCourseAverage())));
        }
        document.add(table);
        document.close();
        return out.toByteArray();
    }

    private byte[] writeWorkbook(XSSFWorkbook workbook) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        return out.toByteArray();
    }

    private CellStyle createHeaderStyle(XSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.LIGHT_CORNFLOWER_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setUnderline(FontUnderline.SINGLE.getByteValue());
        style.setFont(font);
        return style;
    }

    private void createHeaderCell(Row row, int col, String value, CellStyle style) {
        var cell = row.createCell(col);
        cell.setCellValue(value);
        cell.setCellStyle(style);
    }

    private void autosize(Sheet sheet, int columns) {
        for (int i = 0; i < columns; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setBackgroundColor(new java.awt.Color(240, 228, 210));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setBorder(Rectangle.BOX);
        table.addCell(cell);
    }

    private PdfPCell createBodyCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setBorder(Rectangle.BOX);
        return cell;
    }

    private void addZipEntry(ZipOutputStream zip, String name, byte[] data) throws IOException {
        ZipEntry entry = new ZipEntry(name);
        zip.putNextEntry(entry);
        zip.write(data);
        zip.closeEntry();
    }

    private Long getFirstStudentId() {
        return studentRepository.findAll().stream()
                .findFirst()
                .map(Student::getId)
                .orElse(1L);
    }
}
