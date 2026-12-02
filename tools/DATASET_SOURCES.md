# SilentSpeak ISL Dataset Sources

SilentSpeak uses 42 values per sample: 21 MediaPipe hand landmarks with x/y coordinates, translated relative to landmark 0 and normalized by the maximum absolute coordinate. This matches the existing Android `FeatureExtractor`.

## Primary source used by v3

`Hemg/Indian_sign_language_dataset` on Hugging Face contains 42,745 images and 35 classes: A-Z plus digits 1-9. Its dataset metadata documents the class mapping. The builder downloads the parquet data and extracts MediaPipe landmarks locally.

## Why digit 0 is not filled automatically

The primary 35-class source does not contain digit 0. SilentSpeak does not fabricate 0 landmarks. A separate real 0 dataset or real 0 landmark samples are required before enabling that class.

## A-Z reference alternative

The RealSign dataset is an open-source ISL fingerspelling A-Z image dataset with 700 training images per class plus test/validation images.
