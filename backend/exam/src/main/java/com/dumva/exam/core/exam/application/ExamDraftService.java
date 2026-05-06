package com.dumva.exam.core.exam.application;

import com.dumva.exam.core.exam.application.dto.exam.ExamDraftData;
import com.dumva.exam.core.exam.application.dto.exam.ExamDraftResponse;
import com.dumva.exam.core.exam.application.dto.exam.ExamDraftSaveCommand;
import com.dumva.exam.core.exam.domain.entity.exam.ExamDraft;
import com.dumva.exam.core.exam.domain.repository.exam.ExamDraftRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExamDraftService {

    private final ExamDraftRepository examDraftRepository;
    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    /**
     * 임시저장 (사용자당 1개만 유지, 덮어쓰기)
     */
    @Transactional
    public Long saveDraft(ExamDraftSaveCommand command, Long authorId, String authorName, String authorEmail) {

        // DTO → JSON 변환
        ExamDraftData draftData = new ExamDraftData(
                command.examTitle(),
                command.startTime(),
                command.endTime(),
                command.problems()
        );

        String draftJson;
        try {
            draftJson = objectMapper.writeValueAsString(draftData);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Draft 데이터 JSON 변환 실패", e);
        }

        // 기존 임시저장이 있으면 업데이트, 없으면 새로 생성
        Optional<ExamDraft> existingDraft = examDraftRepository.findByAuthorUserId(authorId);


        ExamDraft examDraft;
        if (existingDraft.isPresent()) {
            // 덮어쓰기
            examDraft = existingDraft.get();
            examDraft.updateDraft(draftJson);
            // 명시적으로 save() 호출 추가!
            examDraft = examDraftRepository.save(examDraft);
        } else {
            // 새로 생성
            examDraft = ExamDraft.builder()
                    .authorUserId(authorId)
                    .authorUserName(authorName)
                    .authorUserEmail(authorEmail)
                    .draftData(draftJson)
                    .build();

            ExamDraft savedDraft = examDraftRepository.save(examDraft);
            examDraft = savedDraft;
        }

        // flush 추가로 즉시 DB에 반영
        examDraftRepository.flush();
        return examDraft.getId();
    }

    /**
     * 임시저장 조회
     */
    @Transactional(readOnly = true)
    public ExamDraftResponse getDraft(Long authorId) {

        Optional<ExamDraft> draftOptional = examDraftRepository.findByAuthorUserId(authorId);

        // 임시저장이 없으면 빈 객체 반환
        if (draftOptional.isEmpty()) {
            return ExamDraftResponse.empty();
        }

        ExamDraft draft = draftOptional.get();
        ExamDraftData draftData;
        try {
            draftData = objectMapper.readValue(draft.getDraftData(), ExamDraftData.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Draft 데이터 파싱 실패", e);
        }

        return ExamDraftResponse.of(
                draft.getId(),
                draftData,
                draft.getCreatedAt(),
                draft.getUpdatedAt()
        );
    }

    /**
     * 임시저장 삭제
     */
    @Transactional
    public void deleteDraft(Long authorId) {

        if (!examDraftRepository.existsByAuthorUserId(authorId)) {
            throw new IllegalArgumentException("삭제할 임시저장이 없습니다.");
        }

        examDraftRepository.deleteByAuthorUserId(authorId);
    }

    /**
     * 임시저장 존재 여부 확인
     */
    @Transactional(readOnly = true)
    public boolean hasDraft(Long authorId) {
        return examDraftRepository.existsByAuthorUserId(authorId);
    }
}
