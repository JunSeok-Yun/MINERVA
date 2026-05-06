"""Pending 문제 파일 관리."""

import json
import time
import uuid
from pathlib import Path
from typing import Any, Dict

from config.settings import settings
from models.enums import ProblemType
from utils.logger import get_logger
from utils.problem_helpers import extract_title

logger = get_logger(__name__)


class PendingManager:
    def __init__(self, pending_dir: Path | None = None):
        if pending_dir is None:
            # settings에서 경로 가져오기
            pending_path = Path(settings.pending_problems_dir)
            # 상대 경로인 경우 프로젝트 루트 기준으로 변환
            if not pending_path.is_absolute():
                self.pending_dir = Path(__file__).parent.parent.parent / pending_path
            else:
                self.pending_dir = pending_path
        else:
            self.pending_dir = pending_dir
        self.pending_dir.mkdir(exist_ok=True)

    def save_pending_problem(
        self, problem_type: ProblemType, problem_data: Dict[str, Any]
    ) -> str:
        timestamp = time.strftime("%Y%m%d_%H%M%S")
        unique_id = str(uuid.uuid4())[:8]
        filename = f"{problem_type.value}_{timestamp}_{unique_id}.json"
        filepath = self.pending_dir / filename

        save_data = {
            "problem_type": problem_type.value,
            "problem_data": problem_data,
            "created_at": time.time(),
            "title": extract_title(problem_data),
        }

        with open(filepath, "w", encoding="utf-8") as f:
            json.dump(save_data, f, ensure_ascii=False, indent=2)

        logger.info(
            f"Saved pending problem to file",
            extra={"filepath": str(filepath), "title": save_data["title"]},
        )

        return str(filepath)

    def delete_pending_problem(self, filepath: str) -> None:
        try:
            Path(filepath).unlink()
            logger.info(f"Deleted pending problem file", extra={"filepath": filepath})
        except Exception as e:
            logger.warning(
                f"Failed to delete pending file",
                extra={"filepath": filepath, "error": str(e)},
            )

    def get_pending_files(self) -> list[Path]:
        return list(self.pending_dir.glob("*.json"))

    def load_pending_problem(self, filepath: Path) -> Dict[str, Any]:
        with open(filepath, "r", encoding="utf-8") as f:
            return json.load(f)
