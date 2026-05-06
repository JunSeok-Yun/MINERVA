"""Enum 타입 정의 모듈."""

from enum import Enum


class ProblemType(str, Enum):
    """문제 타입 Enum."""

    CODE_REVIEW = "code_review"
    INTENT = "intent"


class ProblemStatus(str, Enum):
    """문제 상태 Enum."""

    PENDING = "PENDING"
    APPROVED = "APPROVED"
    REJECTED = "REJECTED"
