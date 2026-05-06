import { DriveStep } from "driver.js";
import type { ProblemType } from "@/features/problem/types/problemTypes";

/**
 * 디버깅 테스트 투어 단계
 */
const debuggingTourSteps: DriveStep[] = [
  {
    element: "[data-tour='problem-description']",
    popover: {
      title: "디버깅 테스트",
      description:
        "코드에 숨어있는 버그를 찾아 수정하는 테스트입니다. 주어진 코드를 분석하고, 테스트 케이스를 통과하도록 버그를 수정하세요.",
      side: "bottom",
      align: "start",
    },
  },
  {
    element: "[data-tour='test-cases']",
    popover: {
      title: "테스트 케이스",
      description:
        "제출하기 전에 여기서 테스트 케이스를 확인할 수 있습니다. 제출 후에는 실시간으로 각 테스트 케이스의 통과 여부를 확인할 수 있습니다.",
      side: "top",
      align: "start",
    },
  },
  {
    element: "[data-tour='file-tree']",
    popover: {
      title: "파일 트리",
      description:
        "여러 파일로 구성된 프로젝트의 경우, 파일 트리에서 파일을 선택하여 편집할 수 있습니다. 각 파일을 클릭하면 에디터에 내용이 표시됩니다.",
      side: "right",
      align: "start",
    },
  },
  {
    element: "[data-tour='code-editor']",
    popover: {
      title: "코드 에디터",
      description:
        "Monaco 에디터에서 직접 코드를 수정할 수 있습니다. 자동완성, 구문 강조 등 다양한 기능을 제공합니다. 버그를 찾아 수정해보세요!",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='submit-button']",
    popover: {
      title: "제출하기",
      description:
        "코드 수정이 완료되면 이 버튼을 클릭하여 제출하세요. 제출 후 실시간으로 테스트 케이스 결과를 확인할 수 있습니다.",
      side: "bottom",
      align: "end",
    },
  },
  {
    element: "[data-tour='submission-history']",
    popover: {
      title: "제출 기록",
      description:
        "이 탭에서 이전 제출 기록을 확인할 수 있습니다. 각 제출의 코드와 통과한 테스트 케이스를 볼 수 있습니다.",
      side: "bottom",
      align: "start",
    },
  },
];

/**
 * 과제 테스트 투어 단계
 */
const assignmentTourSteps: DriveStep[] = [
  {
    element: "[data-tour='problem-description']",
    popover: {
      title: "과제 테스트",
      description:
        "주어진 요구사항에 맞춰 코드를 작성하는 테스트입니다. 문제 설명을 자세히 읽고 요구사항을 충족하는 코드를 작성하세요.",
      side: "bottom",
      align: "start",
    },
  },
  {
    element: "[data-tour='file-tree']",
    popover: {
      title: "파일 트리",
      description:
        "여러 파일로 구성된 프로젝트의 경우, 파일 트리에서 파일을 선택하여 편집할 수 있습니다. 각 파일을 클릭하면 에디터에 내용이 표시됩니다.",
      side: "right",
      align: "start",
    },
  },
  {
    element: "[data-tour='code-editor']",
    popover: {
      title: "코드 에디터",
      description:
        "Monaco 에디터에서 직접 코드를 수정할 수 있습니다. 자동완성, 구문 강조 등 다양한 기능을 제공합니다. 과제를 완수해보세요!",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='test-cases']",
    popover: {
      title: "숨겨진 테스트 케이스",
      description:
        "과제 테스트는 테스트 케이스가 숨겨져 있습니다. 제출 후 통과한 테스트 개수만 확인할 수 있으니 요구사항을 꼼꼼히 확인하세요.",
      side: "top",
      align: "start",
    },
  },
  {
    element: "[data-tour='submit-button']",
    popover: {
      title: "제출하기",
      description:
        "코드 작성이 완료되면 제출하세요. 제출 후 통과한 테스트 케이스의 개수를 확인할 수 있습니다.",
      side: "bottom",
      align: "end",
    },
  },
  {
    element: "[data-tour='submission-history']",
    popover: {
      title: "제출 기록",
      description:
        "이 탭에서 이전 제출 기록을 확인할 수 있습니다. 각 제출의 코드와 통과한 테스트 케이스를 볼 수 있습니다.",
      side: "bottom",
      align: "start",
    },
  },
];

/**
 * 리뷰 테스트 투어 단계
 */
