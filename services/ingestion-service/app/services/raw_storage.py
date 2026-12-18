import hashlib
import json
import os
import tempfile

from pathlib import Path


class RawStorage:

    def __init__(self, directory: str):
        self.directory = Path(directory)
        self.directory.mkdir(
            parents=True,
            exist_ok=True,
        )

    def save(self, payload: dict) -> dict:

        content = json.dumps(
            payload,
            sort_keys=True,
            ensure_ascii=False,
            separators=(",", ":"),
        ).encode("utf-8")

        content_hash = hashlib.sha256(
            content
        ).hexdigest()

        target = self.directory / f"{content_hash}.json"

        created = False

        with tempfile.NamedTemporaryFile(
            dir=self.directory,
            delete=False,
        ) as temporary:

            temporary.write(content)
            temporary_path = Path(temporary.name)

        try:
            try:
                os.link(temporary_path, target)
                created = True
            except FileExistsError:
                pass
        finally:
            temporary_path.unlink(missing_ok=True)

        return {
            "content_hash": content_hash,
            "path": str(target),
            "created": created,
        }
