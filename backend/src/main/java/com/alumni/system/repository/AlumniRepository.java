package com.alumni.system.repository;

import com.alumni.system.entity.Alumni;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AlumniRepository extends JpaRepository<Alumni, Long> {

    Optional<Alumni> findByUser_UserId(Long userId);

    @Query("SELECT a FROM Alumni a WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(a.user.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(a.user.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(a.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(a.currentCompany) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:department IS NULL OR :department = '' OR a.department = :department) " +
           "AND (:graduationYear IS NULL OR a.graduationYear = :graduationYear)")
    Page<Alumni> searchAlumni(
            @Param("keyword") String keyword,
            @Param("department") String department,
            @Param("graduationYear") java.time.Year graduationYear,
            Pageable pageable);

    @Query("SELECT a FROM Alumni a WHERE a.isMentor = true")
    Page<Alumni> findAllMentors(Pageable pageable);
    @Query("SELECT a.department AS department, COUNT(a) AS cnt FROM Alumni a GROUP BY a.department")
    java.util.List<Object[]> countGroupedByDepartment();
}

