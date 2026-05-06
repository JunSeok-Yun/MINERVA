package com.dumva.identityadmin.core.auth.application;

import com.dumva.identityadmin.core.auth.application.command.CandidateBatchRegisterCommand;
import com.dumva.identityadmin.core.auth.application.command.CandidateRegisterCommand;
import com.dumva.identityadmin.core.auth.application.dto.candidate.CandidateInfo;
import com.dumva.identityadmin.core.auth.application.dto.candidate.FailedCandidateInfo;
import com.dumva.identityadmin.core.auth.application.dto.candidate.ValidationResult;
import com.dumva.identityadmin.core.auth.application.result.CandidateBatchRegisterResult;
import com.dumva.identityadmin.core.user.application.UserService;
import com.dumva.identityadmin.global.exception.UserServiceErrorCode;
import com.dumva.identityadmin.global.utils.PasswordGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthBatchService {
    private final PasswordGenerator passwordGenerator;
    private final UserService userService;

    public CandidateBatchRegisterResult signupCandidatesInBulk(CandidateBatchRegisterCommand command){
        ValidationResult validation = validateCandidates(command);

        int successCount = userService.saveCandidateUsers(validation.validCandidates());

        return new CandidateBatchRegisterResult(
                successCount,
                validation.failures().size(),
                validation.failures()
        );
    }

    private ValidationResult validateCandidates(CandidateBatchRegisterCommand command) {
        List<FailedCandidateInfo> failures = new ArrayList<>();
        List<CandidateRegisterCommand> validCandidates = new ArrayList<>();

        for(int i = 0; i < command.candidates().size(); i++){
            CandidateInfo info = command.candidates().get(i);

            if(userService.existsCandidateByEmailExamId(info.email(), command.examId())){
                failures.add(
                        new FailedCandidateInfo(
                                i+1,
                                info.email(),
                                UserServiceErrorCode.CANDIDATE_ALREADY_EXISTS.getMessage()
                        )
                );
            }else{
                validCandidates.add(convertToRegisterCommand(command.examId(), info));
            }
        }

        return new ValidationResult(failures, validCandidates);
    }

    private String generateCandidateNo() {
        UUID uuid = UUID.randomUUID();

        BigInteger number = new BigInteger(uuid.toString().replace("-", ""), 16);
        String numeric = number.toString(); // 순수 숫자 문자열

        return numeric.substring(numeric.length() - 12);
    }

    private CandidateRegisterCommand convertToRegisterCommand(Long examId, CandidateInfo info) {
        String candidateNo = generateCandidateNo();
        String rawPassword = passwordGenerator.generate();

        return new CandidateRegisterCommand(
                examId,
                info.email(),
                info.name(),
                candidateNo,
                rawPassword
        );
    }
}
