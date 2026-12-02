# SilentSpeak ISL Dataset Builder

This builder downloads the public Hemg/Indian_sign_language_dataset and converts real ISL images into SilentSpeak's 42-feature landmark format.

It produces:
`app/src/main/assets/isl_alphabet_numbers.json`

The Android app only recognizes alphabet/number classes when that JSON contains real landmark samples. The static catalog is only a list of class names and does not train the classifier.

Run `BUILD_ISL_DATASET.bat` from the project folder before building the Android app. Do not delete or replace the generated `isl_alphabet_numbers.json` with an empty file.

The source contains A-Z and digits 1-9. Digit 0 remains untrained from this source.

### Digit 0 / Number Mode
Official ISL reference material shows digit 0 with an O-shaped hand configuration. Because SilentSpeak uses a single-hand static 21-landmark representation, the letter O and digit 0 are geometrically indistinguishable from one frame. The recognition screen therefore provides a Letters/Numbers mode toggle; in Numbers mode, the O-shaped prediction is interpreted as digit 0. This avoids adding synthetic or duplicated training samples.
