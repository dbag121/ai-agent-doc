#!/usr/bin/env python3
"""Run the local answer endpoint against the synthetic contract fact set."""

import argparse
import json
import re
import sys
import urllib.error
import urllib.request
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--dataset", type=Path, default=ROOT / "evaluation" / "questions.json")
    parser.add_argument("--timeout", type=float, default=90)
    args = parser.parse_args()

    cases = json.loads(args.dataset.read_text(encoding="utf-8"))
    passed = 0
    for index, case in enumerate(cases, start=1):
        body = json.dumps({"question": case["question"]}).encode("utf-8")
        request = urllib.request.Request(
            args.base_url.rstrip("/") + "/api/ask",
            data=body,
            headers={"Content-Type": "application/json"},
            method="POST",
        )
        try:
            with urllib.request.urlopen(request, timeout=args.timeout) as response:
                answer = json.loads(response.read().decode("utf-8"))["answer"]
        except (urllib.error.URLError, TimeoutError, KeyError, json.JSONDecodeError) as error:
            print(f"ERROR: question {index}: {error}", file=sys.stderr)
            return 1

        matched = re.search(case["expected_regex"], answer, re.IGNORECASE | re.DOTALL) is not None
        passed += int(matched)
        verdict = "PASS" if matched else "FAIL"
        print(f"{verdict} {index:02d}: {case['question']}")
        if not matched:
            print(f"  expected pattern: {case['expected_regex']}")
            print(f"  answer: {answer}")

    accuracy = passed / len(cases) if cases else 0
    print(f"\nAccuracy: {passed}/{len(cases)} ({accuracy:.1%})")
    return 0 if passed == len(cases) else 1


if __name__ == "__main__":
    raise SystemExit(main())
