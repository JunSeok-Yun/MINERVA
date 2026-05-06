package com.dumva.submissionevaluation.domain.repository.mongo;

import com.dumva.submissionevaluation.domain.entity.mongo.SubmissionData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubmissionDataRepository extends MongoRepository<SubmissionData, String> {
    SubmissionData getSubmissionDataById(String id);
}
