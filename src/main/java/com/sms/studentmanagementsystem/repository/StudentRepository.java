package com.sms.studentmanagementsystem.repository;

import com.sms.studentmanagementsystem.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUserId(Long userId);

    Optional<Student> findByRollNumber(String rollNumber);

    boolean existsByRollNumber(String rollNumber);

    boolean existsByEmail(String email);

    @Query("SELECT s FROM Student s WHERE " +
           "(:name IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:rollNumber IS NULL OR LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :rollNumber, '%'))) AND " +
           "(:branch IS NULL OR s.branch = :branch) AND " +
           "(:semester IS NULL OR s.semester = :semester)")
    List<Student> searchAndFilter(
            @Param("name") String name,
            @Param("rollNumber") String rollNumber,
            @Param("branch") String branch,
            @Param("semester") Integer semester
    );
}