#!/bin/bash

# 🛠 초기 설정
set +e
cd /workspace || exit 1

# 안전한 stdout/stderr 이중화
# - tee 프로세스 종료를 wait 처리
STDOUT_PIPE=$(mktemp -u)
STDERR_PIPE=$(mktemp -u)
mkfifo "$STDOUT_PIPE" "$STDERR_PIPE"

tee /proc/1/fd/1 <"$STDOUT_PIPE" &
TEE_OUT_PID=$!
tee /proc/1/fd/2 <"$STDERR_PIPE" >&2 &
TEE_ERR_PID=$!

exec >"$STDOUT_PIPE"
exec 2>"$STDERR_PIPE"

rm "$STDOUT_PIPE" "$STDERR_PIPE"

# 일반 로그 (stderr)
log() {
    echo "[$(date +'%Y-%m-%d %H:%M:%S')] $*" >&2
}

# stdin으로부터 tar 데이터를 읽어서 바로 풀기
tar -x -f -

# 1️. Gradle 프로젝트 경로 탐색
PROJECT_DIR=$(find . -maxdepth 3 -type f -name "build.gradle" -exec dirname {} \; | head -n 1)
if [ -z "$PROJECT_DIR" ]; then
  log "❌ build.gradle 파일을 찾을 수 없습니다."
  exit 1
fi

# 2️. 이스케이프 문자 정리
log "🔧 이스케이프 문자 정리"
find "$PROJECT_DIR" -type f \( -name "*.java" -o -name "*.gradle" -o -name "*.properties" -o -name "*.xml" -o -name "*.yml" -o -name "*.yaml" \) | while read -r file; do
  sed -i 's/\\n/\n/g' "$file" 2>/dev/null
  sed -i 's/\\t/    /g' "$file" 2>/dev/null
  sed -i 's/\\"/"/g' "$file" 2>/dev/null
  sed -i 's/\\\\/\\/g' "$file" 2>/dev/null
done

cd "$PROJECT_DIR" || exit 1

# 3️. Gradle Wrapper 생성 (캐시 활용)
if [ ! -f "../gradlew" ]; then
  log "Gradle wrapper 생성"
  gradle wrapper --no-daemon --gradle-version 8.5 >&2
else
  log "Gradle 캐싱"
fi

# 4️. 테스트 빌드 실행
log "🧪 테스트 실행"
chmod +x gradlew
sed -i '1s|/usr/bin/env sh|/usr/bin/env bash|' gradlew
./gradlew test --no-daemon --console=plain >&2
TEST_EXIT_CODE=$?

log "테스트 실행 종료: exit code: $TEST_EXIT_CODE"

# 5️. HTML 테스트 리포트 파싱
HTML_REPORT_DIR="build/reports/tests/test/classes"

total_passed=0
total_failed=0

if [ -d "$HTML_REPORT_DIR" ]; then

  for html in $(find "$HTML_REPORT_DIR" -type f -name "*.html" | sort); do
    awk '
      BEGIN { insideRow=0; col=0; passed=0; failed=0 }
      /<tr>/ { insideRow=1; col=0; delete fields; next }
      /<\/tr>/ {
        if (insideRow && length(fields[1]) > 0) {
          test = fields[1]; method = fields[2]; duration = fields[3]; result = fields[4]
          gsub(/<[^>]*>/,"",result)
          gsub(/^[ \t\r\n]+|[ \t\r\n]+$/,"",result)
          status = "🟢 PASSED"
          if (result ~ /^failed$/) { status = "🔴 FAILED"; failed++ } else { passed++ }
          printf "%s: %s (%s, %s)\n", status, test, method, duration
        }
        insideRow=0; next
      }
      insideRow && /<td/ {
        n = gsub(/<td[^>]*>|<\/td>/, "\n")
        split($0, parts, "\n")
        for (i in parts) {
          val = parts[i]
          gsub(/^[ \t]+|[ \t]+$/, "", val)
          if (val != "") {
            col++
            fields[col] = val
          }
        }
      }
      END {
        printf "%d %d\n", passed, failed > "/tmp/test_counts_'$$'"
      }
    ' "$html"

    # 누적 카운트 합산
    if [ -f /tmp/test_counts_$$ ]; then
      read p f < /tmp/test_counts_$$
      total_passed=$((total_passed + p))
      total_failed=$((total_failed + f))
      rm -f /tmp/test_counts_$$
    fi
  done

  echo ""
  echo "=============================="
  echo "PASSED_COUNT : $total_passed"
  echo "FAILED_COUNT : $total_failed"
  echo "=============================="
else
  log "⚠️  HTML 테스트 리포트 디렉터리가 존재하지 않습니다."
fi

log "✅ Test execution finished"

# 6️. 종료 코드 반환
exit $TEST_EXIT_CODE