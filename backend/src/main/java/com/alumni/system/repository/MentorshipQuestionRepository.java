package com.alumni.system.repository;

import com.alumni.system.entity.MentorshipQuestion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorshipQuestionRepository extends JpaRepository<MentorshipQuestion, Long> {

    Page<MentorshipQuestion> findByMentorship_MentorshipId(Long mentorshipId, Pageable pageable);
}
