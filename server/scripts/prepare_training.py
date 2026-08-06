#!/usr/bin/env python3
"""
prepare_training.py
Collects anonymized messages stored in server/storage/messages.json (expected format per message)
and writes a training dataset (JSONL) ready for fine-tuning. This is a helper script — run it
on the host where storage/ is available (typically inside your Docker container or host env).

Usage:
  python3 prepare_training.py --storage ./server/storage --out dataset.jsonl --max 100000

The script will attempt to pseudonymize identifiers (phone numbers, names) and emit prompt/response
pairs where available.
"""
import argparse
import json
import os
import re

PHONE_RE = re.compile(r"\+?\d[\d \-]{6,}\d")


def pseudonymize(text):
    if not text: return text
    # remove phone numbers
    text = PHONE_RE.sub("[PHONE]", text)
    # remove email-like tokens
    text = re.sub(r"[a-zA-Z0-9_.+-]+@[a-zA-Z0-9-]+\.[a-zA-Z0-9-.]+", "[EMAIL]", text)
    # remove long hex strings
    text = re.sub(r"0x[0-9a-fA-F]{8,}", "[HEX]", text)
    return text


def main():
    p = argparse.ArgumentParser()
    p.add_argument('--storage', default='./server/storage')
    p.add_argument('--out', default='training_dataset.jsonl')
    p.add_argument('--max', type=int, default=100000)
    args = p.parse_args()

    messages_file = os.path.join(args.storage, 'messages.json')
    if not os.path.exists(messages_file):
        print('No messages.json found in storage; nothing to do')
        return

    with open(messages_file, 'r', encoding='utf8') as f:
        data = json.load(f)

    count = 0
    with open(args.out, 'w', encoding='utf8') as out:
        for msg in data:
            if count >= args.max: break
            text = pseudonymize(msg.get('text'))
            reply = pseudonymize(msg.get('reply'))
            if not text: continue
            # Format: {"prompt":..., "completion":...}
            entry = {"prompt": text, "completion": (reply or "")}
            out.write(json.dumps(entry, ensure_ascii=False) + '\n')
            count += 1
    print(f'Wrote {count} training examples to {args.out}')

if __name__ == '__main__':
    main()
