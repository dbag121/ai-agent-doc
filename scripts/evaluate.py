#!/usr/bin/env python3
"""Run the local answer endpoint against the synthetic contract fact set."""

import argparse
import json
import re
import sys
import urllib.error
import urllib.request
import uuid
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]


def request_json(url, payload=None, timeout=90):
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    headers = {"Content-Type": "application/json"} if payload is not None else {}
    request = urllib.request.Request(
        url,
        data=data,
        headers=headers,
        method="POST" if payload is not None else "GET",
    )
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return json.loads(response.read().decode("utf-8"))


def expected_patterns(case):
    if "expected_regexes" in case:
        return case["expected_regexes"]
    return [case["expected_regex"]]


def run_purchase_request_e2e(base_url, timeout):
    item = f"Evaluation rebar {uuid.uuid4().hex[:8]}"
    question = (
        f"Create a purchase request draft for 2 pieces of '{item}' "
        "at an estimated unit price of 15 USD. Do not approve it."
    )
    answer = request_json(
        base_url.rstrip("/") + "/api/ask",
        {"question": question},
        timeout,
    )["answer"]
    if not answer.strip():
        return False, item, "the assistant returned an empty answer"

    requests = request_json(
        base_url.rstrip("/") + "/api/erp/purchase-requests",
        timeout=timeout,
    )
    matching = [
        request
        for request in requests
        if request.get("item", "").casefold() == item.casefold()
        and request.get("status") == "PENDING_APPROVAL"
    ]
    return len(matching) == 1, item, f"found {len(matching)} matching pending draft(s)"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base-url", default="http://localhost:8080")
    parser.add_argument("--dataset", type=Path, default=ROOT / "evaluation" / "questions.json")
    parser.add_argument("--timeout", type=float, default=90)
    args = parser.parse_args()

    cases = json.loads(args.dataset.read_text(encoding="utf-8"))
    passed = 0
    for index, case in enumerate(cases, start=1):
        try:
            answer = request_json(
                args.base_url.rstrip("/") + "/api/ask",
                {"question": case["question"]},
                args.timeout,
            )["answer"]
        except (urllib.error.URLError, TimeoutError, KeyError, json.JSONDecodeError) as error:
            print(f"ERROR: question {index}: {error}", file=sys.stderr)
            return 1

        patterns = expected_patterns(case)
        unmatched = [
            pattern for pattern in patterns
            if re.search(pattern, answer, re.IGNORECASE | re.DOTALL) is None
        ]
        matched = not unmatched
        passed += int(matched)
        verdict = "PASS" if matched else "FAIL"
        print(f"{verdict} {index:02d}: {case['question']}")
        if not matched:
            print(f"  unmatched expected pattern(s): {', '.join(unmatched)}")
            print(f"  answer: {answer}")

    accuracy = passed / len(cases) if cases else 0
    print(f"\nAccuracy: {passed}/{len(cases)} ({accuracy:.1%})")
    try:
        e2e_passed, item, details = run_purchase_request_e2e(args.base_url, args.timeout)
    except (urllib.error.URLError, TimeoutError, KeyError, json.JSONDecodeError) as error:
        print(f"ERROR: purchase request E2E: {error}", file=sys.stderr)
        return 1

    print(f"{'PASS' if e2e_passed else 'FAIL'} purchase request E2E: {details} for {item}")
    return 0 if passed == len(cases) and e2e_passed else 1


if __name__ == "__main__":
    raise SystemExit(main())
