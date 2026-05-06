import { Test, QuestionType, ExamStatus } from "../../types/evaluateTypes";
import { test5Candidates } from "./test5Candidates";

export const test5: Test = {
  id: "test-5",
  name: "2025 풀스택 개발자 코딩 테스트",
  startTime: "2025-11-15 13:00:00",
  endTime: "2025-11-15 16:00:00",
  candidates: 50,
  completionRate: 20,
  examStatus: ExamStatus.IN_PROGRESS,
  questions: [
    {
      id: 1,
      title: "1. 다음 React 코드의 문제점을 찾아 리뷰하시오.",
      type: QuestionType.CODE_REVIEW,
      description: "useState와 useEffect를 사용한 컴포넌트의 문제점을 찾아주세요.",
      solutionCode: `function UserProfile({ userId }) {
const [user, setUser] = useState(null);
const [posts, setPosts] = useState([]);

useEffect(() => {
  fetch(\`/api/users/\${userId}\`)
    .then(res => res.json())
    .then(setUser);

  fetch(\`/api/users/\${userId}/posts\`)
    .then(res => res.json())
    .then(setPosts);
}, []);

return (
  <div>
    <h1>{user.name}</h1>
    <PostList posts={posts} />
  </div>
);
}`,
      solutionReviews: [
        {
          id: "sol1",
          startLine: 7,
          endLine: 13,
          content: "useEffect 의존성 배열에 userId가 누락되었습니다. userId가 변경되어도 데이터를 다시 가져오지 않습니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol2",
          startLine: 16,
          endLine: 16,
          content: "user가 null일 때 user.name에 접근하면 에러가 발생합니다. 로딩 상태를 처리해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol3",
          startLine: 7,
          endLine: 13,
          content: "두 개의 fetch 요청을 동시에 처리하고 있어 경쟁 조건(race condition)이 발생할 수 있습니다. Promise.all을 사용하거나 async/await로 처리해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
    {
      id: 2,
      title: "2. 비동기 처리를 개선하는 커스텀 훅을 작성하시오.",
      type: QuestionType.ASSIGNMENT,
      description: "useFetch 커스텀 훅을 작성하여 데이터 로딩, 에러, 재시도 기능을 구현하세요.",
      solutionCode: `function useFetch(url, options = {}) {
const [data, setData] = useState(null);
const [loading, setLoading] = useState(false);
const [error, setError] = useState(null);

const fetchData = useCallback(async () => {
  setLoading(true);
  setError(null);

  try {
    const response = await fetch(url, options);
    if (!response.ok) throw new Error('Network response was not ok');
    const result = await response.json();
    setData(result);
  } catch (err) {
    setError(err.message);
  } finally {
    setLoading(false);
  }
}, [url, options]);

useEffect(() => {
  fetchData();
}, [fetchData]);

return { data, loading, error, refetch: fetchData };
}`,
      solutionReviews: [
        {
          id: "sol4",
          startLine: 1,
          endLine: 26,
          content: "완전한 구현입니다. loading, error, data 상태를 관리하고 refetch 기능도 제공합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
  ],
  candidateList: test5Candidates,
};
