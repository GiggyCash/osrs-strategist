#!/usr/bin/env python3

import pathlib
import re
import unittest


ROOT = pathlib.Path(__file__).resolve().parents[2]
REGISTER = ROOT / "docs/RELEASE_READINESS_DEFECT_REGISTER.md"
ALLOWED_STATUSES = {
    "OWNER_GATED", "APPROVAL_GATED", "OPEN", "RESOLVED_LOCAL",
    "RESOLVED", "MONITORING",
}


class ReleaseDefectRegisterTest(unittest.TestCase):
    def setUp(self):
        self.text = REGISTER.read_text(encoding="utf-8")
        self.sections = re.findall(
            r"(?ms)^### (GC-[A-Z0-9-]+) — .*?\n(.*?)(?=^### |^## |\Z)",
            self.text)

    def test_entries_have_unique_ids_and_required_release_fields(self):
        self.assertGreaterEqual(len(self.sections), 8)
        ids = [entry_id for entry_id, _ in self.sections]
        self.assertEqual(len(ids), len(set(ids)))
        severities = set()
        statuses = set()
        for entry_id, body in self.sections:
            for label in ("Severity", "Status", "Evidence",
                          "Reproduction / verification", "Exit criteria",
                          "Owner action"):
                self.assertIn("- **%s:**" % label, body, entry_id)
            severity = re.search(r"- \*\*Severity:\*\* (P[0-2])", body)
            status = re.search(r"- \*\*Status:\*\* ([A-Z_]+)", body)
            self.assertIsNotNone(severity, entry_id)
            self.assertIsNotNone(status, entry_id)
            severities.add(severity.group(1))
            statuses.add(status.group(1))
            self.assertIn(status.group(1), ALLOWED_STATUSES, entry_id)
        self.assertEqual({"P0", "P1", "P2"}, severities)
        self.assertIn("OWNER_GATED", statuses)
        self.assertIn("APPROVAL_GATED", statuses)

    def test_local_markdown_evidence_links_resolve(self):
        links = re.findall(r"\[[^]]+\]\(([^)]+\.md)(?:#[^)]+)?\)", self.text)
        self.assertGreaterEqual(len(links), 10)
        for link in links:
            self.assertTrue((REGISTER.parent / link).is_file(), link)


if __name__ == "__main__":
    unittest.main()
