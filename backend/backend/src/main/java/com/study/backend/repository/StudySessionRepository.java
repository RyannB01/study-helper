package com.study.backend.repository;

import com.study.backend.model.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {
    List<StudySession> findByDateOrderByTimeAsc(String date);
    List<StudySession> findBySyncedToCalendarFalse();
}
