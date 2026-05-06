"use client";

import React, { useRef, useCallback, useEffect } from "react";
import Editor, { OnMount } from "@monaco-editor/react";
import type * as monaco from "monaco-editor";
import {
  createZoneWidgetHTML,
  attachZoneWidgetHandlers,
  isZoneWidgetButton,
  isZoneWidgetElement,
} from "./ZoneWidgetCreator";
import { Highlight } from "../shared/types";

interface CustomMonacoEditorProps {
  code: string;
  setCode: (code: string) => void;
  language: string;
  highlights: Highlight[];
  onAddHighlight: (highlight: Highlight) => void;
  onSelectHighlight: (highlight: Highlight | null) => void;
  selectedHighlight: Highlight | null;
  onUpdateHighlight: (id: string, updates: Partial<Highlight>) => void;
  onDeleteHighlight: (id: string) => void;
  readOnly?: boolean; // 읽기 전용 모드 (채점 페이지 등에서 사용)
}

export default function CustomMonacoEditor({
  code,
  setCode,
  language,
  highlights,
  onAddHighlight,
  onSelectHighlight,
  selectedHighlight,
  onUpdateHighlight,
  onDeleteHighlight,
  readOnly = false,
}: CustomMonacoEditorProps) {
  const editorRef = useRef<monaco.editor.IStandaloneCodeEditor | null>(null);
  const decorationsRef = useRef<string[]>([]);
  const zoneIdsRef = useRef<Map<string, string>>(new Map()); // 여러 Zone 관리를 위해 Map으로 변경
  const commentInputRef = useRef<HTMLTextAreaElement | null>(null);
  const currentHighlightIdRef = useRef<string | null>(null);
  const draftCommentRef = useRef<Map<string, string>>(new Map());

  // Zone DOM 노드 생성 (시험 모드 에디터 방식)
  const createZoneDomNode = useCallback(
    (highlight: Highlight, isReadOnlyZone: boolean): HTMLDivElement => {
      const domNode = document.createElement("div");
      domNode.style.backgroundColor = "#f6f8fa";
      domNode.style.padding = "12px 16px";
      domNode.style.borderLeft = "3px solid #3b82f6";
      domNode.style.marginTop = "4px";
      domNode.style.marginBottom = "4px";
      domNode.style.pointerEvents = "auto";
      domNode.style.userSelect = "text";
      domNode.style.position = "relative";
      domNode.style.zIndex = "10000";

      // 임시 저장된 내용이 있으면 우선 사용, 없으면 저장된 comment 사용
      const draftComment = draftCommentRef.current.get(highlight.id);
      const currentComment = draftComment !== undefined ? draftComment : (highlight.comment || "");

      // HTML 생성
      domNode.innerHTML = createZoneWidgetHTML(highlight, currentComment, isReadOnlyZone);

      // Zone 이벤트가 Monaco로 전파되지 않도록 방지
      const domNodeEventHandler = (e: Event) => {
        const target = e.target as HTMLElement;
        if (!isZoneWidgetButton(target)) {
          e.stopPropagation();
        }
      };

      domNode.addEventListener("mousedown", domNodeEventHandler, true);
      domNode.addEventListener("mouseup", domNodeEventHandler, true);
      domNode.addEventListener("click", domNodeEventHandler, true);
      domNode.addEventListener("dblclick", domNodeEventHandler, true);
      domNode.addEventListener("keydown", domNodeEventHandler, true);
      domNode.addEventListener("keyup", domNodeEventHandler, true);
      domNode.addEventListener("keypress", domNodeEventHandler, true);
      domNode.addEventListener("input", domNodeEventHandler, true);
      domNode.addEventListener("focus", domNodeEventHandler, true);
      domNode.addEventListener("blur", domNodeEventHandler, true);

      // 편집 가능 모드에서만 핸들러 연결
      if (!isReadOnlyZone) {
        const textareaElement = attachZoneWidgetHandlers(domNode, {
          onSave: (comment) => {
            onUpdateHighlight(highlight.id, { comment });
            draftCommentRef.current.delete(highlight.id);
            onSelectHighlight(null);
          },
          onCancel: () => {
            if (!highlight.comment || highlight.comment.trim() === "") {
              onDeleteHighlight(highlight.id);
            }
            draftCommentRef.current.delete(highlight.id);
            onSelectHighlight(null);
          },
          onDelete: () => {
            onDeleteHighlight(highlight.id);
            draftCommentRef.current.delete(highlight.id);
            onSelectHighlight(null);
          },
        });

        // textarea 참조를 ref에 저장
        if (textareaElement) {
          commentInputRef.current = textareaElement;
        }
      }

      return domNode;
    },
    [onUpdateHighlight, onDeleteHighlight, onSelectHighlight]
  );


  // View Zones 관리: 매번 모든 Zone을 제거하고 다시 생성 (시험 모드 에디터 방식)
  useEffect(() => {
    if (!readOnly && editorRef.current) {
      const editor = editorRef.current;

      editor.changeViewZones((accessor) => {
        // 1. 기존 모든 Zone 제거
        zoneIdsRef.current.forEach((zoneId) => {
          accessor.removeZone(zoneId);
        });
        zoneIdsRef.current.clear();

        // 2. 필요한 Zone들 다시 생성
        highlights.forEach((highlight) => {
          const hasComment = highlight.comment && highlight.comment.trim() !== "";
          const isSelected = highlight.id === selectedHighlight?.id;

          // 선택된 하이라이트: 편집 가능한 Zone 생성
          if (isSelected) {
            const domNode = createZoneDomNode(highlight, false);
            const zoneId = accessor.addZone({
              afterLineNumber: highlight.end.line,
              heightInPx: 180,
              domNode: domNode,
            });
            zoneIdsRef.current.set(highlight.id, zoneId);
            currentHighlightIdRef.current = highlight.id;
          }
          // 저장된 코멘트가 있지만 선택되지 않은 하이라이트: readOnly Zone 생성
          else if (hasComment) {
            const domNode = createZoneDomNode(highlight, true);
            const zoneId = accessor.addZone({
              afterLineNumber: highlight.end.line,
              heightInPx: 120,
              domNode: domNode,
            });
            zoneIdsRef.current.set(highlight.id, zoneId);
          }
        });

        // 선택된 하이라이트가 없으면 currentHighlightIdRef 초기화
        if (!selectedHighlight) {
          currentHighlightIdRef.current = null;
        }
      });

      // 편집 모드에서 스크롤
      if (selectedHighlight) {
        setTimeout(() => {
          editor.revealLineInCenter(selectedHighlight.end.line + 1);
        }, 100);
      }
    }
  }, [readOnly, highlights, selectedHighlight]);

  // Decorations 업데이트
  const updateDecorations = useCallback(() => {
    if (!editorRef.current) return;

    const monacoInstance = (window as any).monaco;
    if (!monacoInstance) return;

    const editor = editorRef.current;
    const newDecorations: monaco.editor.IModelDeltaDecoration[] = [];

    // 하이라이트 영역 표시
    highlights.forEach((hl) => {
      const hasComment = hl.comment && hl.comment.trim() !== "";
      const className = hasComment
        ? "highlighted-code-line-with-comments cursor-pointer"
        : "highlighted-code-line cursor-pointer";

      newDecorations.push({
        range: new monacoInstance.Range(hl.start.line, 1, hl.end.line, 1),
        options: {
          isWholeLine: true,
          className: className,
        },
      });
    });

    decorationsRef.current = editor.deltaDecorations(
      decorationsRef.current,
      newDecorations
    );
  }, [highlights]);

  // 특정 라인이 포함된 하이라이트 찾기
  const findHighlightByLine = useCallback(
    (lineNumber: number) => {
      return highlights.find(
        (hl) => lineNumber >= hl.start.line && lineNumber <= hl.end.line
      );
    },
    [highlights]
  );

  // Monaco Editor 마운트
  const handleEditorDidMount: OnMount = useCallback(
    (editor, monacoInstance) => {
      editorRef.current = editor;

      // Zone 영역의 마우스 이벤트를 Monaco가 가로채지 못하도록 차단
      const editorDomNode = editor.getDomNode();
      if (editorDomNode) {
        const preventMonacoMouseEvent = (e: MouseEvent) => {
          const target = e.target as HTMLElement;
          if (isZoneWidgetButton(target)) return;
          if (isZoneWidgetElement(target)) {
            e.stopImmediatePropagation();
          }
        };

        editorDomNode.addEventListener("mousedown", preventMonacoMouseEvent, true);
        editorDomNode.addEventListener("mouseup", preventMonacoMouseEvent, true);
        editorDomNode.addEventListener("click", preventMonacoMouseEvent, true);
      }

      // 하이라이트 클릭 이벤트
      editor.onMouseDown((e) => {
        if (e.target.position) {
          const lineNumber = e.target.position.lineNumber;
          const highlight = findHighlightByLine(lineNumber);
          if (highlight) {
            // 하이라이트 클릭: Zone 열기
            onSelectHighlight(highlight);
          } else if (selectedHighlight) {
            // 하이라이트가 아닌 곳 클릭 + Zone이 열려있으면: Zone 닫기
            onSelectHighlight(null);
          }
        }
      });

      // 드래그 하이라이팅 기능
      const highlightWidgetRef = {
        current: null as monaco.editor.IOverlayWidget | null,
      };
      const selectionRef = {
        current: null as monaco.Selection | null,
      };

      editor.onDidChangeCursorSelection((e) => {
        // readOnly 모드에서는 드래그 시 정답 코멘트 버튼을 표시하지 않음
        if (readOnly) return;

        const selection = e.selection;
        // 선택된 영역이 있으면 하이라이트 버튼 표시 (한 줄도 가능)
        if (!selection.isEmpty()) {
          selectionRef.current = selection;
          if (highlightWidgetRef.current)
            editor.removeOverlayWidget(highlightWidgetRef.current);

          const widgetNode = document.createElement("div");
          const button = document.createElement("button");
          button.textContent = "✍️ 정답 코멘트 달기";
          Object.assign(button.style, {
            backgroundColor: "#3b82f6",
            color: "white",
            border: "none",
            borderRadius: "6px",
            padding: "6px 16px",
            cursor: "pointer",
            fontSize: "13px",
            fontWeight: "500",
            boxShadow: "0 2px 8px rgba(59, 130, 246, 0.3)",
            marginTop: "32px",
            marginRight: "10px",
          });
          button.onmouseover = () => {
            button.style.backgroundColor = "#2563eb";
          };
          button.onmouseout = () => {
            button.style.backgroundColor = "#3b82f6";
          };
          button.onclick = () => {
            if (selectionRef.current) {
              const newHighlight: Highlight = {
                id: `hl-${Date.now()}`,
                start: {
                  line: selectionRef.current.startLineNumber,
                  column: selectionRef.current.startColumn,
                },
                end: {
                  line: selectionRef.current.endLineNumber,
                  column: selectionRef.current.endColumn,
                },
                comment: "",
              };
              onAddHighlight(newHighlight);
              // 새 하이라이트 선택하여 Zone 생성
              setTimeout(() => {
                onSelectHighlight(newHighlight);
              }, 100);

              // 위젯 제거
              if (highlightWidgetRef.current) {
                editor.removeOverlayWidget(highlightWidgetRef.current);
                highlightWidgetRef.current = null;
              }
            }
          };
          widgetNode.appendChild(button);

          highlightWidgetRef.current = {
            getId: () => "h-widget",
            getDomNode: () => widgetNode,
            getPosition: () => ({
              preference:
                monacoInstance.editor.OverlayWidgetPositionPreference
                  .TOP_RIGHT_CORNER,
            }),
          };
          editor.addOverlayWidget(highlightWidgetRef.current);
        } else {
          if (highlightWidgetRef.current) {
            editor.removeOverlayWidget(highlightWidgetRef.current);
            highlightWidgetRef.current = null;
          }
        }
      });

      updateDecorations();

      // readOnly 모드일 때 모든 코멘트를 Zone으로 표시
      if (readOnly) {
        setTimeout(() => {
          editor.changeViewZones((accessor) => {
            highlights.forEach((highlight) => {
              if (highlight.comment && highlight.comment.trim() !== "") {
                const domNode = createZoneDomNode(highlight, true);
                const zoneId = accessor.addZone({
                  afterLineNumber: highlight.end.line,
                  heightInPx: 120,
                  domNode: domNode,
                });
                zoneIdsRef.current.set(highlight.id, zoneId);
              }
            });
          });
        }, 100);
      }
    },
    [
      readOnly,
      highlights,
      createZoneDomNode,
      findHighlightByLine,
      updateDecorations,
      onAddHighlight,
      onSelectHighlight,
      selectedHighlight,
    ]
  );

  // Decorations 업데이트 (의존성 변경 시)
  useEffect(() => {
    updateDecorations();
  }, [highlights, code, updateDecorations]);

  return (
    <div className="border rounded-lg overflow-hidden">
      <Editor
        height="600px"
        language={language}
        value={code}
        onChange={(value) => !readOnly && setCode(value || "")}
        onMount={handleEditorDidMount}
        theme="vs-dark"
        options={{
          minimap: { enabled: false },
          fontSize: 14,
          lineNumbers: "on",
          glyphMargin: false,
          folding: true,
          lineDecorationsWidth: 10,
          lineNumbersMinChars: 3,
          readOnly: readOnly,
          scrollBeyondLastLine: false, // 내용 끝 이후 스크롤 방지
          padding: { top: 10, bottom: 10 },
        }}
      />

      {/* CSS for highlights */}
      <style jsx global>{`
        .highlighted-code-line {
          background-color: rgba(255, 193, 7, 0.15);
          border-left: 3px solid #ffc107;
        }
        .highlighted-code-line-with-comments {
          background-color: rgba(34, 197, 94, 0.15);
          border-left: 3px solid #22c55e;
        }
      `}</style>
    </div>
  );
}
