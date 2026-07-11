package com.sms.studentmanagementsystem.controller;

import com.sms.studentmanagementsystem.dto.StudentResponse;
import com.sms.studentmanagementsystem.service.StudentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/me")
    public StudentResponse getMyDetails(Authentication authentication) {
        return studentService.getMyDetails(authentication.getName());
    }
}