package com.sms.studentmanagementsystem.service;

import com.sms.studentmanagementsystem.dto.StudentRequest;
import com.sms.studentmanagementsystem.dto.StudentResponse;
import com.sms.studentmanagementsystem.entity.Student;
import com.sms.studentmanagementsystem.entity.User;
import com.sms.studentmanagementsystem.repository.StudentRepository;
import com.sms.studentmanagementsystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private StudentResponse toResponse(Student s) {
        return new StudentResponse(
                s.getId(), s.getRollNumber(), s.getName(), s.getAge(), s.getPhoneNumber(),
                s.getEmail(), s.getSemester(), s.getBranch(), s.getBacklogs(),
                s.getAttendancePercentage(), s.getProfilePhotoUrl()
        );
    }

    public List<StudentResponse> getAll() {
        return studentRepository.findAll().stream().map(this::toResponse).toList();
    }

    public StudentResponse getById(Long id) {
        Student s = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        return toResponse(s);
    }

    public List<StudentResponse> search(String name, String rollNumber, String branch, Integer semester) {
        return studentRepository.searchAndFilter(name, rollNumber, branch, semester)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public StudentResponse addStudent(StudentRequest req) {
        if (userRepository.existsByUsername(req.getRollNumber())) {
            throw new IllegalArgumentException("A user with this roll number already exists");
        }
        if (studentRepository.existsByRollNumber(req.getRollNumber())) {
            throw new IllegalArgumentException("Roll number already exists");
        }
        if (studentRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (req.getPassword() == null || req.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password is required when adding a student");
        }

        User user = new User(req.getRollNumber(), passwordEncoder.encode(req.getPassword()), "STUDENT");
        user = userRepository.save(user);

        Student student = new Student();
        student.setRollNumber(req.getRollNumber());
        student.setName(req.getName());
        student.setAge(req.getAge());
        student.setPhoneNumber(req.getPhoneNumber());
        student.setEmail(req.getEmail());
        student.setSemester(req.getSemester());
        student.setBranch(req.getBranch());
        student.setBacklogs(req.getBacklogs());
        student.setAttendancePercentage(req.getAttendancePercentage());
        student.setProfilePhotoUrl(req.getProfilePhotoUrl());
        student.setUser(user);

        student = studentRepository.save(student);
        return toResponse(student);
    }

    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest req) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        student.setName(req.getName());
        student.setAge(req.getAge());
        student.setPhoneNumber(req.getPhoneNumber());
        student.setEmail(req.getEmail());
        student.setSemester(req.getSemester());
        student.setBranch(req.getBranch());
        student.setBacklogs(req.getBacklogs());
        student.setAttendancePercentage(req.getAttendancePercentage());
        student.setProfilePhotoUrl(req.getProfilePhotoUrl());
        // roll number intentionally not editable (it's the login username)

        student = studentRepository.save(student);
        return toResponse(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));
        Long userId = student.getUser().getId();
        studentRepository.delete(student);
        userRepository.deleteById(userId); // deletes their login too
    }

    public StudentResponse getMyDetails(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Student details not found"));
        return toResponse(student);
    }
}