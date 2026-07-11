package com.sms.studentmanagementsystem.controller;

import com.sms.studentmanagementsystem.service.FileStorageService;
import com.sms.studentmanagementsystem.dto.StudentRequest;
import com.sms.studentmanagementsystem.dto.StudentResponse;
import com.sms.studentmanagementsystem.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin/students")
public class AdminController {

    private final StudentService studentService;
    private final FileStorageService fileStorageService;

    public AdminController(StudentService studentService, FileStorageService fileStorageService) {
        this.studentService = studentService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public List<StudentResponse> getAll() {
        return studentService.getAll();
    }

    @GetMapping("/{id}")
    public StudentResponse getById(@PathVariable Long id) {
        return studentService.getById(id);
    }

    @GetMapping("/search")
    public List<StudentResponse> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String rollNumber,
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Integer semester) {
        return studentService.search(name, rollNumber, branch, semester);
    }

    @PostMapping
    public StudentResponse addStudent(@Valid @RequestBody StudentRequest request) {
        return studentService.addStudent(request);
    }

    @PutMapping("/{id}")
    public StudentResponse updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return studentService.updateStudent(id, request);
    }

    @DeleteMapping("/{id}")
    public void deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
    }

    @PostMapping("/upload-photo")
    public java.util.Map<String, String> uploadPhoto(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        String url = fileStorageService.uploadFile(file);
        return java.util.Map.of("url", url);
    }
}