package com.sms.studentmanagementsystem.dto;

public class StudentResponse {

    private Long id;
    private String rollNumber;
    private String name;
    private Integer age;
    private String phoneNumber;
    private String email;
    private Integer semester;
    private String branch;
    private Integer backlogs;
    private Double attendancePercentage;
    private String profilePhotoUrl;

    public StudentResponse(Long id, String rollNumber, String name, Integer age, String phoneNumber,
                            String email, Integer semester, String branch, Integer backlogs,
                            Double attendancePercentage, String profilePhotoUrl) {
        this.id = id;
        this.rollNumber = rollNumber;
        this.name = name;
        this.age = age;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.semester = semester;
        this.branch = branch;
        this.backlogs = backlogs;
        this.attendancePercentage = attendancePercentage;
        this.profilePhotoUrl = profilePhotoUrl;
    }

    public Long getId() {
        return id;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getName() {
        return name;
    }

    public Integer getAge() {
        return age;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public Integer getSemester() {
        return semester;
    }

    public String getBranch() {
        return branch;
    }

    public Integer getBacklogs() {
        return backlogs;
    }

    public Double getAttendancePercentage() {
        return attendancePercentage;
    }

    public String getProfilePhotoUrl() {
        return profilePhotoUrl;
    }
}