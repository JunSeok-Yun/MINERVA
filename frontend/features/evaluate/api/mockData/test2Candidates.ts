import { Candidate } from "../../types/evaluateTypes";

export const test2Candidates: Candidate[] = [
    {
      id: "c6",
      name: "강동현",
      email: "donghyun.kang@example.com",
      startedAt: "2025-11-13 09:05:10",
      submittedAt: "2025-11-13 11:45:20",
      status: "grading" as const,
      correctAnswers: 1, // 1번 문제 채점 완료
      totalQuestions: 4,
      // 2번 문제 (INTENT) - 주문 처리 함수 의도 설명
      submittedCode: `function processOrder(order) {
// 주문 유효성 검사
if (!order || !order.items || order.items.length === 0) {
  throw new Error('Invalid order');
}

// 총액 계산
let total = 0;
for (let item of order.items) {
  total += item.price * item.quantity;
}

// 배송비 계산
const shippingFee = total >= 50000 ? 0 : 3000;
total += shippingFee;

// 할인 적용
if (order.coupon) {
  total *= (1 - order.coupon.discount);
}

return {
  subtotal: total - shippingFee,
  shippingFee,
  total,
  discount: order.coupon ? order.coupon.discount * 100 : 0
};
}`,
      submittedReviews: [
        {
          id: "r1",
          startLine: 2,
          endLine: 5,
          content: "주문이 유효한지 확인하는 검증 로직입니다. 주문 객체나 항목이 없으면 에러를 발생시킵니다.",
          status: "saved" as const,
        },
        {
          id: "r2",
          startLine: 7,
          endLine: 11,
          content: "각 상품의 가격에 수량을 곱해서 전체 금액을 계산합니다.",
          status: "saved" as const,
        },
        {
          id: "r3",
          startLine: 13,
          endLine: 15,
          content: "5만원 이상 구매 시 배송비 무료, 아니면 3천원 배송비를 추가합니다.",
          status: "saved" as const,
        },
        {
          id: "r4",
          startLine: 17,
          endLine: 20,
          content: "쿠폰이 있으면 할인을 적용합니다.",
          status: "saved" as const,
        },
        {
          id: "r5",
          startLine: 22,
          endLine: 28,
          content: "계산된 금액 정보를 객체 형태로 반환합니다.",
          status: "saved" as const,
        },
      ],
    },
    {
      id: "c7",
      name: "윤서아",
      email: "seoa.yoon@example.com",
      startedAt: "2025-11-13 09:08:25",
      submittedAt: "2025-11-13 11:50:35",
      status: "graded" as const,
      passed: false,
      correctAnswers: 2,
      totalQuestions: 4,
      submittedCode: `// 파일 업로드 처리
async function uploadFile(req, res) {
const file = req.files.document;
const uploadPath = "/uploads/" + file.name;

// 파일 저장
await file.mv(uploadPath);

// 업로드된 파일 URL 반환
res.json({
  success: true,
  fileUrl: "http://example.com" + uploadPath
});
}`,
      submittedReviews: [
        {
          id: "r4",
          startLine: 3,
          endLine: 3,
          content: "경로 조작 취약점: 파일 이름을 검증 없이 사용하면 경로 조작 공격(Path Traversal)이 가능합니다. 파일 이름을 sanitize해야 합니다.",
          status: "saved" as const,
        },
        {
          id: "r5",
          startLine: 3,
          endLine: 6,
          content: "파일 타입 검증 누락: 업로드되는 파일의 확장자와 MIME 타입을 검증하지 않으면 악성 파일이 업로드될 수 있습니다.",
          status: "saved" as const,
        },
      ],
    },
    {
      id: "c8",
      name: "임재호",
      email: "jaeho.lim@example.com",
      startedAt: "2025-11-13 09:12:40",
      submittedAt: "2025-11-13 11:52:15",
      status: "pending" as const,
      totalQuestions: 4,
      submittedCode: `// 사용자 프로필 조회
function getUserProfile(userId) {
const profile = eval("database.users.find(u => u.id == " + userId + ")");

return {
  id: profile.id,
  name: profile.name,
  email: profile.email,
  isAdmin: profile.role === 'admin'
};
}`,
      submittedReviews: [
        {
          id: "r6",
          startLine: 3,
          endLine: 3,
          content: "코드 인젝션 취약점: eval()을 사용하면 임의의 코드가 실행될 수 있습니다. 절대 사용하면 안 됩니다.",
          status: "saved" as const,
        },
      ],
    },
  ];
