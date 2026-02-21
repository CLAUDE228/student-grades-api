package com.example.studentgrades.controller;

import com.example.studentgrades.dto.request.GradeRequest;
import com.example.studentgrades.dto.response.GradeResponse;
import com.example.studentgrades.service.GradeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GradeResponse create(@Valid @RequestBody GradeRequest request) {
        return gradeService.create(request);
    }

    @GetMapping
    public org.springframework.data.domain.Page<GradeResponse> getAll(@RequestParam(required = false) String semester,
                                                                      org.springframework.data.domain.Pageable pageable) {
        return gradeService.getAll(semester, pageable);
    }

    @GetMapping("/student/{studentId}")
    public Page<GradeResponse> getByStudent(@PathVariable Long studentId,
                                            @RequestParam(required = false) String semester,
                                            Pageable pageable) {
        return gradeService.getByStudent(studentId, semester, pageable);
    }

    @PutMapping("/{id}")
    public GradeResponse update(@PathVariable Long id, @Valid @RequestBody GradeRequest request) {
        return gradeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        gradeService.delete(id);
    }
}

