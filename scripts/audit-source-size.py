#!/usr/bin/env python3
"""Repeatable internal and third-party-reported source-size estimates.

Run from any directory. Optionally pass --base <git-ref> for checkpoint growth.
The internal estimate is ceil(Unicode source characters / 4), including
comments/whitespace. The review proxy reproduces a published third-party
counter; it is not an official RuneLite limit or a prediction of acceptance.
"""
import argparse
import importlib
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]
REPORTED_CHARS_PER_TOKEN = 3.6
REPORTED_CAP = 200_000


def summarize(sources):
    rows = [{'path': path, 'characters': len(text), 'lines': len(text.splitlines())}
            for path, text in sources]
    characters = sum(row['characters'] for row in rows)
    return {'files': len(rows), 'lines': sum(row['lines'] for row in rows),
            'characters': characters, 'estimated_tokens': (characters + 3) // 4,
            'largest': sorted(rows, key=lambda row: (-row['characters'], row['path']))[:5]}


def strip_comments_like_reported_counter(source):
    """Reproduce the other plugin's published regex counter, including its limitations."""
    source = re.sub(r'/\*.*?\*/', '', source, flags=re.S)
    source = re.sub(r'^\s*//.*$', '', source, flags=re.M)
    return re.sub(r'//.*$', '', source, flags=re.M)


def optional_o200k_counter(module_loader=importlib.import_module):
    try:
        tiktoken = module_loader('tiktoken')
    except ImportError as error:
        return {
            'counter': None,
            'status': 'unavailable',
            'reason': 'package_not_installed',
            'error_type': type(error).__name__,
        }
    try:
        encoding = tiktoken.get_encoding('o200k_base')
    except Exception as error:
        # Loading can fail independently of import, such as when the BPE cache is absent offline.
        return {
            'counter': None,
            'status': 'unavailable',
            'reason': 'encoding_unavailable',
            'error_type': type(error).__name__,
        }
    return {
        'counter': lambda text: len(encoding.encode(text)),
        'status': 'available',
        'reason': None,
        'error_type': None,
    }


def tokenizer_description(tokenizer):
    if tokenizer['status'] == 'available':
        return 'tiktoken o200k_base'
    if tokenizer['reason'] == 'package_not_installed':
        return 'unavailable: optional tiktoken package is not installed'
    return 'unavailable: tiktoken is installed but o200k_base encoding data could not be loaded'


def summarize_reported_proxy(sources, token_counter=None):
    rows = []
    for path, source in sources:
        stripped = strip_comments_like_reported_counter(source)
        row = {
            'path': path,
            'stripped_characters': len(stripped),
            # The reported counter rounds each file before summing.
            'estimated_tokens_char_3_6': round(len(stripped) / REPORTED_CHARS_PER_TOKEN),
        }
        if token_counter:
            row['tokens_o200k_base'] = token_counter(stripped)
        rows.append(row)
    result = {
        'files': len(rows),
        'stripped_characters': sum(row['stripped_characters'] for row in rows),
        'estimated_tokens_char_3_6': sum(row['estimated_tokens_char_3_6'] for row in rows),
        'tokens_o200k_base': (sum(row['tokens_o200k_base'] for row in rows)
                             if token_counter else None),
        'largest': sorted(rows, key=lambda row: (-row['estimated_tokens_char_3_6'],
                                                  row['path']))[:8],
    }
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base', help='Git revision to compare with the working tree')
    args = parser.parse_args()

    current_sources = [(str(path.relative_to(ROOT)), path.read_text(encoding='utf-8'))
                       for path in sorted((ROOT / 'src/main/java').rglob('*.java'))]
    current = summarize(current_sources)
    tokenizer = optional_o200k_counter()
    token_counter = tokenizer['counter']
    review_current = summarize_reported_proxy(current_sources, token_counter)
    report = {
        'estimate': 'ceil(Unicode characters / 4); all production Java',
        'current': current,
        'review_proxy': {
            'authority': 'third-party developer report; no official RuneLite numeric cap verified',
            'input': ('src/main/java/**/*.java; tests/resources excluded; comments removed by '
                      'the reported regex algorithm'),
            'reported_cap': REPORTED_CAP,
            'reported_fallback': 'sum(round(regex-stripped characters per file / 3.6))',
            'tokenizer': tokenizer_description(tokenizer),
            'tokenizer_status': tokenizer['status'],
            'tokenizer_unavailable_reason': tokenizer['reason'],
            'tokenizer_error_type': tokenizer['error_type'],
            'current': review_current,
        },
    }
    if args.base:
        revision = subprocess.check_output(['git', 'rev-parse', '--verify',
                                            args.base + '^{commit}'], cwd=ROOT,
                                           text=True).strip()
        paths = subprocess.check_output(['git', 'ls-tree', '-r', '--name-only', revision,
                                         '--', 'src/main/java'], cwd=ROOT,
                                        text=True).splitlines()
        base_sources = [(path, subprocess.check_output(['git', 'show', revision + ':' + path],
                         cwd=ROOT).decode('utf-8')) for path in paths if path.endswith('.java')]
        baseline = summarize(base_sources)
        review_baseline = summarize_reported_proxy(base_sources, token_counter)
        report['base'] = revision
        report['growth'] = {key: current[key] - baseline[key]
                            for key in ('files', 'lines', 'characters', 'estimated_tokens')}
        report['review_proxy']['base'] = review_baseline
        review_growth_keys = ('files', 'stripped_characters', 'estimated_tokens_char_3_6')
        report['review_proxy']['growth'] = {
            key: review_current[key] - review_baseline[key] for key in review_growth_keys
        }
        if token_counter:
            report['review_proxy']['growth']['tokens_o200k_base'] = (
                review_current['tokens_o200k_base'] - review_baseline['tokens_o200k_base'])
    report['internal_guardrail'] = (
        'architecture intervention' if current['estimated_tokens'] >= 150000
        else 'warning' if current['estimated_tokens'] >= 130000 else 'below warning')
    print(json.dumps(report, indent=2))


if __name__ == '__main__':
    main()
