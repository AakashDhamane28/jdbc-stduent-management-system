package com.sms.repository;

import com.sms.model.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarkRepository extends JpaRepository<Mark, Long> {

    List<Mark> findByStudentId(Long studentId);

    List<Mark> findByStudentIdAndExamType(Long studentId, String examType);

    Optional<Mark> findByStudentIdAndSubjectIdAndExamType(
            Long studentId, Long subjectId, String examType);

    @Query("SELECT AVG(m.marksObtained) FROM Mark m WHERE m.subject.id = :subjectId AND m.examType = :examType")
    Double findAverageMarksBySubjectAndExam(@Param("subjectId") Long subjectId,
                                            @Param("examType") String examType);

    @Query("SELECT m FROM Mark m WHERE m.student.className = :className AND m.examType = :examType")
    List<Mark> findByClassNameAndExamType(@Param("className") String className,
                                          @Param("examType") String examType);

    @Query("SELECT m.student.id, AVG(m.marksObtained * 100.0 / m.maxMarks) as avg " +
           "FROM Mark m WHERE m.examType = :examType " +
           "GROUP BY m.student.id ORDER BY avg DESC")
    List<Object[]> findStudentRankingData(@Param("examType") String examType);

    void deleteByStudentId(Long studentId);
}