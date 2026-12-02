SilentSpeak Final Consolidated Build

Features included:
- CameraX + MediaPipe Hands
- 21 landmarks / 42 normalized features
- weighted KNN + temporal smoothing + confidence/margin filtering
- A-Z / 1-9 asset loading path (populate with the real generated asset from tools/BUILD_ISL_DATASET.bat if needed)
- static custom gesture recording (100 samples)
- moving custom/word sequence recording (3 seconds)
- sentence builder + TextToSpeech
- English / Hindi / Kannada / Telugu output language selection
- emergency contact + SOS SMS + location
- history, gesture library, community screen, settings
- 100 gesture-library catalog entries; only entries with real samples are trainable

Important: the library catalog is not 100 trained gestures. Empty catalog entries are labels/placeholders until real samples are collected. Do not claim 100 trained classes unless a real dataset has been imported and tested.

Open the folder containing settings.gradle.kts directly in Android Studio.
