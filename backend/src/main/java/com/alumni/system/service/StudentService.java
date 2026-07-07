package com.alumni.system.service;

import com.alumni.system.dto.request.AdminCreateStudentRequest;
import com.alumni.system.dto.request.StudentUpdateRequest;
import com.alumni.system.dto.response.PagedResponse;
import com.alumni.system.dto.response.StudentResponse;
import org.springframework.web.multipart.MultipartFile;

public interface StudentService {

    StudentResponse createStudent(AdminCreateStudentRequest request);

    StudentResponse getStudentById(Long studentId);

    StudentResponse getStudentByUserId(Long userId);

    PagedResponse<StudentResponse> searchStudents(String keyword, String department, int page, int size);

    StudentResponse updateStudent(Long studentId, StudentUpdateRequest request);

    void deleteStudent(Long studentId);

    StudentResponse uploadProfilePicture(Long studentId, MultipartFile file);
}
