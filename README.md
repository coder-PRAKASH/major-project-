
# SilentSpeak — AI-Powered Sign Language Recognition

![Platform](https://img.shields.io/badge/Platform-Android-green)
![Language](https://img.shields.io/badge/Language-Kotlin-purple)
![Machine Learning](https://img.shields.io/badge/ML-KNN-orange)
![MediaPipe](https://img.shields.io/badge/AI-MediaPipe-blue)
![SDK](https://img.shields.io/badge/Android-API%2026%2B-brightgreen)

## 📌 Project Overview

SilentSpeak is an AI-powered Android application designed to bridge the communication gap between sign language users and individuals who do not understand sign language.

The application uses computer vision, machine learning and real-time hand gesture recognition to convert supported gestures into readable text and speech.

SilentSpeak focuses on Indian Sign Language (ISL), personalized gesture recognition, multilingual communication and emergency assistance, promoting accessibility and inclusive communication.

## 🎯 Project Objectives

- Reduce communication barriers for sign language users.
- Recognize supported hand gestures in real time.
- Convert recognized gestures into text and speech.
- Support personalized static and moving gestures.
- Enable multilingual communication.
- Provide emergency assistance through SOS functionality.
- Develop an accessible and user-friendly mobile application.

## ✨ Key Features

| Feature | Description |
|---|---|
| Real-Time Gesture Recognition | Recognizes hand gestures using the smartphone camera. |
| ISL Alphabet Recognition | Supports the A–Z alphabet recognition pipeline. |
| Number Recognition | Recognizes supported numerical gestures. |
| Custom Gesture Recording | Allows users to record personalized static gestures. |
| Dynamic Gesture Recognition | Supports personalized moving gesture sequences. |
| Text-to-Speech | Converts recognized text into audible speech. |
| Sentence Builder | Combines recognized gestures to form text and sentences. |
| Multilingual Support | Supports English, Hindi, Kannada and Telugu language selection. |
| Emergency SOS | Sends emergency SMS with location, subject to device permissions. |
| Gesture Library | Provides a vocabulary catalog containing 100 entries. |
| Recognition History | Stores previous recognition outputs. |
| Community Interface | Provides a dedicated community screen. |

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Android application development |
| XML | User interface design |
| Android Studio | Development environment |
| CameraX | Real-time camera processing |
| MediaPipe | Hand detection and landmark extraction |
| Weighted KNN | Static gesture classification |
| Sequence Recognition | Dynamic gesture recognition |
| Android TextToSpeech | Speech synthesis |
| Python | Dataset preparation and preprocessing |
| JSON | Gesture data storage |
| Gson | JSON processing |
| Gradle | Build automation |
| Git & GitHub | Version control and collaboration |

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[User Hand Gesture] --> B[CameraX Camera Input]
    B --> C[MediaPipe Hand Detection]
    C --> D[21 Hand Landmarks]
    D --> E[Feature Extraction and Normalization]
    E --> F[Weighted KNN Classifier]
    F --> G[Confidence Filtering]
    G --> H[Recognized Gesture]
    H --> I[Sentence Builder]
    I --> J[Text Output]
    I --> K[Speech Output]
    D --> L[Dynamic Gesture Recognition]
    L --> H
    M[Gesture Dataset] --> F
```

## ⚙️ Working Principle

### 1. Image Acquisition

The smartphone camera captures hand gestures continuously using CameraX.

### 2. Hand Landmark Detection

MediaPipe detects the hand and extracts 21 hand landmarks representing the position of different hand joints.

### 3. Feature Extraction

The detected landmark coordinates are normalized and transformed into features suitable for gesture classification.

### 4. Gesture Classification

The Weighted K-Nearest Neighbors algorithm compares extracted features with stored gesture samples to identify the corresponding gesture.

A separate sequence recognition component handles personalized moving gestures.

### 5. Prediction Filtering

Confidence filtering and temporal smoothing help reduce unstable gesture predictions.

### 6. Text Generation

Recognized gestures are converted into readable text and can be combined using the sentence builder.

### 7. Speech Generation

Android TextToSpeech converts the generated text into audible speech.

## 📋 Software Requirements

| Software | Requirement |
|---|---|
| Operating System | Windows, Linux or macOS |
| IDE | Android Studio |
| Programming Language | Kotlin |
| Java Development Kit | JDK 17 recommended |
| Android SDK | API 34 |
| Minimum Android Version | Android 8.0 (API 26) |
| Build Tool | Gradle |
| Version Control | Git |
| Python | Required for dataset preparation only |

## 💻 Installation and Execution

### Step 1: Clone the Repository

Open a terminal and execute:

```bash
git clone https://github.com/coder-PRAKASH/major-project-.git
```

### Step 2: Navigate to the Project

```bash
cd major-project-
```

### Step 3: Open Android Studio

- Launch Android Studio.
- Click Open Project.
- Select the cloned project folder.
- Allow Gradle synchronization to complete.
- Install any required SDK components or dependencies.

### Step 4: Connect an Android Device

- Enable Developer Options on your smartphone.
- Enable USB Debugging.
- Connect the smartphone to your computer using a USB cable.
- Authorize the debugging connection.

A compatible Android emulator may also be used, although a physical device is recommended for camera and emergency SMS testing.

### Step 5: Run the Application

- Select the connected device in Android Studio.
- Select the app run configuration.
- Click the Run button.
- Grant the necessary application permissions.

## 📱 Application Usage

### Real-Time Gesture Recognition

1. Launch the SilentSpeak application.
2. Open the camera recognition screen.
3. Grant camera permission.
4. Position your hand clearly in front of the camera.
5. Perform a supported sign language gesture.
6. View the recognized text.

### Custom Gesture Recording

1. Open the Record Gesture section.
2. Enter a name for the gesture.
3. Select the appropriate gesture type.
4. Record the required gesture samples.
5. Save the recorded gesture.
6. Test the gesture using the recognition screen.

### Text-to-Speech

1. Recognize supported gestures.
2. Combine the recognized outputs using the sentence builder.
3. Select the speech option.
4. Listen to the generated speech.

### Emergency SOS

1. Open the application settings.
2. Configure an emergency contact.
3. Grant the required SMS and location permissions.
4. Activate SOS when necessary.

SOS functionality depends on device capabilities, permissions, cellular service and location availability. It is not a replacement for professional emergency services.

## 📂 Project Structure

```text
SilentSpeak/
│
├── app/
│   └── src/
│       └── main/
│           ├── assets/
│           │   ├── gesture_library_catalog.json
│           │   ├── isl_alphabet_numbers.json
│           │   └── isl_static_catalog.json
│           │
│           ├── java/
│           │   ├── KNNClassifier.kt
│           │   └── com/gesture/major1/
│           │       ├── CameraActivity.kt
│           │       ├── CommunityActivity.kt
│           │       ├── EmergencyManager.kt
│           │       ├── GestureRepository.kt
│           │       ├── HistoryActivity.kt
│           │       ├── LanguageManager.kt
│           │       ├── RecordGestureActivity.kt
│           │       ├── SettingsActivity.kt
│           │       ├── ViewGesturesActivity.kt
│           │       ├── WelcomeActivity.kt
│           │       ├── ml/
│           │       └── tts/
│           │
│           └── res/
│               ├── layout/
│               ├── drawable/
│               └── values/
│
├── tools/
│   ├── BUILD_ISL_DATASET.bat
│   ├── build_isl_landmarks.py
│   ├── convert_isl_images.py
│   ├── hand_landmarker.task
│   ├── DATASET_SOURCES.md
│   └── README.md
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── .gitignore
├── README_FINAL_BUILD.txt
├── README_START_HERE.txt
└── README.md
```

## 🧠 Machine Learning and Dataset

SilentSpeak uses hand landmark-based gesture classification to recognize supported Indian Sign Language gestures.

The dataset preparation pipeline uses the following publicly available dataset:

[Indian Sign Language Dataset](https://huggingface.co/datasets/Hemg/Indian_sign_language_dataset)

### Dataset Processing

- Collect labeled gesture images.
- Detect hands using MediaPipe.
- Extract 21 hand landmarks.
- Normalize landmark coordinates.
- Generate gesture feature samples.
- Store processed samples in JSON format.
- Use the stored samples for KNN classification.

### Important Dataset Information

The raw dataset file:

```text
tools/isl_35class.parquet
```

has a size of approximately 278.75 MB and is excluded from GitHub because it exceeds the standard GitHub file size limit.

The dataset preparation scripts and gesture assets are included in the repository.

To regenerate the dataset on Windows, follow the instructions in the tools directory and execute:

```powershell
.\tools\BUILD_ISL_DATASET.bat
```

Additional documentation:

- [Dataset Preparation Guide](tools/README.md)
- [Dataset Sources](tools/DATASET_SOURCES.md)

Alphabet and number recognition requires valid landmark samples in the generated dataset. The 100-entry gesture catalog does not represent 100 independently trained gesture classes.

## 📦 Generate APK

To generate a debug APK, open the terminal inside the project directory and execute:

```powershell
.\gradlew.bat assembleDebug
```

After a successful build, the APK will normally be available at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

The APK can be transferred to a compatible Android device for installation and testing.

## 🔐 Application Permissions

Depending on the features being used, the application may require:

| Permission | Purpose |
|---|---|
| Camera | Real-time hand gesture detection |
| Location | Emergency location sharing |
| SMS | Sending emergency alerts |

Users should grant only the permissions required for their intended functionality.

## 🌍 Applications

- Assistive communication.
- Educational institutions.
- Sign language learning.
- Accessibility support.
- Personalized gesture-based interaction.
- Emergency communication.
- Human-computer interaction.

## ✅ Advantages

- Smartphone-based implementation.
- Accessible communication interface.
- Real-time gesture processing.
- Personalized gesture support.
- Multilingual speech output.
- On-device gesture classification.
- No dedicated external gesture recognition hardware required.

## ⚠️ Current Limitations

- Recognition quality depends on lighting and hand visibility.
- Accuracy depends on the quality and availability of gesture samples.
- Some complex and two-handed gestures may not be supported.
- Speech availability depends on installed Android language voices.
- Emergency SMS requires suitable permissions and network availability.
- The application is an academic prototype rather than a complete natural sign language interpreter.
- Recognition accuracy and build reliability require further testing and validation.

## 🚀 Future Enhancements

- Expand the Indian Sign Language vocabulary.
- Improve recognition accuracy and prediction stability.
- Support complex two-handed gestures.
- Develop continuous sign language sentence recognition.
- Improve dynamic gesture recognition.
- Enhance multilingual communication.
- Explore advanced deep learning models.
- Conduct accessibility and usability testing with sign language users.
- Extend support to additional mobile platforms.

## 🔧 Troubleshooting

| Problem | Solution |
|---|---|
| Gradle synchronization failed | Verify JDK, SDK and internet connectivity. |
| Android device not detected | Enable USB debugging and check the USB connection. |
| Camera not working | Check camera permissions. |
| Gesture not recognized | Improve lighting and verify gesture dataset samples. |
| Speech not available | Check Android Text-to-Speech settings. |
| SOS not working | Verify emergency contact, permissions and cellular service. |
| Dataset file missing | Follow the dataset preparation documentation. |

## 📖 Project Information

- **Project Name:** SilentSpeak
- **Project Domain:** Artificial Intelligence and Machine Learning
- **Application Type:** Android Mobile Application
- **Category:** Assistive Technology
- **Primary Language:** Kotlin
- **Application ID:** com.gesture.major1
- **Project Type:** Academic Major Project

## 🤝 Contributions

Suggestions, improvements and technical feedback are welcome.

Developers interested in contributing should contact the project maintainers before making significant changes.

## 🙏 Acknowledgements

We acknowledge the developers and contributors of the following technologies and resources:

- Android
- Kotlin
- Google MediaPipe
- CameraX
- Hugging Face
- Indian Sign Language dataset contributors
- Open-source software community

We also acknowledge the guidance and support received during the development of this academic project.

## 📄 License

This project is developed for academic and educational purposes.

No explicit open-source project license is currently specified. Obtain permission from the project owners before redistribution or reuse, and respect the licenses of third-party libraries and datasets.

---

<div align="center">

### SilentSpeak

**Bridging Communication Gaps Through Artificial Intelligence**

*Technology for Accessibility. Innovation for Inclusion.*

⭐ If you find this project useful, consider starring the repository.

</div>
