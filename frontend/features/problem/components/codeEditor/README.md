# CodeEditor

GitLab 스타일의 코드 리뷰 에디터 컴포넌트

## 🎯 주요 기능

### 1. Variant 패턴
문제 타입별 사전 설정을 제공하여 간편하게 사용

```typescript
<CodeEditor variant="debugging" code={code} />
<CodeEditor variant="intent-review" code={code} restrictedAreas={areas} />
```

### 2. GitLab 스타일 리뷰
- **자유 모드**: 마우스를 따라 이동하는 호버 버튼
- **제한 모드**: 서버 지정 영역의 시작 라인에 고정 버튼
- 클릭 → 단일 라인 리뷰
- 드래그 → 범위 리뷰
- 라인 사이에 입력창 삽입 (View Zone)

### 3. 리뷰 관리
- 여러 리뷰 동시 작성 가능
- 수정/삭제 (제출 전까지만)
- 제출 후 읽기 전용 모드

## 📦 Variants

| Variant | 코드 편집 | 리뷰 작성 | 설명 |
|---------|---------|---------|------|
| `debugging` | ✅ | 자유 | 디버깅 테스트 |
| `assignment` | ✅ | 자유 | 과제 테스트 |
| `review-weakness` | ❌ | 자유 | 취약점 파악 |
| `review-intent` | ❌ | 제한 | 의도 서술 (서버 지정 영역만) |
| `submission-history` | ❌ | 읽기 전용 | 제출 기록 보기 |
| `problem-description` | ❌ | ❌ | 문제 설명 (힌트/하이라이트만) |
| `custom` | 직접 설정 | 직접 설정 | 커스텀 모드 |

## 🚀 사용 예시

### 1. 디버깅 테스트
```typescript
"use client";

import { useState } from "react";
import { CodeEditor, Review } from "@/features/problem/components/codeEditor";

export default function DebuggingPage() {
  const [code, setCode] = useState("function test() {\n  return 1;\n}");
  const [reviews, setReviews] = useState<Review[]>([]);

  return (
    <CodeEditor
      variant="debugging"
      code={code}
      language="javascript"
      onCodeChange={setCode}
      onReviewsChange={setReviews}
    />
  );
}
```

### 2. 의도 서술 테스트 (제한 모드)
```typescript
"use client";

import { useState } from "react";
import { CodeEditor, Review, RestrictedArea } from "@/features/problem/components/codeEditor";

export default function IntentReviewPage() {
  const [reviews, setReviews] = useState<Review[]>([]);

  // TODO: 서버에서 받아올 데이터
  const restrictedAreas: RestrictedArea[] = [
    {
      id: "area-1",
      startLine: 3,
      endLine: 5,
      // description: "이 부분의 의도를 설명하세요"
    },
    {
      id: "area-2",
      startLine: 8,
      endLine: 10,
      // description: "이 함수의 목적은 무엇인가요?"
    },
  ];

  return (
    <CodeEditor
      variant="review-intent"
      code={problemCode}
      language="javascript"
      restrictedAreas={restrictedAreas}
      onReviewsChange={setReviews}
    />
  );
}
```

### 3. 제출 기록 보기 (읽기 전용)
```typescript
"use client";

import { CodeEditor, Review } from "@/features/problem/components/codeEditor";

export default function SubmissionHistoryPage() {
  // TODO: 서버에서 받아올 제출된 코드와 리뷰
  const submittedReviews: Review[] = [
    {
      id: "review-1",
      startLine: 3,
      endLine: 3,
      content: "이 변수는 사용자 입력을 저장합니다.",
      status: "saved",
    },
  ];

  return (
    <CodeEditor
      variant="submission-history"
      code={submittedCode}
      language="javascript"
      initialReviews={submittedReviews}
    />
  );
}
```

### 4. 커스텀 설정
```typescript
<CodeEditor
  variant="custom"
  code={code}
  language="python"
  editable={true}
  reviewEnabled={true}
  reviewMode="free"
  height="800px"
  onCodeChange={setCode}
  onReviewsChange={setReviews}
/>
```

## 📋 Props