const weaknessTourSteps: DriveStep[] = [
  {
    element: "[data-tour='problem-description']",
    popover: {
      title: "리뷰 테스트",
      description:
        "코드의 문제점을 찾아내는 테스트입니다. 주어진 코드를 분석하고, 문제가 있는 부분에 리뷰를 작성하세요.",
      side: "bottom",
      align: "start",
    },
  },
  {
    element: "[data-tour='code-editor']",
    popover: {
      title: "코드 분석",
      description:
        "코드는 읽기 전용입니다. 코드를 신중히 분석하여 SQL 인젝션, XSS, CSRF 등의 문제점을 찾아보세요.",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='review-button']",
    popover: {
      title: "리뷰 버튼",
      description:
        "마우스를 '라인번호 왼쪽 마진'에 올리면 버튼이 나타납니다. 취약점을 발견한 라인의 번호 옆에 있는 버튼을 클릭(한 줄), 드래그(여러 줄)하면 리뷰를 작성할 수 있습니다. ",
      side: "right",
      align: "start",
    },
  },
  {
    element: "[data-tour='review-input']",
    popover: {
      title: "리뷰 작성",
      description:
        "발견한 문제점의 종류와 설명을 작성하세요. !! 리뷰를 작성하는 위치는 채점에 영향을 주지 않습니다. 본인이 생각하기에 적절한 위치에 리뷰를 해 주세요",
      side: "right",
      align: "start",
    },
  },
  {
    element: "[data-tour='review-list']",
    popover: {
      title: "리뷰 목록",
      description:
        "작성한 리뷰 목록을 확인할 수 있습니다. 카드를 클릭하면 해당 코드 위치로 이동하고, 마우스를 올리면 해당 라인이 하이라이트됩니다.",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='submit-button']",
    popover: {
      title: "제출하기",
      description:
        "모든 리뷰를 작성했다면 제출하세요. 힌트를 참고할 수도 있어요!",
      side: "bottom",
      align: "end",
    },
  },
  {
    element: "[data-tour='submission-history']",
    popover: {
      title: "제출 기록",
      description:
        "이전 제출 기록에서 제출한 리뷰 내용과 점수를 확인할 수 있습니다.",
      side: "bottom",
      align: "start",
    },
  },
];

/**
 * 의도 테스트 투어 단계
 */
const intentTourSteps: DriveStep[] = [
  {
    element: "[data-tour='problem-description']",
    popover: {
      title: "의도 테스트",
      description:
        "코드의 의도와 기능을 이해하는 테스트입니다. 코드를 읽고 분석하여 각 질문에 답변하세요.",
      side: "bottom",
      align: "start",
    },
  },
  {
    element: "[data-tour='code-editor']",
    popover: {
      title: "코드 분석",
      description:
        "코드는 읽기 전용입니다. 코드를 읽고 각 부분의 동작 방식과 목적을 이해하세요.",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='question-list']",
    popover: {
      title: "질문 목록",
      description:
        "코드와 관련된 질문들이 표시됩니다. 각 질문은 코드의 특정 부분과 연관되어 있습니다.",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='question-card']",
    popover: {
      title: "질문 카드 상호작용",
      description:
        "질문 카드에 마우스를 올리거나 답변 입력란을 클릭하면, 관련된 코드 영역이 자동으로 하이라이트됩니다. 이를 통해 질문과 코드를 쉽게 연결할 수 있습니다.",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='answer-input']",
    popover: {
      title: "답변 작성",
      description:
        "각 질문에 대한 답변을 작성하세요. 코드를 정확히 이해했는지 확인하는 질문들입니다.",
      side: "left",
      align: "start",
    },
  },
  {
    element: "[data-tour='submit-button']",
    popover: {
      title: "제출하기",
      description:
        "모든 질문에 답변했다면 제출하세요. 제출 후 채점 결과를 확인할 수 있습니다.",
      side: "bottom",
      align: "end",
    },
  },
  {
    element: "[data-tour='submission-history']",
    popover: {
      title: "제출 기록",
      description:
        "이전 제출 기록에서 제출한 답변과 점수를 확인할 수 있습니다.",
      side: "bottom",
      align: "start",
    },
  },
];

/**
 * 문제 유형별 투어 단계 매핑
 */
export const tourStepsMap: Record<ProblemType, DriveStep[]> = {
  debugging: debuggingTourSteps,
  assignment: assignmentTourSteps,
  "review-weakness": weaknessTourSteps,
  "review-intent": intentTourSteps,
};

/**
 * 문제 유형에 따른 투어 단계 가져오기
 */
export const getTourSteps = (problemType: ProblemType): DriveStep[] => {
  return tourStepsMap[problemType] || [];
};
