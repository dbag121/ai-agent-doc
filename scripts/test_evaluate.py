import json
import re
import unittest
from pathlib import Path
from unittest.mock import patch

from scripts.evaluate import expected_patterns, run_purchase_request_e2e


ROOT = Path(__file__).resolve().parents[1]


class EvaluationTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = json.loads((ROOT / "evaluation" / "questions.json").read_text(encoding="utf-8"))

    def test_ppe_items_are_matched_independently(self):
        patterns = expected_patterns(self.cases[20])
        answer = "The worker must wear safety glasses, a hard hat, and a high-visibility vest."

        self.assertEqual(3, len(patterns))
        self.assertTrue(all(re.search(pattern, answer, re.IGNORECASE) for pattern in patterns))

    def test_absence_and_currency_variants_match(self):
        for case in self.cases[24:29]:
            pattern = expected_patterns(case)[0]
            for answer in (
                "The document does not mention this.",
                "The document does not contain this.",
                "The document does not specify this.",
                "There is no information about this.",
                "This information was not provided.",
            ):
                with self.subTest(question=case["question"], answer=answer):
                    self.assertRegex(answer, pattern)

        for case, answer in zip(
            self.cases[29:32],
            ("$15,000.00", "USD 1,250", "USD 312.50"),
        ):
            with self.subTest(question=case["question"], answer=answer):
                self.assertRegex(answer, expected_patterns(case)[0])

        self.assertRegex(
            "The rate is 125 USD per cubic metre.",
            expected_patterns(self.cases[33])[0],
        )

    def test_purchase_request_flow_checks_listed_pending_draft(self):
        calls = []

        def fake_request_json(url, payload=None, timeout=90):
            calls.append((url, payload, timeout))
            if payload is not None:
                return {"answer": "The draft is pending approval."}
            item = calls[0][1]["question"].split("'")[1]
            return [{"item": item, "status": "PENDING_APPROVAL"}]

        with patch(
            "scripts.evaluate.request_json",
            side_effect=fake_request_json,
        ) as request_json:
            passed, evaluated_item, details = run_purchase_request_e2e(
                "http://localhost:8080/", 30
            )

        self.assertTrue(passed)
        self.assertEqual("found 1 matching pending draft(s)", details)
        self.assertEqual(2, request_json.call_count)
        self.assertTrue(calls[0][1]["question"].startswith(
            "Create a purchase request draft"
        ))
        self.assertTrue(calls[1][0].endswith(
            "/api/erp/purchase-requests"
        ))
        self.assertEqual(evaluated_item, calls[0][1]["question"].split("'")[1])


if __name__ == "__main__":
    unittest.main()