### BaseCodeEditorProps
| Prop | Type | Required | Default | Description |
|------|------|----------|---------|-------------|
| `code` | `string` | ✅ | - | 표시할 코드 |
| `language` | `string` | ✅ | - | 프로그래밍 언어 |
| `height` | `string` | ❌ | `"600px"` | 에디터 높이 |
| `className` | `string` | ❌ | - | CSS 클래스명 |

### EditableProps (variant="custom" 시)
| Prop | Type | Required | Description |
|------|------|----------|-------------|
| `editable` | `boolean` | ❌ | 코드 편집 가능 여부 |
| `onCodeChange` | `(code: string) => void` | ❌ | 코드 변경 콜백 |

### ReviewSystemProps (variant="custom" 시)
| Prop | Type | Required | Description |
|------|------|----------|-------------|
| `reviewEnabled` | `boolean` | ❌ | 리뷰 기능 활성화 |
| `reviewMode` | `"free" \| "restricted" \| "readonly"` | ❌ | 리뷰 모드 |
| `restrictedAreas` | `RestrictedArea[]` | ❌ | 제한된 영역 (restricted 모드) |
| `initialReviews` | `Review[]` | ❌ | 초기 리뷰 (readonly 모드) |
| `onReviewsChange` | `(reviews: Review[]) => void` | ❌ | 리뷰 변경 콜백 |

## 📝 타입 정의

### Review
```typescript
interface Review {
  id: string;
  startLine: number;
  endLine: number;
  content: string;
  status: "draft" | "saved";
}
```

### RestrictedArea
```typescript
interface RestrictedArea {
  id: string;
  startLine: number;
  endLine: number;
  // TODO: 서버 데이터 구조에 따라 추가 필드 정의
  // description?: string;
}
```

## 🎨 UI/UX

### 자유 모드 (free)
```
  1  code...        [+]  ← 마우스 따라 이동하는 호버 버튼
  2  code...
  3  code...        [+]  ← 클릭 또는 드래그
```

### 제한 모드 (restricted)
```
  3  const x = 10;  [💬]  ← 고정 버튼 (영역 1 시작)
  4  const y = 20;        ← 하이라이팅
  5  return x + y;        ← 하이라이팅
  6
  7  // 일반 코드 (버튼 없음)
  8
  9  function foo() {  [💬]  ← 고정 버튼 (영역 2 시작)
```

### 리뷰 입력창
```
  3  const x = 10;
     ┌─────────────────────────────────────┐
     │ 💬 리뷰 작성 (3줄)             [×] │
     │ ┌─────────────────────────────────┐ │
     │ │ 리뷰를 입력하세요...              │ │
     │ └─────────────────────────────────┘ │
     │                     [취소] [저장]   │
     └─────────────────────────────────────┘
  4  return x * 2;
```

## 🔧 내부 구조

```
codeEditor/
├── CodeEditor.tsx              # Variant 라우터
├── CodeEditorImpl.tsx          # 실제 구현
├── variants.ts                 # Variant 설정
├── ReviewInputZone.tsx         # 입력 UI
├── ReviewDisplayZone.tsx       # 표시 UI
├── hooks/
│   ├── useReviewSystem.ts      # 리뷰 CRUD
│   ├── useGlyphMarginButton.ts # 호버/고정 버튼
│   ├── useDragSelection.ts     # 드래그 선택
│   ├── useEditorDecorations.ts # 시각 효과
│   └── useViewZones.ts         # View Zone 관리
├── types.ts                    # 타입 정의
├── constants.ts                # 상수
└── utils.ts                    # 유틸리티
```

## 🚨 주의사항

1. **서버 데이터 연결 필요**
   - `RestrictedArea`에 추가 필드 정의
   - `initialReviews` 데이터 구조 확인
   - 힌트/하이라이트 데이터 타입 정의

2. **"use client" 필수**
   - 이 컴포넌트는 클라이언트 컴포넌트입니다
   - 사용하는 페이지에 `"use client"` 추가 필요

3. **Variant 설정 조정**
   - `variants.ts` 파일에서 각 variant의 동작 커스터마이징 가능

## 📚 관련 라이브러리

- `@monaco-editor/react`: Monaco Editor
- `lucide-react`: 아이콘
- `react-dom/client`: View Zone 렌더링
- `tailwindcss`: 스타일링
