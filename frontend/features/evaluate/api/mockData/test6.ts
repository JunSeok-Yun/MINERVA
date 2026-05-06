import { Test, QuestionType, ExamStatus } from "../../types/evaluateTypes";

export const test6: Test = {
  id: "test-6",
  name: "2025 백엔드 개발자 역량 평가",
  startTime: "2025-12-01 10:00:00",
  endTime: "2025-12-01 13:00:00",
  candidates: 15,
  completionRate: 0,
  examStatus: ExamStatus.PREPARING,
  questions: [
    {
      id: 1,
      title: "1. RESTful API 설계 원칙을 설명하시오.",
      type: QuestionType.INTENT,
      description: "RESTful API의 핵심 설계 원칙과 HTTP 메서드의 적절한 사용법을 설명해주세요.",
      solutionReviews: [
        {
          id: "sol1",
          startLine: 1,
          endLine: 1,
          content: "리소스 중심 설계: URL은 동사가 아닌 명사로 표현하며, 리소스를 나타내야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol2",
          startLine: 1,
          endLine: 1,
          content: "HTTP 메서드 활용: GET(조회), POST(생성), PUT(전체 수정), PATCH(부분 수정), DELETE(삭제) 등을 적절히 사용합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol3",
          startLine: 1,
          endLine: 1,
          content: "무상태성(Stateless): 각 요청은 독립적이며, 서버는 클라이언트의 상태를 저장하지 않습니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
    {
      id: 2,
      title: "2. 다음 Node.js 코드의 문제점을 찾아 리뷰하시오.",
      type: QuestionType.CODE_REVIEW,
      description: "비동기 처리와 에러 핸들링의 문제점을 찾아주세요.",
      solutionCode: `app.get('/users/:id', async (req, res) => {
  const userId = req.params.id;
  const user = await User.findById(userId);

  const posts = await Post.find({ userId });
  const comments = await Comment.find({ userId });

  res.json({
    user,
    posts,
    comments
  });
});`,
      solutionReviews: [
        {
          id: "sol4",
          startLine: 1,
          endLine: 12,
          content: "에러 핸들링이 없습니다. try-catch 블록으로 감싸거나 에러 미들웨어를 사용해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol5",
          startLine: 5,
          endLine: 6,
          content: "posts와 comments 조회가 순차적으로 실행됩니다. Promise.all을 사용하여 병렬로 처리하면 성능이 향상됩니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol6",
          startLine: 3,
          endLine: 3,
          content: "user가 null일 경우를 처리하지 않았습니다. 404 에러를 반환해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
    {
      id: 3,
      title: "3. JWT 인증 미들웨어를 구현하시오.",
      type: QuestionType.ASSIGNMENT,
      description: "Express.js에서 사용할 JWT 토큰 검증 미들웨어를 작성하세요.",
      solutionCode: `const jwt = require('jsonwebtoken');

function authMiddleware(req, res, next) {
  try {
    const token = req.headers.authorization?.split(' ')[1];

    if (!token) {
      return res.status(401).json({ error: 'No token provided' });
    }

    const decoded = jwt.verify(token, process.env.JWT_SECRET);
    req.user = decoded;
    next();
  } catch (error) {
    return res.status(401).json({ error: 'Invalid token' });
  }
}

module.exports = authMiddleware;`,
      solutionReviews: [
        {
          id: "sol7",
          startLine: 1,
          endLine: 18,
          content: "완전한 구현입니다. Authorization 헤더에서 토큰을 추출하고, JWT를 검증한 후 req.user에 저장합니다. 에러 처리도 적절합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
  ],
  candidateList: [
    {
      id: "c34",
      name: "김민준",
      email: "minjun.kim@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c35",
      name: "이서윤",
      email: "seoyoon.lee@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c36",
      name: "박지호",
      email: "jiho.park@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c37",
      name: "최수아",
      email: "sua.choi@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c38",
      name: "정예준",
      email: "yejun.jung@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c39",
      name: "강하은",
      email: "haeun.kang@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c40",
      name: "조우진",
      email: "woojin.jo@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c41",
      name: "윤시우",
      email: "siwoo.yoon@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c42",
      name: "장유나",
      email: "yuna.jang@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c43",
      name: "임도윤",
      email: "doyoon.lim@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c44",
      name: "한채원",
      email: "chaewon.han@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c45",
      name: "신준서",
      email: "junseo.shin@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c46",
      name: "배서연",
      email: "seoyeon.bae@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c47",
      name: "노민재",
      email: "minjae.noh@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
    {
      id: "c48",
      name: "홍지안",
      email: "jian.hong@example.com",
      status: "pending" as const,
      totalQuestions: 3,
    },
  ],
};
