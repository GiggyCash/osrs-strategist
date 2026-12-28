import importlib.util
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / "scripts" / "audit-source-size.py"
SPEC = importlib.util.spec_from_file_location("source_size_audit", SCRIPT)
AUDIT = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(AUDIT)


class SourceSizeAuditTest(unittest.TestCase):
    def test_optional_tokenizer_distinguishes_missing_package(self):
        def missing(_name):
            raise ModuleNotFoundError("No module named 'tiktoken'")

        tokenizer = AUDIT.optional_o200k_counter(missing)

        self.assertIsNone(tokenizer["counter"])
        self.assertEqual("unavailable", tokenizer["status"])
        self.assertEqual("package_not_installed", tokenizer["reason"])
        self.assertEqual("ModuleNotFoundError", tokenizer["error_type"])
        self.assertIn("not installed", AUDIT.tokenizer_description(tokenizer))

    def test_optional_tokenizer_distinguishes_unavailable_encoding_data(self):
        class InstalledTokenizer:
            @staticmethod
            def get_encoding(_name):
                raise OSError("offline cache miss")

        tokenizer = AUDIT.optional_o200k_counter(lambda _name: InstalledTokenizer)

        self.assertIsNone(tokenizer["counter"])
        self.assertEqual("unavailable", tokenizer["status"])
        self.assertEqual("encoding_unavailable", tokenizer["reason"])
        self.assertEqual("OSError", tokenizer["error_type"])
        self.assertIn("encoding data", AUDIT.tokenizer_description(tokenizer))

    def test_optional_tokenizer_exposes_exact_counter_when_encoding_loads(self):
        class Encoding:
            @staticmethod
            def encode(text):
                return text.split()

        class InstalledTokenizer:
            @staticmethod
            def get_encoding(name):
                self.assertEqual("o200k_base", name)
                return Encoding()

        tokenizer = AUDIT.optional_o200k_counter(lambda _name: InstalledTokenizer)

        self.assertEqual("available", tokenizer["status"])
        self.assertIsNone(tokenizer["reason"])
        self.assertIsNone(tokenizer["error_type"])
        self.assertEqual(3, tokenizer["counter"]("three exact tokens"))
        self.assertEqual("tiktoken o200k_base", AUDIT.tokenizer_description(tokenizer))

    def test_reported_proxy_reproduces_published_regex_and_per_file_rounding(self):
        sources = [
            ("A.java", 'class A { String url = "https://example.test/x"; } // tail\n'),
            ("B.java", "/** block */\nclass B {\n  // line\n  int value;\n}\n"),
        ]

        report = AUDIT.summarize_reported_proxy(sources)

        stripped = [AUDIT.strip_comments_like_reported_counter(text)
                    for _, text in sources]
        self.assertEqual(sum(map(len, stripped)), report["stripped_characters"])
        self.assertEqual(
            sum(round(len(text) / AUDIT.REPORTED_CHARS_PER_TOKEN) for text in stripped),
            report["estimated_tokens_char_3_6"],
        )
        self.assertIsNone(report["tokens_o200k_base"])
        # This deliberately documents the reported regex's URL-string undercount.
        self.assertNotIn("example.test", stripped[0])

    def test_optional_tokenizer_count_is_separate_from_fallback_estimate(self):
        report = AUDIT.summarize_reported_proxy(
            [("A.java", "class A { int value; }")],
            token_counter=lambda text: len(text.split()),
        )

        self.assertEqual(6, report["tokens_o200k_base"])
        self.assertGreater(report["estimated_tokens_char_3_6"], 0)


if __name__ == "__main__":
    unittest.main()
