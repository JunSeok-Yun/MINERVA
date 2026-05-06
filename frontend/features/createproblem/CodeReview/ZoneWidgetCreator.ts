import { Highlight } from "../shared/types";

export interface ZoneWidgetCallbacks {
  onSave: (comment: string) => void;
  onCancel: () => void;
  onDelete: () => void;
}

export function createZoneWidgetHTML(highlight: Highlight, currentComment: string, readOnly: boolean = false): string {
  // 읽기 전용 모드일 때는 간단한 코멘트 표시만
  if (readOnly) {
    return `
      <div style="display: flex; flex-direction: column; gap: 8px; pointer-events: auto; position: relative; z-index: 10001;">
        <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 4px;">
          <span style="font-size: 13px; font-weight: 600; color: #1f2937;">
            📝 리뷰 코멘트 (Line ${highlight.start.line}-${highlight.end.line})
          </span>
        </div>
        <div
          style="
            width: 100%;
            min-height: 60px;
            padding: 8px 12px;
            border: 1px solid #d1d5db;
            border-radius: 6px;
            font-size: 13px;
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
            background: #f9fafb;
            color: #374151;
            line-height: 1.5;
            white-space: pre-wrap;
            word-wrap: break-word;
          "
        >${currentComment || '코멘트가 없습니다.'}</div>
      </div>
    `;
  }

  // 편집 가능 모드
  return `
    <div style="display: flex; flex-direction: column; gap: 8px; pointer-events: auto; position: relative; z-index: 10001;">
      <div style="display: flex; align-items: center; justify-content: space-between; margin-bottom: 4px;">
        <span style="font-size: 13px; font-weight: 600; color: #1f2937;">
          ✍️ 정답 코멘트 (Line ${highlight.start.line}-${highlight.end.line})
        </span>
      </div>
      <textarea
        id="zone-comment-input"
        tabindex="0"
        spellcheck="true"
        placeholder="이 코드 영역에 대한 정답 설명을 입력하세요..."
        style="
          width: 100%;
          min-height: 80px;
          padding: 8px 12px;
          border: 1px solid #d1d5db;
          border-radius: 6px;
          font-size: 13px;
          font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
          resize: vertical;
          outline: none;
          background: white;
          pointer-events: auto;
          user-select: text;
          cursor: text;
          position: relative;
          z-index: 10002;
        "
      >${currentComment}</textarea>
      <div style="display: flex; justify-content: space-between; align-items: center; pointer-events: auto; position: relative; z-index: 10003;">
        <button
          id="zone-delete-btn"
          style="
            padding: 6px 12px;
            background: #fee;
            color: #dc2626;
            border: 1px solid #fca5a5;
            border-radius: 6px;
            font-size: 13px;
            cursor: pointer;
            font-weight: 500;
            pointer-events: auto;
            position: relative;
            z-index: 10004;
          "
        >
          삭제
        </button>
        <div style="display: flex; gap: 8px; pointer-events: auto;">
          <button
            id="zone-cancel-btn"
            style="
              padding: 6px 16px;
              background: #f3f4f6;
              color: #374151;
              border: 1px solid #d1d5db;
              border-radius: 6px;
              font-size: 13px;
              cursor: pointer;
              font-weight: 500;
              pointer-events: auto;
              position: relative;
              z-index: 10004;
            "
          >
            취소
          </button>
          <button
            id="zone-save-btn"
            style="
              padding: 6px 16px;
              background: #3b82f6;
              color: white;
              border: none;
              border-radius: 6px;
              font-size: 13px;
              cursor: pointer;
              font-weight: 500;
              pointer-events: auto;
              position: relative;
              z-index: 10004;
            "
          >
            저장
          </button>
        </div>
      </div>
    </div>
  `;
}

export function attachZoneWidgetHandlers(
  domNode: HTMLElement,
  callbacks: ZoneWidgetCallbacks
): HTMLTextAreaElement | null {
  const textarea = domNode.querySelector("#zone-comment-input") as HTMLTextAreaElement;
  const saveBtn = domNode.querySelector("#zone-save-btn") as HTMLButtonElement;
  const cancelBtn = domNode.querySelector("#zone-cancel-btn") as HTMLButtonElement;
  const deleteBtn = domNode.querySelector("#zone-delete-btn") as HTMLButtonElement;

  if (!textarea || !saveBtn || !cancelBtn || !deleteBtn) return null;

  // Textarea 이벤트 보호
  textarea.addEventListener("mousedown", (e) => e.stopPropagation(), true);
  textarea.addEventListener("click", (e) => e.stopPropagation(), true);
  textarea.addEventListener("keydown", (e) => e.stopPropagation(), true);
  textarea.addEventListener("keyup", (e) => e.stopPropagation(), true);
  textarea.addEventListener("keypress", (e) => e.stopPropagation(), true);
  textarea.addEventListener("input", (e) => e.stopPropagation(), true);

  // 키보드 단축키
  textarea.addEventListener("keydown", (e) => {
    if (e.key === "Enter" && e.ctrlKey) {
      e.preventDefault();
      e.stopPropagation();
      saveBtn?.click();
    } else if (e.key === "Escape") {
      e.preventDefault();
      e.stopPropagation();
      cancelBtn?.click();
    }
  });

  // 저장 버튼
  saveBtn.addEventListener(
    "click",
    (e) => {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      const value = textarea.value || "";
      if (!value.trim()) {
        alert("정답 코멘트를 입력해주세요!");
        textarea.focus();
        return;
      }
      callbacks.onSave(value.trim());
    },
    true
  );

  // 취소 버튼
  cancelBtn.addEventListener(
    "click",
    (e) => {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      callbacks.onCancel();
    },
    true
  );

  // 삭제 버튼
  deleteBtn.addEventListener(
    "click",
    (e) => {
      e.preventDefault();
      e.stopPropagation();
      e.stopImmediatePropagation();
      if (confirm("이 하이라이트를 삭제하시겠습니까?")) {
        callbacks.onDelete();
      }
    },
    true
  );

  // Hover 효과
  saveBtn.addEventListener("mouseenter", () => {
    saveBtn.style.background = "#2563eb";
  });
  saveBtn.addEventListener("mouseleave", () => {
    saveBtn.style.background = "#3b82f6";
  });

  cancelBtn.addEventListener("mouseenter", () => {
    cancelBtn.style.background = "#e5e7eb";
  });
  cancelBtn.addEventListener("mouseleave", () => {
    cancelBtn.style.background = "#f3f4f6";
  });

  deleteBtn.addEventListener("mouseenter", () => {
    deleteBtn.style.background = "#fdd";
  });
  deleteBtn.addEventListener("mouseleave", () => {
    deleteBtn.style.background = "#fee";
  });

  return textarea;
}

export function isZoneWidgetButton(target: HTMLElement): boolean {
  return (
    target.id === "zone-save-btn" ||
    target.id === "zone-cancel-btn" ||
    target.id === "zone-delete-btn" ||
    !!target.closest("#zone-save-btn") ||
    !!target.closest("#zone-cancel-btn") ||
    !!target.closest("#zone-delete-btn")
  );
}

export function isZoneWidgetElement(target: HTMLElement): boolean {
  return (
    !!target.closest("#zone-comment-input") || target.id === "zone-comment-input"
  );
}
