import type {
  ExamInfo,
  PledgeAgreement,
  ProblemAnswer,
  ExamSubmission,
} from '@/features/candidate/types/candidate.types';
import { apiClient } from '@/lib/api/client';

/**
 * 시험 정보 조회
 */
export const getExamInfo = async (examId: number): Promise<ExamInfo> => {
  return apiClient.get(`/api/exams/${examId}`);
};

/**
 * 서약서 제출
 */
export const submitPledge = async (
  examId: number,
  pledge: PledgeAgreement
): Promise<void> => {
  await apiClient.post(`/api/exams/${examId}/pledge`, pledge);
};

/**
 * 임시 저장
 */
export const saveAnswer = async (
  examId: number,
  answer: ProblemAnswer
): Promise<void> => {
  await apiClient.post(`/api/exams/${examId}/answers/${answer.problemId}`, answer);
};

/**
 * 시험 제출
 */
export const submitExam = async (
  submission: ExamSubmission
): Promise<void> => {
  await apiClient.post(`/api/exams/${submission.examId}/submit`, submission);
};

/**
 * 저장된 답안 조회
 */
export const getSavedAnswers = async (
  examId: number
): Promise<ProblemAnswer[]> => {
  return apiClient.get(`/api/exams/${examId}/answers`);
};
