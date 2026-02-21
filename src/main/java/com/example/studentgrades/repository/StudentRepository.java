package com.example.studentgrades.repository;

import com.example.studentgrades.entity.Student;
import com.example.studentgrades.entity.Gender;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    long countByGender(Gender gender);
}

