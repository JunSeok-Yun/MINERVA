import { Test, QuestionType, ExamStatus } from "../../types/evaluateTypes";

export const test4: Test = {
  id: "test-4",
  name: "2025 프론트엔드 개발자 실무 평가",
  startTime: "2025-11-25 14:00:00",
  endTime: "2025-11-25 17:00:00",
  candidates: 25,
  completionRate: 0,
  examStatus: ExamStatus.SCHEDULED,
  questions: [
    {
      id: 1,
      title: "1. React 컴포넌트 최적화 기법을 설명하시오.",
      type: QuestionType.INTENT,
      solutionReviews: [{} as any, {} as any, {} as any, {} as any, {} as any],
    },
    {
      id: 2,
      title: "2. 다음 코드의 성능 문제를 찾아 개선 방안을 제시하시오.",
      type: QuestionType.CODE_REVIEW,
      solutionCode: `function ProductList({ products }) {
return (
  <div>
    {products.map((product) => (
      <div key={product.id}>
        <img src={product.image} />
        <h3>{product.name}</h3>
        <p>{product.price}</p>
        <button onClick={() => addToCart(product)}>장바구니 담기</button>
      </div>
    ))}
  </div>
);
}`,
      solutionReviews: [
        {
          id: "sol1",
          startLine: 3,
          endLine: 12,
          content: "이미지 최적화 누락: img 태그에 loading='lazy'와 적절한 width/height를 설정하지 않아 성능 저하가 발생합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol2",
          startLine: 8,
          endLine: 8,
          content: "인라인 함수 재생성: onClick에 화살표 함수를 사용하면 매 렌더링마다 새 함수가 생성되어 불필요한 리렌더링을 유발합니다. useCallback을 사용해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol3",
          startLine: 2,
          endLine: 13,
          content: "메모이제이션 미사용: 컴포넌트를 React.memo로 감싸지 않아 부모 컴포넌트 리렌더링 시 불필요하게 재렌더링됩니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
    {
      id: 3,
      title: "3. 커스텀 훅을 사용하여 API 호출 로직을 구현하시오.",
      type: QuestionType.ASSIGNMENT,
      solutionCode: `function useApi(url) {
const [data, setData] = useState(null);
const [loading, setLoading] = useState(false);
const [error, setError] = useState(null);

useEffect(() => {
  setLoading(true);
  fetch(url)
    .then(res => res.json())
    .then(setData)
    .catch(setError)
    .finally(() => setLoading(false));
}, [url]);

return { data, loading, error };
}`,
      solutionReviews: [
        {
          id: "sol4",
          startLine: 1,
          endLine: 15,
          content: "기본적인 API 호출 커스텀 훅 구조입니다. useState로 data, loading, error 상태를 관리하고 useEffect에서 fetch를 실행합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
  ],
  candidateList: [
    // 등록만 된 응시자 (25명) - 아직 시험 시작 전
    {
      id: "c9",
      name: "한지민",
      email: "jimin.han@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c10",
      name: "오세훈",
      email: "sehun.oh@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c11",
      name: "신유진",
      email: "yujin.shin@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c12",
      name: "홍길동",
      email: "gildong.hong@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c13",
      name: "김철수",
      email: "chulsoo.kim@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c14",
      name: "박민지",
      email: "minji.park@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c15",
      name: "이준호",
      email: "junho.lee@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c16",
      name: "최은정",
      email: "eunjung.choi@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c17",
      name: "정수빈",
      email: "subin.jung@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c18",
      name: "강혜원",
      email: "hyewon.kang@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c19",
      name: "윤재영",
      email: "jaeyoung.yoon@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c20",
      name: "서현우",
      email: "hyunwoo.seo@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c21",
      name: "임지혜",
      email: "jihye.lim@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c22",
      name: "조민석",
      email: "minseok.cho@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c23",
      name: "안소영",
      email: "soyoung.ahn@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c24",
      name: "백승호",
      email: "seungho.baek@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c25",
      name: "송하윤",
      email: "hayoon.song@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c26",
      name: "권도윤",
      email: "doyoon.kwon@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c27",
      name: "황시우",
      email: "siwoo.hwang@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c28",
      name: "유다은",
      email: "daeun.yoo@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c29",
      name: "표준영",
      email: "junyoung.pyo@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c30",
      name: "남채원",
      email: "chaewon.nam@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c31",
      name: "진서연",
      email: "seoyeon.jin@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c32",
      name: "문태윤",
      email: "taeyoon.moon@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c33",
      name: "변은서",
      email: "eunseo.byun@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
  ],
};
