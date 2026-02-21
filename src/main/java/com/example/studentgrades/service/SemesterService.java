package com.example.studentgrades.service;

import com.example.studentgrades.dto.request.SemesterRequest;
import com.example.studentgrades.dto.response.SemesterResponse;
import com.example.studentgrades.entity.Semester;
import com.example.studentgrades.exception.BusinessException;
import com.example.studentgrades.repository.SemesterRepository;
import com.example.studentgrades.util.SemesterUtil;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SemesterService {

    private final SemesterRepository semesterRepository;

    public SemesterService(SemesterRepository semesterRepository) {
        this.semesterRepository = semesterRepository;
    }

    public List<SemesterResponse> getAll() {
        return semesterRepository.findAll()
                .stream()
                .map(semester -> new SemesterResponse(semester.getCode()))
                .sorted(java.util.Comparator.comparing(SemesterResponse::getCode))
                .toList();
    }

    public SemesterResponse create(SemesterRequest request) {
        String code = SemesterUtil.normalize(request.getCode());
        if (semesterRepository.existsById(code)) {
            throw new BusinessException("Semester already exists: " + code);
        }
        Semester saved = semesterRepository.save(new Semester(code));
        return new SemesterResponse(saved.getCode());
    }
}
