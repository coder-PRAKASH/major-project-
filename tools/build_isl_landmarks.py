#!/usr/bin/env python3
"""
Build SilentSpeak's 42-feature ISL landmark asset from a real public ISL image dataset.

Source: Hemg/Indian_sign_language_dataset on Hugging Face.
It contains 42,745 images across 35 classes: A-Z and digits 1-9.
The script runs MediaPipe Hands on the images and keeps up to 100 valid
one-hand samples per class, using SilentSpeak's exact 42-value normalization.

Digit 0 is intentionally left untrained because this source has no 0 class.
No synthetic landmark samples are generated.
"""
from __future__ import annotations
import argparse, json, os, urllib.request
from pathlib import Path
from collections import defaultdict

DATASET_URL = "https://huggingface.co/datasets/Hemg/Indian_sign_language_dataset/resolve/main/data/train-00000-of-00001-a1731e778755d263.parquet?download=true"
DATASET_FILE = Path("tools") / "isl_35class.parquet"
MODEL_URL = "https://storage.googleapis.com/mediapipe-models/hand_landmarker/hand_landmarker/float16/1/hand_landmarker.task"
MODEL_FILE = Path("tools") / "hand_landmarker.task"
LABELS = list("ABCDEFGHIJKLMNOPQRSTUVWXYZ") + list("0123456789")
TRAINED_LABELS = list("ABCDEFGHIJKLMNOPQRSTUVWXYZ") + list("123456789")


def download(url: str, path: Path):
    path.parent.mkdir(parents=True, exist_ok=True)
    print(f"Downloading real ISL image dataset (~292 MB)...")
    req = urllib.request.Request(url, headers={"User-Agent": "SilentSpeak-ISL-Builder/2.0"})
    with urllib.request.urlopen(req, timeout=600) as r, open(path, "wb") as f:
        total = int(r.headers.get("Content-Length") or 0)
        done = 0
        while True:
            chunk = r.read(1024 * 1024)
            if not chunk:
                break
            f.write(chunk)
            done += len(chunk)
            if total:
                print(f"  {done/1024/1024:.1f} / {total/1024/1024:.1f} MB", end="\r")
            else:
                print(f"  {done/1024/1024:.1f} MB", end="\r")
    print("\nDataset download complete.")


def download_model(path: Path):
    path.parent.mkdir(parents=True, exist_ok=True)
    print("Downloading MediaPipe Hand Landmarker model (~8 MB)...")
    req = urllib.request.Request(MODEL_URL, headers={"User-Agent": "SilentSpeak-ISL-Builder/4.0"})
    with urllib.request.urlopen(req, timeout=300) as r, open(path, "wb") as f:
        total = int(r.headers.get("Content-Length") or 0)
        done = 0
        while True:
            chunk = r.read(1024 * 1024)
            if not chunk:
                break
            f.write(chunk)
            done += len(chunk)
            if total:
                print(f"  {done/1024/1024:.1f} / {total/1024/1024:.1f} MB", end="\r")
    print("\nHand Landmarker model ready.")


def extract42(hand_landmarks):
    # MediaPipe Tasks API returns a plain list of NormalizedLandmark objects.
    # Older MediaPipe APIs exposed a .landmark field. Support both forms.
    if hasattr(hand_landmarks, "landmark"):
        landmarks = hand_landmarks.landmark
    else:
        landmarks = hand_landmarks
    pts = [(p.x, p.y) for p in landmarks]
    if len(pts) != 21:
        return []
    wx, wy = pts[0]
    adjusted = [(x - wx, y - wy) for x, y in pts]
    max_val = max(max(abs(x), abs(y)) for x, y in adjusted) or 1.0
    out = []
    for x, y in adjusted:
        out.extend([x / max_val, y / max_val])
    return out


