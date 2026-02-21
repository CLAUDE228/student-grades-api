package com.example.studentgrades.controller;

import com.example.studentgrades.dto.request.PaymentRateRequest;
import com.example.studentgrades.dto.request.StudentRequest;
import com.example.studentgrades.dto.response.GradeResponse;
import com.example.studentgrades.dto.response.StudentAverageResponse;
import com.example.studentgrades.dto.response.StudentRankingResponse;
import com.example.studentgrades.dto.response.StudentResponse;
import com.example.studentgrades.service.GradeService;
import com.example.studentgrades.service.StudentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final GradeService gradeService;

    public StudentController(StudentService studentService, GradeService gradeService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @GetMapping
    public Page<StudentResponse> getAll(Pageable pageable) {
        return studentService.getAll(pageable);
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @PatchMapping("/{id}/payment")
    public StudentResponse updatePayment(@PathVariable Long id, @Valid @RequestBody PaymentRateRequest request) {
        return studentService.updatePaymentRate(id, request.getPaymentRate());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }

    @GetMapping("/{id}/average")
    public StudentAverageResponse getAverage(@PathVariable Long id, @RequestParam(required = false) String semester) {
        return studentService.getAverage(id, semester);
    }

    @GetMapping("/{id}/grades")
    public Page<GradeResponse> getGrades(@PathVariable Long id,
                                         @RequestParam(required = false) String semester,
                                         Pageable pageable) {
        return gradeService.getByStudent(id, semester, pageable);
    }

    @GetMapping("/rankings")
    public List<StudentRankingResponse> getRankings(@RequestParam(required = false) String semester) {
        return studentService.getRankings(semester);
    }

    @GetMapping("/top10")
    public List<StudentRankingResponse> getTop10(@RequestParam(required = false) String semester) {
        return studentService.getTop10(semester);
    }
}

