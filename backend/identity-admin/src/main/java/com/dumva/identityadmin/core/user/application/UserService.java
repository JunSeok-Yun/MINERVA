package com.dumva.identityadmin.core.user.application;

import com.dumva.common.exception.DumvaException;
import com.dumva.identityadmin.core.auth.application.command.CandidateLoginCommand;
import com.dumva.identityadmin.core.auth.application.command.CandidateRegisterCommand;
import com.dumva.identityadmin.core.auth.application.command.CompanyLoginCommand;
import com.dumva.identityadmin.core.auth.application.command.CompanySignupCommand;
import com.dumva.identityadmin.core.user.application.result.ExamCandidateListResult;
import com.dumva.identityadmin.core.user.domain.dto.CandidateUserDto;
import com.dumva.identityadmin.core.user.domain.dto.CompanyUserDto;
import com.dumva.identityadmin.core.user.domain.entity.Users;
import com.dumva.identityadmin.core.user.domain.repository.UserRepository;
import com.dumva.identityadmin.core.user.domain.dto.UserDto;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static com.dumva.identityadmin.global.exception.UserServiceErrorCode.*;
import static com.dumva.identityadmin.global.exception.UserServiceErrorCode.LOGIN_FAILED;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<UserDto> getUser(String email) {
        return userRepository.findUserDtoByEmail(email);
    }

    public CompanyUserDto getCompanyUser(CompanyLoginCommand command){
        CompanyUserDto user = userRepository.findCompanyUserDtoByEmail(command.email())
                .orElseThrow(() -> new DumvaException(LOGIN_FAILED));

        if (!passwordEncoder.matches(command.password(), user.password())) {
            throw new DumvaException(LOGIN_FAILED);
        }

        return user;
    }

    public CandidateUserDto getCandidateUser(CandidateLoginCommand command){
        CandidateUserDto user = userRepository.findCandidateUserDtoByCandidateNo(command.candidateNo())
                .orElseThrow(() -> new DumvaException(LOGIN_FAILED));

        if (!passwordEncoder.matches(command.password(), user.password())) {
            throw new DumvaException(LOGIN_FAILED);
        }

        return user;
    }

    public ExamCandidateListResult getCandidatesByExamId(Long examId) {
        return ExamCandidateListResult.from(userRepository.findExamCandidates(examId));
    }

    public void saveUser(Users user) {
        userRepository.save(user);
    }

    @Transactional
    public void saveCompanyUser(CompanySignupCommand command){
        String encodedPw = passwordEncoder.encode(command.password());

        Users user = Users.createCompanyOf(
                command.email(),
                encodedPw,
                command.businessNumber(),
                command.companyName()
        );

        try{
            userRepository.save(user);
        }catch (DataIntegrityViolationException e){
            throw new DumvaException(PROFILE_ALREADY_EXISTS);
        } catch (Exception e){
            throw new DumvaException(COMPANY_SIGNUP_FAILED);
        }
    }

    @Transactional
    public int saveCandidateUsers(List<CandidateRegisterCommand> commands) {

        List<Users> users = commands.stream()
                .map(cmd -> Users.createCandidateOf(
                        cmd.email(),
                        cmd.name(),
                        cmd.candidateNo(),
                        cmd.examId()
                ))
                .toList();

        List<Users> savedUsers = userRepository.saveAll(users);

        return savedUsers.size();
    }

    public boolean existsCandidateByEmailExamId(String email, Long examId){
        return userRepository.findCandidateIdByEmailAndExamId(email, examId).isPresent();
    }
}
