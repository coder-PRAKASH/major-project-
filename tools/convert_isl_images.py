"""Convert static ISL A-Z/0-9 image folders into SilentSpeak's 42-feature JSON.

Usage:
  python convert_isl_images.py /path/to/dataset output.json --samples-per-class 100

Requires: mediapipe, opencv-python
"""
import argparse, json, os
from pathlib import Path
import cv2
import mediapipe as mp

LABELS = list("ABCDEFGHIJKLMNOPQRSTUVWXYZ") + list("0123456789")
IMAGE_EXTS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}

mp_hands = mp.solutions.hands

def extract42(hand_landmarks):
    pts = [(p.x, p.y) for p in hand_landmarks.landmark]
    wx, wy = pts[0]
    adjusted = [(x-wx, y-wy) for x,y in pts]
    max_val = max(max(abs(x), abs(y)) for x,y in adjusted) or 1.0
    out = []
    for x,y in adjusted:
        out.extend([x/max_val, y/max_val])
    return out

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("dataset")
    ap.add_argument("output")
    ap.add_argument("--samples-per-class", type=int, default=100)
    args = ap.parse_args()
    root = Path(args.dataset)
    result = []
    with mp_hands.Hands(static_image_mode=True, max_num_hands=1, min_detection_confidence=0.5) as hands:
        for label in LABELS:
            files = sorted(p for p in (root/label).glob("*") if p.suffix.lower() in IMAGE_EXTS)
            samples = []
            for path in files:
                img = cv2.imread(str(path))
                if img is None: continue
                rgb = cv2.cvtColor(img, cv2.COLOR_BGR2RGB)
                r = hands.process(rgb)
                if not r.multi_hand_landmarks: continue
                f = extract42(r.multi_hand_landmarks[0])
                if len(f) == 42: samples.append(f)
                if len(samples) >= args.samples_per_class: break
            result.append({"label": label, "source": "isl_import", "samples": samples, "usageCount": 0, "timestamp": 0})
            print(f"{label}: {len(samples)} samples")
    Path(args.output).write_text(json.dumps(result, separators=(",", ":")))

if __name__ == "__main__": main()
