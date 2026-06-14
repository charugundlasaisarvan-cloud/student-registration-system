package com.campusflow.registration.dto.step;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Step2Request {

    @NotBlank(message = "Course name is required")
    @Size(max = 120, message = "Course name cannot exceed 120 characters")
    private String courseName;

    @NotBlank(message = "Department name is required")
    @Size(max = 120, message = "Department name cannot exceed 120 characters")
    private String departmentName;

    @NotNull(message = "Semester is required")
    @Min(value = 1, message = "Semester must be at least 1")
    @Max(value = 12, message = "Semester cannot exceed 12")
    private Integer semester;

    @NotNull(message = "Enrollment year is required")
    @Min(value = 2020, message = "Enrollment year must be at least 2020")
    @Max(value = 2035, message = "Enrollment year cannot exceed 2035")
    private Integer enrollmentYear;

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public Integer getEnrollmentYear() {
        return enrollmentYear;
    }

    public void setEnrollmentYear(Integer enrollmentYear) {
        this.enrollmentYear = enrollmentYear;
    }
}
