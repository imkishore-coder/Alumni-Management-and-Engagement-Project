package com.alumni.system.repository;

import com.alumni.system.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByUser_UserId(Long userId);

    boolean existsByRollNumber(String rollNumber);

    @Query("SELECT s FROM Student s WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           " LOWER(s.user.firstName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(s.user.lastName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(s.user.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           " LOWER(s.rollNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:department IS NULL OR :department = '' OR s.department = :department)")
    Page<Student> searchStudents(
            @Param("keyword") String keyword,
            @Param("department") String department,
            Pageable pageable);
    @Query("SELECT s.department AS department, COUNT(s) AS cnt FROM Student s GROUP BY s.department")
    java.util.List<Object[]> countGroupedByDepartment();
}

