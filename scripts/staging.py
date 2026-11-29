import os
import shutil
import tempfile
from pathlib import Path


def stage_file(
    src: Path,
    dst: Path,
    *,
    staged_bytes: int,
    max_bytes: int,
    reserve_bytes: int = 16 * 1024 * 1024,
) -> int:
    """Stage one file; return its size for the caller's cumulative accounting."""
    size = src.stat().st_size
    if staged_bytes + size > max_bytes:
        raise ValueError(f"Staging cap exceeded by {src}")

    dst.parent.mkdir(parents=True, exist_ok=True)

    # Keep the temporary file on the destination filesystem so os.replace is atomic.
    with tempfile.TemporaryDirectory(prefix=".stage-", dir=dst.parent) as temp_dir:
        candidate = Path(temp_dir) / "staged-file"

        try:
            os.link(src, candidate)
        except (AttributeError, OSError):
            free_bytes = shutil.disk_usage(dst.parent).free
            if free_bytes < size + reserve_bytes:
                raise OSError(
                    f"Insufficient free space to copy {src}: "
                    f"need {size + reserve_bytes} bytes, have {free_bytes}"
                )
            shutil.copy2(src, candidate)

        os.replace(candidate, dst)

    return size
