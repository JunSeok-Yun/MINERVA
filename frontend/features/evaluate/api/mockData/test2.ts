import { Test, QuestionType, ExamStatus } from "../../types/evaluateTypes";
import { test2Candidates } from "./test2Candidates";

export const test2: Test = {
  id: "test-2",
  name: "2025 하반기 인턴 코딩 테스트",
  startTime: "2025-11-13 09:00:00",
  endTime: "2025-11-13 12:00:00",
  candidates: 42,
  completionRate: 67,
  examStatus: ExamStatus.GRADING,
  questions: [
    {
      id: 1,
      title: "1. 사용자 인증 코드의 보안 취약점을 찾아 리뷰를 작성하시오.",
      type: QuestionType.CODE_REVIEW,
      solutionCode: `// 사용자 인증 처리 함수
function authenticateUser(username, password) {
const user = database.query("SELECT * FROM users WHERE username = '" + username + "'");

if (!user) {
  return { success: false, message: "사용자를 찾을 수 없습니다" };
}

// 비밀번호 확인
if (user.password === password) {
  const token = generateToken(user);
  return { success: true, token: token };
}

return { success: false, message: "비밀번호가 일치하지 않습니다" };
}

function generateToken(user) {
return btoa(user.id + ":" + user.username + ":" + Date.now());
}`,
      solutionReviews: [
        {
          id: "sol1",
          startLine: 3,
          endLine: 3,
          content: "SQL Injection 취약점: 사용자 입력값(username)을 직접 SQL 쿼리에 결합하면 SQL Injection 공격에 취약합니다. Prepared Statement 또는 ORM을 사용해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol2",
          startLine: 10,
          endLine: 10,
          content: "평문 비밀번호 비교: 비밀번호를 평문으로 저장하고 비교하는 것은 심각한 보안 문제입니다. bcrypt, scrypt 등의 해시 함수를 사용해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol3",
          startLine: 18,
          endLine: 20,
          content: "안전하지 않은 토큰 생성: Base64 인코딩은 암호화가 아니므로 쉽게 디코딩될 수 있습니다. JWT나 암호학적으로 안전한 토큰 생성 방식을 사용해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
    {
      id: 2,
      title: "2. 다음 코드의 의도를 설명하시오.",
      type: QuestionType.INTENT,
      solutionCode: `function processOrder(order) {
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
      solutionReviews: [
        {
          id: "sol4",
          startLine: 2,
          endLine: 5,
          content: "주문 객체와 주문 항목의 존재 여부를 검증하여 유효하지 않은 주문을 걸러냅니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol5",
          startLine: 7,
          endLine: 11,
          content: "주문 항목들을 순회하며 가격과 수량을 곱하여 총 주문 금액을 계산합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol6",
          startLine: 13,
          endLine: 15,
          content: "총액이 50,000원 이상이면 배송비를 무료로 하고, 미만이면 3,000원의 배송비를 부과합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol7",
          startLine: 17,
          endLine: 20,
          content: "쿠폰이 있는 경우 할인율을 적용하여 최종 금액을 계산합니다.",
          status: "saved" as const,
          isCore: true,
        },
        {
          id: "sol8",
          startLine: 22,
          endLine: 28,
          content: "주문 요약 정보를 객체로 반환합니다. 소계, 배송비, 총액, 할인율을 포함합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
    {
      id: 3,
      title: "3. 배열에서 중복을 제거하는 함수를 구현하시오.",
      type: QuestionType.ASSIGNMENT,
      solutionCode: `function removeDuplicates(arr) {
return [...new Set(arr)];
}`,
      solutionReviews: [
        {
          id: "sol6",
          startLine: 1,
          endLine: 3,
          content: "Set을 사용하여 중복을 제거하고 배열로 변환합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
    {
      id: 4,
      title: "4. 다음 코드의 버그를 찾아 수정하시오.",
      type: QuestionType.DEBUG,
      solutionCode: `function findMax(numbers) {
let max = 0;
for (let i = 0; i < numbers.length; i++) {
  if (numbers[i] > max) {
    max = numbers[i];
  }
}
return max;
}`,
      solutionReviews: [
        {
          id: "sol7",
          startLine: 2,
          endLine: 2,
          content: "초기값을 0으로 설정하면 배열의 모든 값이 음수일 때 잘못된 결과를 반환합니다. numbers[0]이나 -Infinity로 초기화해야 합니다.",
          status: "saved" as const,
          isCore: true,
        },
      ],
    },
  ],
  candidateList: test2Candidates,
};
