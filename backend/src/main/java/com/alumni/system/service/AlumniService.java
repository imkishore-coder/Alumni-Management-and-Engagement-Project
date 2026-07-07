package com.alumni.system.service;

import com.alumni.system.dto.request.AdminCreateAlumniRequest;
import com.alumni.system.dto.request.AlumniUpdateRequest;
import com.alumni.system.dto.response.AlumniResponse;
import com.alumni.system.dto.response.PagedResponse;
import org.springframework.web.multipart.MultipartFile;

public interface AlumniService {

    AlumniResponse createAlumni(AdminCreateAlumniRequest request);

    AlumniResponse getAlumniById(Long alumniId);

    AlumniResponse getAlumniByUserId(Long userId);

    PagedResponse<AlumniResponse> searchAlumni(String keyword, String department, Integer graduationYear, int page, int size);

    PagedResponse<AlumniResponse> getMentors(int page, int size);

    AlumniResponse updateAlumni(Long alumniId, AlumniUpdateRequest request);

    void deleteAlumni(Long alumniId);

    AlumniResponse uploadProfilePicture(Long alumniId, MultipartFile file);

    AlumniResponse verifyAlumni(Long alumniId);
}
