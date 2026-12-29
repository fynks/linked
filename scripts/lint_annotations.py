#!/usr/bin/env python3
"""Turn Android lint XML errors into GitHub Actions annotations."""

from pathlib import Path
import sys
import xml.etree.ElementTree as ET


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: lint_annotations.py LINT_XML")
    root = ET.parse(Path(sys.argv[1])).getroot()
    for issue in root.findall(".//issue"):
        if issue.get("severity") != "Error":
            continue
        location = issue.find("location")
        file_name = location.get("file", "") if location is not None else ""
        line = location.get("line", "") if location is not None else ""
        message = issue.findtext("message", default=issue.get("id", "Lint error"))
        message = " ".join(message.split()).replace("%", "%25").replace("\r", "")
        issue_id = issue.get("id", "lint").replace("%", "%25")
        print(f"::error file={file_name},line={line}::{issue_id}: {message}")


if __name__ == "__main__":
    main()
