@echo off
setlocal
cd /d "%~dp0.."
where py >nul 2>nul
if errorlevel 1 (
  echo Python 3 is required. Install Python from https://www.python.org/downloads/
  pause
  exit /b 1
)

echo ============================================================
echo SilentSpeak - Full ISL Alphabet + Numbers Builder
echo ============================================================
echo.
echo This downloads a real public 35-class ISL image dataset

echo (A-Z and 1-9) and converts it to SilentSpeak 42 features.
echo It does NOT invent landmark samples.
echo.
py -3 -m pip install --upgrade pyarrow opencv-python mediapipe numpy
if errorlevel 1 (
  echo.
  echo Dependency installation failed.
  pause
  exit /b 1
)
py -3 tools\build_isl_landmarks.py
if errorlevel 1 (
  echo.
  echo Dataset build failed.
  pause
  exit /b 1
)
echo.
echo ============================================================
echo ISL landmark asset generated.
echo ============================================================
echo.
echo A-Z and 1-9 are imported from real dataset images.
echo 0 remains untrained because the downloaded source has no 0 class.
echo.
if exist app\src\main\assets\isl_alphabet_numbers.json (
  echo Generated asset: app\src\main\assets\isl_alphabet_numbers.json
) else (
  echo WARNING: landmark asset was not created.
)
echo Rebuild the Android app in Android Studio.
echo.
pause
