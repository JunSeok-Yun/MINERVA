"""문제 데이터 모델."""

from typing import List

from pydantic import BaseModel, Field, field_validator

from models.enums import ProblemType, ProblemStatus


class CodeReviewAnswer(BaseModel):
    """Code Review 답안 모델."""

    answerNumber: int = Field(..., ge=1)
    answer: str = Field(..., min_length=10, max_length=1000)
    startLine: int = Field(..., ge=1)
    endLine: int = Field(..., ge=1)
    isCore: bool = Field(default=True)

    @field_validator("answer")
    @classmethod
    def validate_answer(cls, v: str) -> str:
        """답안 검증."""
        if not v.strip():
            raise ValueError("Answer cannot be empty")
        return v.strip()


class CodeReviewBaseInfo(BaseModel):
    """Code Review 기본 정보 모델."""

    problemType: str = Field(default=ProblemType.CODE_REVIEW.value)
    problemMode: str = Field(default="PRACTICE")
    title: str = Field(..., min_length=5, max_length=200)
    description: str = Field(..., min_length=10, max_length=2000)
    status: str = Field(default=ProblemStatus.PENDING.value)
    tags: List[str] = Field(default_factory=list, max_items=10)

    @field_validator("title", "description")
    @classmethod
    def validate_text(cls, v: str) -> str:
        """텍스트 검증."""
        if not v.strip():
            raise ValueError("Text cannot be empty")
        return v.strip()


class CodeReviewProblem(BaseModel):
    """Code Review 문제 데이터 모델.

    Attributes:
        baseInfo: 문제 기본 정보
        content: 코드 스니펫 (마크다운 형식)
        language: 프로그래밍 언어
        correctCount: 정답 개수
        answers: 답안 리스트
    """

    baseInfo: CodeReviewBaseInfo
    content: str = Field(..., min_length=10, max_length=10000)
    language: str = Field(..., min_length=1, max_length=50)
    correctCount: int = Field(..., ge=1)
    answers: List[CodeReviewAnswer] = Field(..., min_items=1)

    @field_validator("content")
    @classmethod
    def validate_content(cls, v: str) -> str:
        """코드 콘텐츠 검증."""
        if not v.strip():
            raise ValueError("Content cannot be empty")
        return v.strip()

    @field_validator("correctCount")
    @classmethod
    def validate_correct_count(cls, v: int, info) -> int:
        """정답 개수 검증.

        correctCount는 isCore=True인 답안의 개수와 일치해야 합니다.
        """
        # answers가 이미 검증된 경우 core 답안 개수와 비교
        if hasattr(info, 'data') and 'answers' in info.data:
            answers = info.data['answers']
            core_count = sum(1 for ans in answers if ans.get('isCore', True))
            if v != core_count:
                raise ValueError(
                    f"correctCount ({v}) must match the number of core answers ({core_count})"
                )
        return v


class IntentAnswer(BaseModel):
    """Intent 답안 모델."""

    questionNumber: int = Field(..., ge=0)
    question: str = Field(..., min_length=10, max_length=500)
    answer: str = Field(..., min_length=10, max_length=1000)
    startLine: int = Field(..., ge=1)
    endLine: int = Field(..., ge=1)

    @field_validator("question", "answer")
    @classmethod
    def validate_text(cls, v: str) -> str:
        """텍스트 검증."""
        if not v.strip():
            raise ValueError("Text cannot be empty")
        return v.strip()


class IntentBaseInfo(BaseModel):
    """Intent 문제 기본 정보 모델."""

    problemType: str = Field(default=ProblemType.INTENT.value)
    problemMode: str = Field(default="PRACTICE")
    title: str = Field(..., min_length=5, max_length=200)
    description: str = Field(..., min_length=10, max_length=2000)
    status: str = Field(default=ProblemStatus.PENDING.value)
    tags: List[str] = Field(default_factory=list, max_items=10)

    @field_validator("title", "description")
    @classmethod
    def validate_text(cls, v: str) -> str:
        """텍스트 검증."""
        if not v.strip():
            raise ValueError("Text cannot be empty")
        return v.strip()


class IntentProblem(BaseModel):
    """Intent 문제 데이터 모델.

    Attributes:
        baseInfo: 문제 기본 정보
        content: 코드 스니펫 (마크다운 형식)
        language: 프로그래밍 언어
        answers: 답안 리스트 (질문과 답변)
    """

    baseInfo: IntentBaseInfo
    content: str = Field(..., min_length=10, max_length=10000)
    language: str = Field(..., min_length=1, max_length=50)
    answers: List[IntentAnswer] = Field(..., min_items=1)

    @field_validator("content")
    @classmethod
    def validate_content(cls, v: str) -> str:
        """코드 콘텐츠 검증."""
        if not v.strip():
            raise ValueError("Content cannot be empty")
        return v.strip()
