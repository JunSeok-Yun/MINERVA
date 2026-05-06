# RAG 기반 자동 문제 생성 시스템 - 포팅 매뉴얼

RAG를 활용하여 기존 코딩 문제를 분석하고 중복되지 않는 새로운 문제를 자동 생성하는 시스템입니다.

## 프로젝트 개요

- **목적**: Code Review/Intent 문제 자동 생성
- **주요 기능**: Qdrant 벡터 DB 기반 중복 검사, LLM 품질 검증, Problem API 자동 제출
- **기술 스택**: Python 3.11+, Qdrant, sentence-transformers, GMS API

---

## 사전 요구사항

- **Python 3.11+**
- **Docker** (Qdrant 실행용)
- **Problem API JWT 토큰**
- **GMS API Key**

---

## 설치 및 실행

### 1. 의존성 설치

```bash
pip install -r requirements.txt
```

### 2. 환경 설정

**`.env` 파일 생성:**
```bash
ADMIN_JWT_TOKEN=your_admin_jwt_token_here
GMS_API_KEY=your_gms_api_key_here
```

**`config.yaml` 수정:**
```yaml
problem_api:
  url: https://your-api-url/api/v1

gms:
  model_name: gpt-5-mini
  temperature: 1.0
  max_tokens: 10000

qdrant:
  url: http://localhost:6333
  similarity_threshold: 0.85

problem_generation:
  code_review_count: 1
  intent_count: 1
  rag_context_size: 5

ai_validation:
  threshold: 8.0
  enable_gpt: false
  enable_gemini: false
  enable_claude: false
```

### 3. Qdrant 실행

```bash
docker run -d \
  --name qdrant \
  -p 6333:6333 \
  -v $(pwd)/qdrant_storage:/qdrant/storage \
  qdrant/qdrant

# 확인
curl http://localhost:6333/health
```

### 4. 애플리케이션 실행

```bash
python src/main.py
```

**실행 흐름:**
1. Qdrant 컬렉션 생성
2. Problem API에서 승인된 문제 가져오기
   - 페이지네이션으로 전체 문제 조회
   - Qdrant에 이미 있는 문제는 스킵
   - 새로운 문제만 분석 및 임베딩 후 저장
3. pending 문제 재전송 시도
4. 새 문제 생성 (Code Review + Intent)
   - Qdrant에서 유사 문제 검색 (RAG)
   - LLM으로 새 문제 생성
   - 중복 검사 (유사도 0.85 이상 시 재생성)
   - Pydantic 검증
   - AI 품질 검증 (활성화 시)
   - Problem API 제출

---

## 디렉토리 구조

```
problem-generator/
├── config.yaml                # 애플리케이션 설정
├── .env                       # 비밀 정보
├── requirements.txt
├── src/
│   ├── main.py               # 메인 진입점
│   ├── initialization.py     # 시스템 초기화
│   ├── config/
│   │   ├── settings.py       # 설정 로더
│   │   └── logging_config.py
│   ├── core/
│   │   ├── generator.py      # 문제 생성
│   │   ├── jobs.py           # 생성 작업 실행
│   │   ├── ai_validator.py   # AI 검증
│   │   ├── topic_analyzer.py # 주제 분석
│   │   ├── pending_manager.py
│   │   ├── embeddings/
│   │   │   └── embedder.py
│   │   ├── vector_db/
│   │   │   └── qdrant_manager.py
│   │   └── llm/
│   │       ├── gms_client.py
│   │       ├── problem_analyzer.py
│   │       └── prompts/
│   ├── api/
│   │   ├── problem_api_client.py
│   │   ├── problem_creator.py
│   │   └── auth_manager.py
│   ├── models/
│   │   ├── enums.py
│   │   └── problem_models.py
│   └── utils/
└── pending_problems/          # API 실패 시 생성했던 문제 임시 저장
```

---

## 설정 가이드

### config.yaml 주요 설정

| 항목 | 설명 | 기본값 |
|------|------|--------|
| `problem_api.url` | Problem API 엔드포인트 | - |
| `gms.temperature` | LLM 창의성 | 1.0 |
| `gms.max_tokens` | 최대 토큰 수 | 10000 |
| `qdrant.similarity_threshold` | 중복 판단 기준 (0~1) | 0.85 |
| `problem_generation.code_review_count` | Code Review 생성 개수 | 1 |
| `problem_generation.intent_count` | Intent 생성 개수 | 1 |
| `problem_generation.rag_context_size` | 유사 문제 참조 개수 | 5 |
| `ai_validation.threshold` | 검증 통과 점수 (1~10) | 8.0 |

---