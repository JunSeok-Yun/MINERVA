package com.dumva.examsubeval.domain.repository;

import com.dumva.examsubeval.domain.entity.mongo.CandidateSubmissionData;
import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface CandidateSubmissionDataRepository extends MongoRepository<CandidateSubmissionData, String> {

    Optional<CandidateSubmissionData> findFirstByExamIdAndCandidateIdAndProblemIdOrderBySubmissionNumberDesc(
            Long examId,
            Long candidateId,
            Long problemId
    );

    List<CandidateSubmissionData> findAllByExamId(Long examId);

    /**
     * 시험별로 각 응시자의 각 문제에 대한 최종 제출물 조회
     */
    @Aggregation(pipeline = {
            "{ $match: { examId: ?0 } }",
            "{ $sort: { submissionNumber: -1 } }",
            "{ $group: { _id: { candidateId: '$candidateId', problemId: '$problemId' }, latestSubmission: { $first: '$$ROOT' } } }",
            "{ $replaceRoot: { newRoot: '$latestSubmission' } }"
    })
    List<CandidateSubmissionData> findLatestSubmissionsByExamId(Long examId);

    /**
     * 각 사용자별로 특정 시험에서 특정 문제에 대한 모든 제출물 조회
     */
    List<CandidateSubmissionData> findAllByExamIdAndCandidateIdAndProblemId(Long examId, Long candidateId, Long problemId);
}
