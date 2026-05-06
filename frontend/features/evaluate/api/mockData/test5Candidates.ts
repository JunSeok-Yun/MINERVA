import { Candidate } from "../../types/evaluateTypes";
import { test5SubmittedCandidates } from "./test5SubmittedCandidates";
import { test5InProgressCandidates } from "./test5InProgressCandidates";
import { test5RegisteredCandidates } from "./test5RegisteredCandidates";

export const test5Candidates: Candidate[] = [
  ...test5SubmittedCandidates,
  ...test5InProgressCandidates,
  ...test5RegisteredCandidates,
];
