package com.dumva.examsubeval.domain.repository;

import com.dumva.examsubeval.domain.entity.mongo.ExamSnapshot;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ExamSnapshotRepository extends MongoRepository<ExamSnapshot, String> {

    List<ExamSnapshot> findByExamId(Long examId);

    List<ExamSnapshot> findByExamIdOrderByProblemIdAsc(Long examId);

    boolean existsByExamId(Long examId);
}