def image_bytes_from_scalar(value):
    # Hugging Face Image parquet feature is normally a struct with bytes/path.
    try:
        d = value.as_py()
    except AttributeError:
        d = value
    if isinstance(d, dict):
        if d.get("bytes"):
            return d["bytes"]
        path = d.get("path")
        if path and os.path.exists(path):
            return Path(path).read_bytes()
    if isinstance(d, (bytes, bytearray)):
        return bytes(d)
    return None


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--samples-per-class", type=int, default=100)
    ap.add_argument("--output", default="app/src/main/assets/isl_alphabet_numbers.json")
    args = ap.parse_args()

    try:
        import pyarrow.parquet as pq
        import cv2
        import numpy as np
        import mediapipe as mp
    except ImportError as e:
        print(f"Missing dependency: {e}")
        print("Install with: py -3 -m pip install pyarrow opencv-python mediapipe numpy")
        return 1

    if not DATASET_FILE.exists():
        download(DATASET_URL, DATASET_FILE)

    print("Reading the real ISL dataset and extracting MediaPipe landmarks...")
    counts = defaultdict(int)
    result_map = {label: [] for label in LABELS}

    # MediaPipe 1.x uses the Tasks API; mp.solutions is no longer available.
    if not MODEL_FILE.exists():
        download_model(MODEL_FILE)

    BaseOptions = mp.tasks.BaseOptions
    HandLandmarker = mp.tasks.vision.HandLandmarker
    HandLandmarkerOptions = mp.tasks.vision.HandLandmarkerOptions
    RunningMode = mp.tasks.vision.RunningMode
    parquet = pq.ParquetFile(DATASET_FILE)

    # Label mapping from the dataset README: 0..8 = digits 1..9, 9..34 = A..Z.
    label_map = {i: str(i + 1) for i in range(9)}
    label_map.update({9 + i: chr(ord('A') + i) for i in range(26)})

    options = HandLandmarkerOptions(
        base_options=BaseOptions(model_asset_path=str(MODEL_FILE.resolve())),
        running_mode=RunningMode.IMAGE,
        num_hands=1,
        min_hand_detection_confidence=0.5,
        min_hand_presence_confidence=0.5,
        min_tracking_confidence=0.5,
    )

    with HandLandmarker.create_from_options(options) as hands:
        for batch in parquet.iter_batches(batch_size=256, columns=["image", "label"]):
            images = batch.column("image")
            labels = batch.column("label")
            for i in range(batch.num_rows):
                numeric_label = labels[i].as_py()
                label = label_map.get(int(numeric_label))
                if label not in TRAINED_LABELS or counts[label] >= args.samples_per_class:
                    continue
                raw = image_bytes_from_scalar(images[i])
                if not raw:
                    continue
                arr = np.frombuffer(raw, dtype=np.uint8)
                img = cv2.imdecode(arr, cv2.IMREAD_COLOR)
                if img is None:
                    continue
                rgb = cv2.cvtColor(img, cv2.COLOR_BGR2RGB)
                mp_image = mp.Image(image_format=mp.ImageFormat.SRGB, data=rgb)
                r = hands.detect(mp_image)
                if not r.hand_landmarks:
                    continue
                features = extract42(r.hand_landmarks[0])
                if len(features) != 42:
                    continue
                result_map[label].append(features)
                counts[label] += 1
            if all(counts[x] >= args.samples_per_class for x in TRAINED_LABELS):
                break
            print("Progress: " + ", ".join(f"{x}={counts[x]}" for x in TRAINED_LABELS if counts[x]), end="\r")

    result = []
    for label in LABELS:
        samples = result_map[label]
        result.append({
            "label": label,
            "source": "isl_huggingface_mediapipe",
            "samples": samples,
            "usageCount": 0,
            "timestamp": 0
        })
        print(f"{label}: {len(samples)} samples")

    out = Path(args.output)
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(result, separators=(",", ":")), encoding="utf-8")

    missing = [x for x in TRAINED_LABELS if not result_map[x]]
    print(f"\nWrote {sum(bool(x['samples']) for x in result)} trained classes to {out}")
    if missing:
        print("ERROR: The following required A-Z/1-9 classes have no detected samples: " + ", ".join(missing))
        print("The asset was not considered valid. Fix the dataset/dependencies and run the builder again.")
        return 2
    print("Digit 0 is intentionally untrained because the source dataset has no 0 class.")
    print("Existing SilentSpeak gestures remain in isl_default_gestures.json.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
