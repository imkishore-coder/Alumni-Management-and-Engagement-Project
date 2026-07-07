package com.alumni.system.repository;

import com.alumni.system.entity.Mentorship;
import com.alumni.system.enums.MentorshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MentorshipRepository extends JpaRepository<Mentorship, Long> {

    boolean existsByMentor_UserIdAndStudent_UserIdAndTopic(Long mentorUserId, Long studentUserId, String topic);

    Optional<Mentorship> findByMentorshipIdAndMentor_UserId(Long mentorshipId, Long mentorUserId);

    Optional<Mentorship> findByMentorshipIdAndStudent_UserId(Long mentorshipId, Long studentUserId);

    Page<Mentorship> findByMentor_UserId(Long mentorUserId, Pageable pageable);

    Page<Mentorship> findByStudent_UserId(Long studentUserId, Pageable pageable);

    Page<Mentorship> findByMentor_UserIdAndStatus(Long mentorUserId, MentorshipStatus status, Pageable pageable);
}
