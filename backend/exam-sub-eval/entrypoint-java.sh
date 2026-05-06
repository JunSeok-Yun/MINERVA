#!/bin/bash

set -e

# stdout/stderr 이중화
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


log() {
    echo "[$(date +'%Y-%m-%d %H:%M:%S')] $*" >&2
}

out() {
    # 실제 출력값만 stdout
    echo "$*"
}

# 클래스 이름 확인
if [ -z "$1" ]; then
    log "❌ 실행할 클래스 이름 필요"
    exit 1
fi
CLASS_NAME="$1"

# stdin으로 tar 수신 → 임시파일
TMP_TAR=$(mktemp /tmp/submission.XXXXXX.tar)
cat > "$TMP_TAR"
log "tar 저장 완료 ${TMP_TAR} ($(du -h "$TMP_TAR" | cut -f1))"

WORKDIR="/workspace/$(uuidgen)"
mkdir -p "$WORKDIR"
cd "$WORKDIR"

if ! tar -xf "$TMP_TAR"; then
    log "❌ tar 압축 해제 실패"
    rm -f "$TMP_TAR"
    exit 1
fi
rm -f "$TMP_TAR"

# Java 컴파일
find . -name "*.java" > sources.txt
if ! javac @sources.txt 2> >(while read -r line; do log "컴파일: $line"; done); then
    log "❌ 컴파일 실패"
    exit 1
fi

# Java 실행
INPUT_FILE="$WORKDIR/input.txt"
start_time=$(date +%s%3N 2>/dev/null || date +%s)

if [ -f "$INPUT_FILE" ]; then
    log "입력 파일 사용: $INPUT_FILE"
    # stdout: 실제 출력, stderr: 로그
    timeout 10s java -cp . "$CLASS_NAME" < "$INPUT_FILE" \
        2> >(while read -r line; do log "STDERR: $line"; done)
    exit_code=$?
else
    log "입력 파일 없음 — stdin 사용"
    timeout 10s java -cp . "$CLASS_NAME" \
        2> >(while read -r line; do log "STDERR: $line"; done)
    exit_code=$?
fi

end_time=$(date +%s%3N 2>/dev/null || date +%s)
execution_time=$((end_time - start_time))

if [ $exit_code -eq 124 ]; then
    log "⚠️ 실행 시간 초과 (10초)"
elif [ $exit_code -ne 0 ]; then
    log "❌ Java 실행 실패 (exit_code=$exit_code)"
else
    log "✅ 실행 완료 (${execution_time}ms)"
fi

# 실행 시간 stdout에도 출력 (옵션)
echo "EXECUTION_TIME_MS=${execution_time}"

exit $exit_code
