package com.gesture.major1

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale
import java.util.WeakHashMap

object LanguageManager {
    const val ENGLISH = "English"
    const val HINDI = "Hindi"
    const val KANNADA = "Kannada"
    const val TELUGU = "Telugu"
    const val KEY_LANGUAGE = "language"

    private val originalText = WeakHashMap<View, String>()
    private val originalHints = WeakHashMap<View, String>()

    private val translations = mapOf(
        HINDI to mapOf(
            "Gestures" to "संकेत", "My Gestures" to "मेरे संकेत", "No gestures recorded yet.\nGo to Record Gesture to add some!" to "अभी कोई संकेत रिकॉर्ड नहीं किया गया।\nकुछ जोड़ने के लिए संकेत रिकॉर्ड करें खोलें!",
            "Delete Gesture" to "संकेत हटाएँ", "Delete" to "हटाएँ", "This cannot be undone." to "इसे वापस नहीं किया जा सकता।", "Deleted" to "हटा दिया गया", "Built-in ISL catalog entries cannot be deleted. Record this sign to add its training samples." to "अंतर्निहित ISL संकेत हटाए नहीं जा सकते। प्रशिक्षण नमूने जोड़ने के लिए इस संकेत को रिकॉर्ड करें।", "ISL A-Z / 0-9" to "ISL A-Z / 0-9",
            "Please enter a valid phone number" to "कृपया सही फोन नंबर दर्ज करें", "Settings saved!" to "सेटिंग्स सहेजी गईं!",
            "Numbers" to "संख्याएँ", "Words" to "शब्द", "Letters" to "अक्षर", "Show an ISL word" to "ISL शब्द का संकेत दिखाएँ", "Show a number" to "संख्या का संकेत दिखाएँ", "Show a letter" to "अक्षर का संकेत दिखाएँ", "Nothing to speak yet" to "अभी बोलने के लिए कुछ नहीं है", "No trained gestures found" to "कोई प्रशिक्षित संकेत नहीं मिले", "Recording movement" to "गतिविधि रिकॉर्ड हो रही है", "Word confidence" to "शब्द का विश्वास", "Record a word first" to "पहले एक शब्द रिकॉर्ड करें", "No word samples saved" to "कोई शब्द नमूना सहेजा नहीं गया", "Camera permission is required" to "कैमरा अनुमति आवश्यक है", "loaded" to "लोड किए गए", "SOS not configured" to "SOS कॉन्फ़िगर नहीं है", "Add an emergency phone number in Settings first. The SOS button sends an SMS with the current/last known location." to "पहले सेटिंग्स में आपातकालीन फोन नंबर जोड़ें। SOS बटन वर्तमान/अंतिम ज्ञात स्थान के साथ SMS भेजता है।", "Cancel" to "रद्द करें", "Send SOS?" to "SOS भेजें?", "Send an emergency SMS with your current/last known location" to "अपने वर्तमान/अंतिम ज्ञात स्थान के साथ आपातकालीन SMS भेजें", "SEND SOS" to "SOS भेजें", "SMS permission is required to send SOS." to "SOS भेजने के लिए SMS अनुमति आवश्यक है।", "Clear History" to "इतिहास साफ़ करें", "Are you sure you want to clear all gesture history?" to "क्या आप सभी संकेत इतिहास को साफ़ करना चाहते हैं?",
            "Select a word or custom phrase, then record its full sign movement" to "एक शब्द या कस्टम वाक्य चुनें, फिर उसका पूरा संकेत रिकॉर्ड करें", "Select an ISL sign or choose Custom Gesture and enter its meaning" to "ISL संकेत चुनें या कस्टम संकेत चुनकर उसका अर्थ दर्ज करें", "Perform the complete sign" to "पूरा संकेत करें", "Word saved" to "शब्द सहेजा गया", "ISL word video template saved!" to "ISL शब्द वीडियो टेम्पलेट सहेजा गया!", "Not enough hand frames. Try again with your hand visible." to "पर्याप्त हाथ फ्रेम नहीं मिले। हाथ कैमरे के सामने रखकर फिर प्रयास करें।", "Gesture saved" to "संकेत सहेजा गया", "Gesture saved successfully!" to "संकेत सफलतापूर्वक सहेजा गया!", "Select another ISL sign or choose Custom Gesture" to "दूसरा ISL संकेत चुनें या कस्टम संकेत चुनें", "ISL DEFAULT" to "ISL डिफ़ॉल्ट", "PERSONAL" to "व्यक्तिगत", "COMMUNITY" to "समुदाय",
            "Settings" to "सेटिंग्स", "History" to "इतिहास", "Use Gesture" to "संकेत का उपयोग", "Record Gesture" to "संकेत रिकॉर्ड करें",
            "Community" to "समुदाय", "Clear" to "साफ़ करें", "Speak" to "बोलें", "SOS Emergency" to "SOS आपातकाल",
            "Show your hand" to "अपना हाथ दिखाएँ", "Show a gesture" to "संकेत दिखाएँ", "Confidence" to "विश्वास",
            "PLEASE" to "कृपया", "WELCOME" to "स्वागत", "GOOD" to "अच्छा", "BAD" to "बुरा", "COME" to "आएँ", "GO" to "जाएँ",
            "HOME" to "घर", "HOSPITAL" to "अस्पताल", "EMERGENCY" to "आपातकाल", "POLICE" to "पुलिस", "DOCTOR" to "डॉक्टर",
            "AMBULANCE" to "एम्बुलेंस", "FIRE" to "आग", "DANGER" to "खतरा", "SAFE" to "सुरक्षित", "WAIT" to "रुकें",
            "START" to "शुरू", "FINISH" to "समाप्त", "AGAIN" to "फिर से", "NOW" to "अभी", "LATER" to "बाद में",
            "TODAY" to "आज", "TOMORROW" to "कल", "YESTERDAY" to "कल", "MORNING" to "सुबह", "NIGHT" to "रात",
            "MILK" to "दूध", "TEA" to "चाय", "COFFEE" to "कॉफी", "HEADACHE" to "सिरदर्द", "FEVER" to "बुखार",
            "HURT" to "दर्द", "HELP" to "मदद", "HELP_ME" to "मेरी मदद करें", "CALL" to "कॉल करें", "PHONE" to "फोन",
            "FAMILY" to "परिवार", "FRIEND" to "दोस्त", "MOTHER" to "माँ", "FATHER" to "पिता", "BROTHER" to "भाई", "SISTER" to "बहन",
            "NAME" to "नाम", "WHERE" to "कहाँ", "WHAT" to "क्या", "WHY" to "क्यों", "THANKS" to "धन्यवाद", "THANK YOU" to "धन्यवाद",
            "YES" to "हाँ", "NO" to "नहीं", "WATER" to "पानी", "FOOD" to "खाना", "PAIN" to "दर्द", "TOILET" to "शौचालय",
            "MEDICINE" to "दवा", "SORRY" to "माफ़ कीजिए", "STOP" to "रुकें", "PLEASE" to "कृपया", "HELLO" to "नमस्ते",
            "← Back" to "← वापस", "Gesture Library" to "संकेत पुस्तकालय", "Pre-loaded" to "पहले से उपलब्ध", "Your own" to "आपके अपने",
            "ISL DEFAULT GESTURES" to "ISL डिफ़ॉल्ट संकेत", "YOUR PERSONAL GESTURES" to "आपके व्यक्तिगत संकेत", "No personal gestures yet." to "अभी कोई व्यक्तिगत संकेत नहीं हैं।",
            "Tap Record Gesture to add your own!" to "अपना संकेत जोड़ने के लिए संकेत रिकॉर्ड करें दबाएँ!", "RECORD NEW GESTURE" to "नया संकेत रिकॉर्ड करें",
            "Word Video Mode" to "शब्द वीडियो मोड", "Letter / Number Mode" to "अक्षर / संख्या मोड", "ISL alphabet / number" to "ISL अक्षर / संख्या",
            "Samples collected" to "एकत्र नमूने", "Start Recording" to "रिकॉर्डिंग शुरू करें", "Get ready" to "तैयार हो जाएँ", "HOLD YOUR GESTURE NOW!" to "अब अपना संकेत स्थिर रखें!",
            "Recording" to "रिकॉर्ड हो रहा है", "frames saved" to "फ्रेम सहेजे गए", "samples" to "नमूने", "frames" to "फ्रेम",
            "Show the word…" to "शब्द का संकेत दिखाएँ…", "Record a word first" to "पहले एक शब्द रिकॉर्ड करें", "No word samples saved" to "कोई शब्द नमूना सहेजा नहीं गया",
            "Confidence" to "विश्वास", "Show your hand" to "अपना हाथ दिखाएँ", "Show a gesture" to "संकेत दिखाएँ", "Words will appear here as you gesture…" to "संकेत करने पर शब्द यहाँ दिखाई देंगे…",
            "Use Gesture" to "संकेत का उपयोग", "Camera · Speak" to "कैमरा · बोलें", "Train · Personalize" to "प्रशिक्षण · व्यक्तिगत बनाएं",
            "Browse · Download · Share gestures" to "संकेत देखें · डाउनलोड करें · साझा करें", "Community powered · Trust scored" to "समुदाय आधारित · विश्वसनीयता स्कोर",
            "Gesture History" to "संकेत इतिहास", "recognitions" to "पहचान", "No history yet" to "अभी कोई इतिहास नहीं", "Go to Use Gesture and show" to "संकेत का उपयोग खोलें और",
            "your hand to the camera" to "अपना हाथ कैमरे के सामने दिखाएँ", "Settings" to "सेटिंग्स", "Save Settings" to "सेटिंग्स सहेजें",
            "Enter phone number" to "फोन नंबर दर्ज करें", "Language" to "भाषा", "Speech speed" to "बोलने की गति",
            "Minimum confidence to accept a gesture" to "संकेत स्वीकार करने के लिए न्यूनतम विश्वास", "ISL Default Gestures" to "ISL डिफ़ॉल्ट संकेत",
            "Personal Gestures" to "व्यक्तिगत संकेत", "Your own recorded gestures" to "आपके द्वारा रिकॉर्ड किए गए संकेत",
            "SOS Emergency" to "SOS आपातकाल", "Clear" to "साफ़ करें", "Speak" to "बोलें"
        ),
        KANNADA to mapOf(
            "Gestures" to "ಸಂಕೇತಗಳು", "My Gestures" to "ನನ್ನ ಸಂಕೇತಗಳು", "No gestures recorded yet.\nGo to Record Gesture to add some!" to "ಇನ್ನೂ ಯಾವುದೇ ಸಂಕೇತ ದಾಖಲಿಸಲಾಗಿಲ್ಲ.\nಕೆಲವು ಸೇರಿಸಲು ಸಂಕೇತ ದಾಖಲಿಸಿ ತೆರೆಯಿರಿ!",
            "Delete Gesture" to "ಸಂಕೇತ ಅಳಿಸಿ", "Delete" to "ಅಳಿಸಿ", "This cannot be undone." to "ಇದನ್ನು ಮರುಪಡೆಯಲು ಸಾಧ್ಯವಿಲ್ಲ.", "Deleted" to "ಅಳಿಸಲಾಗಿದೆ", "Built-in ISL catalog entries cannot be deleted. Record this sign to add its training samples." to "ಅಂತರ್ನಿರ್ಮಿತ ISL ಸಂಕೇತಗಳನ್ನು ಅಳಿಸಲಾಗುವುದಿಲ್ಲ. ತರಬೇತಿ ಮಾದರಿಗಳನ್ನು ಸೇರಿಸಲು ಈ ಸಂಕೇತವನ್ನು ದಾಖಲಿಸಿ.", "ISL A-Z / 0-9" to "ISL A-Z / 0-9",
            "Please enter a valid phone number" to "ದಯವಿಟ್ಟು ಮಾನ್ಯ ಫೋನ್ ಸಂಖ್ಯೆಯನ್ನು ನಮೂದಿಸಿ", "Settings saved!" to "ಸೆಟ್ಟಿಂಗ್‌ಗಳನ್ನು ಉಳಿಸಲಾಗಿದೆ!",
            "Numbers" to "ಸಂಖ್ಯೆಗಳು", "Words" to "ಪದಗಳು", "Letters" to "ಅಕ್ಷರಗಳು", "Show an ISL word" to "ISL ಪದದ ಸಂಕೇತ ತೋರಿಸಿ", "Show a number" to "ಸಂಖ್ಯೆಯ ಸಂಕೇತ ತೋರಿಸಿ", "Show a letter" to "ಅಕ್ಷರದ ಸಂಕೇತ ತೋರಿಸಿ", "Nothing to speak yet" to "ಇನ್ನೂ ಮಾತನಾಡಲು ಏನೂ ಇಲ್ಲ", "No trained gestures found" to "ತರಬೇತಿ ಪಡೆದ ಸಂಕೇತಗಳು ಸಿಗಲಿಲ್ಲ", "Recording movement" to "ಚಲನೆಯನ್ನು ದಾಖಲಿಸಲಾಗುತ್ತಿದೆ", "Word confidence" to "ಪದದ ವಿಶ್ವಾಸ", "Record a word first" to "ಮೊದಲು ಒಂದು ಪದ ದಾಖಲಿಸಿ", "No word samples saved" to "ಯಾವುದೇ ಪದ ಮಾದರಿ ಉಳಿಸಲಾಗಿಲ್ಲ", "Camera permission is required" to "ಕ್ಯಾಮೆರಾ ಅನುಮತಿ ಅಗತ್ಯವಿದೆ", "loaded" to "ಲೋಡ್ ಮಾಡಲಾಗಿದೆ", "SOS not configured" to "SOS ಕಾನ್ಫಿಗರ್ ಮಾಡಲಾಗಿಲ್ಲ", "Add an emergency phone number in Settings first. The SOS button sends an SMS with the current/last known location." to "ಮೊದಲು ಸೆಟ್ಟಿಂಗ್‌ಗಳಲ್ಲಿ ತುರ್ತು ಫೋನ್ ಸಂಖ್ಯೆಯನ್ನು ಸೇರಿಸಿ. SOS ಬಟನ್ ಪ್ರಸ್ತುತ/ಕೊನೆಯ ತಿಳಿದ ಸ್ಥಳದೊಂದಿಗೆ SMS ಕಳುಹಿಸುತ್ತದೆ.", "Cancel" to "ರದ್ದುಮಾಡಿ", "Send SOS?" to "SOS ಕಳುಹಿಸಬೇಕೆ?", "Send an emergency SMS with your current/last known location" to "ನಿಮ್ಮ ಪ್ರಸ್ತುತ/ಕೊನೆಯ ತಿಳಿದ ಸ್ಥಳದೊಂದಿಗೆ ತುರ್ತು SMS ಕಳುಹಿಸಿ", "SEND SOS" to "SOS ಕಳುಹಿಸಿ", "SMS permission is required to send SOS." to "SOS ಕಳುಹಿಸಲು SMS ಅನುಮತಿ ಅಗತ್ಯವಿದೆ.", "Clear History" to "ಇತಿಹಾಸ ಅಳಿಸಿ", "Are you sure you want to clear all gesture history?" to "ಎಲ್ಲಾ ಸಂಕೇತ ಇತಿಹಾಸವನ್ನು ಅಳಿಸಲು ನೀವು ಖಚಿತವೇ?",
            "Select a word or custom phrase, then record its full sign movement" to "ಪದ ಅಥವಾ ಕಸ್ಟಮ್ ವಾಕ್ಯ ಆಯ್ಕೆ ಮಾಡಿ, ನಂತರ ಅದರ ಸಂಪೂರ್ಣ ಸಂಕೇತವನ್ನು ದಾಖಲಿಸಿ", "Select an ISL sign or choose Custom Gesture and enter its meaning" to "ISL ಸಂಕೇತ ಆಯ್ಕೆ ಮಾಡಿ ಅಥವಾ ಕಸ್ಟಮ್ ಸಂಕೇತ ಆಯ್ಕೆ ಮಾಡಿ ಅದರ ಅರ್ಥವನ್ನು ನಮೂದಿಸಿ", "Perform the complete sign" to "ಸಂಪೂರ್ಣ ಸಂಕೇತ ಮಾಡಿ", "Word saved" to "ಪದ ಉಳಿಸಲಾಗಿದೆ", "ISL word video template saved!" to "ISL ಪದ ವೀಡಿಯೊ ಟೆಂಪ್ಲೇಟ್ ಉಳಿಸಲಾಗಿದೆ!", "Not enough hand frames. Try again with your hand visible." to "ಸಾಕಷ್ಟು ಕೈ ಫ್ರೇಮ್‌ಗಳು ಸಿಗಲಿಲ್ಲ. ಕೈಯನ್ನು ಕ್ಯಾಮೆರಾ ಮುಂದೆ ಇಟ್ಟು ಮತ್ತೆ ಪ್ರಯತ್ನಿಸಿ.", "Gesture saved" to "ಸಂಕೇತ ಉಳಿಸಲಾಗಿದೆ", "Gesture saved successfully!" to "ಸಂಕೇತ ಯಶಸ್ವಿಯಾಗಿ ಉಳಿಸಲಾಗಿದೆ!", "Select another ISL sign or choose Custom Gesture" to "ಮತ್ತೊಂದು ISL ಸಂಕೇತ ಆಯ್ಕೆ ಮಾಡಿ ಅಥವಾ ಕಸ್ಟಮ್ ಸಂಕೇತ ಆಯ್ಕೆ ಮಾಡಿ", "ISL DEFAULT" to "ISL ಡೀಫಾಲ್ಟ್", "PERSONAL" to "ವೈಯಕ್ತಿಕ", "COMMUNITY" to "ಸಮುದಾಯ",
            "Settings" to "ಸೆಟ್ಟಿಂಗ್‌ಗಳು", "History" to "ಇತಿಹಾಸ", "Use Gesture" to "ಸಂಕೇತ ಬಳಸಿ", "Record Gesture" to "ಸಂಕೇತ ದಾಖಲಿಸಿ",
            "Community" to "ಸಮುದಾಯ", "Clear" to "ಅಳಿಸಿ", "Speak" to "ಮಾತನಾಡಿ", "SOS Emergency" to "SOS ತುರ್ತು",
            "Show your hand" to "ನಿಮ್ಮ ಕೈ ತೋರಿಸಿ", "Show a gesture" to "ಸಂಕೇತ ತೋರಿಸಿ", "Confidence" to "ವಿಶ್ವಾಸ",
            "PLEASE" to "ದಯವಿಟ್ಟು", "WELCOME" to "ಸ್ವಾಗತ", "GOOD" to "ಒಳ್ಳೆಯದು", "BAD" to "ಕೆಟ್ಟದು", "COME" to "ಬನ್ನಿ", "GO" to "ಹೋಗಿ",
            "HOME" to "ಮನೆ", "HOSPITAL" to "ಆಸ್ಪತ್ರೆ", "EMERGENCY" to "ತುರ್ತು", "POLICE" to "ಪೊಲೀಸ್", "DOCTOR" to "ವೈದ್ಯರು",
            "AMBULANCE" to "ಆಂಬ್ಯುಲೆನ್ಸ್", "FIRE" to "ಬೆಂಕಿ", "DANGER" to "ಅಪಾಯ", "SAFE" to "ಸುರಕ್ಷಿತ", "WAIT" to "ಕಾಯಿರಿ",
            "START" to "ಪ್ರಾರಂಭ", "FINISH" to "ಮುಗಿದಿದೆ", "AGAIN" to "ಮತ್ತೆ", "NOW" to "ಈಗ", "LATER" to "ನಂತರ",
            "TODAY" to "ಇಂದು", "TOMORROW" to "ನಾಳೆ", "YESTERDAY" to "ನಿನ್ನೆ", "MORNING" to "ಬೆಳಗ್ಗೆ", "NIGHT" to "ರಾತ್ರಿ",
            "MILK" to "ಹಾಲು", "TEA" to "ಚಹಾ", "COFFEE" to "ಕಾಫಿ", "HEADACHE" to "ತಲೆನೋವು", "FEVER" to "ಜ್ವರ",
            "HURT" to "ನೋವು", "HELP" to "ಸಹಾಯ", "HELP_ME" to "ನನಗೆ ಸಹಾಯ ಮಾಡಿ", "CALL" to "ಕರೆ ಮಾಡಿ", "PHONE" to "ಫೋನ್",
            "FAMILY" to "ಕುಟುಂಬ", "FRIEND" to "ಸ್ನೇಹಿತ", "MOTHER" to "ತಾಯಿ", "FATHER" to "ತಂದೆ", "BROTHER" to "ಸಹೋದರ", "SISTER" to "ಸಹೋದರಿ",
            "NAME" to "ಹೆಸರು", "WHERE" to "ಎಲ್ಲಿ", "WHAT" to "ಏನು", "WHY" to "ಏಕೆ", "THANKS" to "ಧನ್ಯವಾದ", "THANK YOU" to "ಧನ್ಯವಾದ",
            "YES" to "ಹೌದು", "NO" to "ಇಲ್ಲ", "WATER" to "ನೀರು", "FOOD" to "ಆಹಾರ", "PAIN" to "ನೋವು", "TOILET" to "ಶೌಚಾಲಯ",
            "MEDICINE" to "ಔಷಧಿ", "SORRY" to "ಕ್ಷಮಿಸಿ", "STOP" to "ನಿಲ್ಲಿಸಿ", "HELLO" to "ನಮಸ್ಕಾರ",
            "← Back" to "← ಹಿಂದೆ", "Gesture Library" to "ಸಂಕೇತ ಗ್ರಂಥಾಲಯ", "Pre-loaded" to "ಮೊದಲೇ ಲಭ್ಯ", "Your own" to "ನಿಮ್ಮದೇ",
            "ISL DEFAULT GESTURES" to "ISL ಡೀಫಾಲ್ಟ್ ಸಂಕೇತಗಳು", "YOUR PERSONAL GESTURES" to "ನಿಮ್ಮ ವೈಯಕ್ತಿಕ ಸಂಕೇತಗಳು", "No personal gestures yet." to "ಇನ್ನೂ ವೈಯಕ್ತಿಕ ಸಂಕೇತಗಳಿಲ್ಲ.",
            "Tap Record Gesture to add your own!" to "ನಿಮ್ಮ ಸಂಕೇತ ಸೇರಿಸಲು ಸಂಕೇತ ದಾಖಲಿಸಿ ಒತ್ತಿರಿ!", "RECORD NEW GESTURE" to "ಹೊಸ ಸಂಕೇತ ದಾಖಲಿಸಿ",
            "Word Video Mode" to "ಪದ ವೀಡಿಯೊ ಮೋಡ್", "Letter / Number Mode" to "ಅಕ್ಷರ / ಸಂಖ್ಯೆ ಮೋಡ್", "ISL alphabet / number" to "ISL ಅಕ್ಷರ / ಸಂಖ್ಯೆ",
            "Samples collected" to "ಸಂಗ್ರಹಿಸಿದ ಮಾದರಿಗಳು", "Start Recording" to "ದಾಖಲಿಸುವಿಕೆ ಪ್ರಾರಂಭಿಸಿ", "Get ready" to "ಸಿದ್ಧರಾಗಿ", "HOLD YOUR GESTURE NOW!" to "ಈಗ ನಿಮ್ಮ ಸಂಕೇತವನ್ನು ಸ್ಥಿರವಾಗಿಡಿ!",
            "Recording" to "ದಾಖಲಿಸಲಾಗುತ್ತಿದೆ", "frames saved" to "ಫ್ರೇಮ್‌ಗಳು ಉಳಿಸಲಾಗಿದೆ", "samples" to "ಮಾದರಿಗಳು", "frames" to "ಫ್ರೇಮ್‌ಗಳು",
            "Show the word…" to "ಪದದ ಸಂಕೇತ ತೋರಿಸಿ…", "Record a word first" to "ಮೊದಲು ಒಂದು ಪದ ದಾಖಲಿಸಿ", "No word samples saved" to "ಯಾವುದೇ ಪದ ಮಾದರಿ ಉಳಿಸಲಾಗಿಲ್ಲ",
            "Words will appear here as you gesture…" to "ನೀವು ಸಂಕೇತ ಮಾಡಿದಾಗ ಪದಗಳು ಇಲ್ಲಿ ಕಾಣಿಸುತ್ತವೆ…", "Use Gesture" to "ಸಂಕೇತ ಬಳಸಿ", "Camera · Speak" to "ಕ್ಯಾಮೆರಾ · ಮಾತನಾಡಿ",
            "Train · Personalize" to "ತರಬೇತಿ · ವೈಯಕ್ತೀಕರಿಸಿ", "Browse · Download · Share gestures" to "ಸಂಕೇತಗಳನ್ನು ವೀಕ್ಷಿಸಿ · ಡೌನ್‌ಲೋಡ್ · ಹಂಚಿಕೊಳ್ಳಿ",
            "Community powered · Trust scored" to "ಸಮುದಾಯ ಆಧಾರಿತ · ವಿಶ್ವಾಸ ಸ್ಕೋರ್", "Gesture History" to "ಸಂಕೇತ ಇತಿಹಾಸ", "recognitions" to "ಗುರುತಿಸುವಿಕೆಗಳು",
            "No history yet" to "ಇನ್ನೂ ಇತಿಹಾಸವಿಲ್ಲ", "Go to Use Gesture and show" to "ಸಂಕೇತ ಬಳಸಿ ತೆರೆಯಿರಿ ಮತ್ತು", "your hand to the camera" to "ನಿಮ್ಮ ಕೈಯನ್ನು ಕ್ಯಾಮೆರಾಗೆ ತೋರಿಸಿ",
            "Save Settings" to "ಸೆಟ್ಟಿಂಗ್‌ಗಳನ್ನು ಉಳಿಸಿ", "Enter phone number" to "ಫೋನ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ", "Language" to "ಭಾಷೆ", "Speech speed" to "ಮಾತಿನ ವೇಗ",
            "Minimum confidence to accept a gesture" to "ಸಂಕೇತ ಸ್ವೀಕರಿಸಲು ಕನಿಷ್ಠ ವಿಶ್ವಾಸ", "ISL Default Gestures" to "ISL ಡೀಫಾಲ್ಟ್ ಸಂಕೇತಗಳು",
            "Personal Gestures" to "ವೈಯಕ್ತಿಕ ಸಂಕೇತಗಳು", "Your own recorded gestures" to "ನೀವು ದಾಖಲಿಸಿದ ಸಂಕೇತಗಳು"
        ),
        TELUGU to mapOf(
            "Gestures" to "సంకేతాలు", "My Gestures" to "నా సంకేతాలు", "No gestures recorded yet.\nGo to Record Gesture to add some!" to "ఇంకా సంకేతాలు రికార్డ్ కాలేదు.\nకొన్ని జోడించడానికి సంకేతాన్ని రికార్డ్ చేయండి తెరవండి!",
            "Delete Gesture" to "సంకేతాన్ని తొలగించండి", "Delete" to "తొలగించండి", "This cannot be undone." to "దీన్ని తిరిగి మార్చలేరు.", "Deleted" to "తొలగించబడింది", "Built-in ISL catalog entries cannot be deleted. Record this sign to add its training samples." to "అంతర్నిర్మిత ISL సంకేతాలను తొలగించలేరు. శిక్షణ నమూనాలను జోడించడానికి ఈ సంకేతాన్ని రికార్డ్ చేయండి.", "ISL A-Z / 0-9" to "ISL A-Z / 0-9",
            "Please enter a valid phone number" to "దయచేసి సరైన ఫోన్ నంబర్ నమోదు చేయండి", "Settings saved!" to "సెట్టింగ్‌లు సేవ్ అయ్యాయి!",
            "Numbers" to "సంఖ్యలు", "Words" to "పదాలు", "Letters" to "అక్షరాలు", "Show an ISL word" to "ISL పద సంకేతాన్ని చూపండి", "Show a number" to "సంఖ్య సంకేతాన్ని చూపండి", "Show a letter" to "అక్షర సంకేతాన్ని చూపండి", "Nothing to speak yet" to "ఇంకా మాట్లాడడానికి ఏమీ లేదు", "No trained gestures found" to "శిక్షణ పొందిన సంకేతాలు కనుగొనబడలేదు", "Recording movement" to "కదలిక రికార్డ్ అవుతోంది", "Word confidence" to "పద నమ్మకం", "Record a word first" to "ముందుగా ఒక పదాన్ని రికార్డ్ చేయండి", "No word samples saved" to "పద నమూనాలు సేవ్ కాలేదు", "Camera permission is required" to "కెమెరా అనుమతి అవసరం", "loaded" to "లోడ్ అయ్యాయి", "SOS not configured" to "SOS కాన్ఫిగర్ కాలేదు", "Add an emergency phone number in Settings first. The SOS button sends an SMS with the current/last known location." to "ముందుగా సెట్టింగ్‌లలో అత్యవసర ఫోన్ నంబర్ జోడించండి. SOS బటన్ ప్రస్తుత/చివరిగా తెలిసిన లొకేషన్‌తో SMS పంపుతుంది.", "Cancel" to "రద్దు", "Send SOS?" to "SOS పంపాలా?", "Send an emergency SMS with your current/last known location" to "మీ ప్రస్తుత/చివరిగా తెలిసిన లొకేషన్‌తో అత్యవసర SMS పంపండి", "SEND SOS" to "SOS పంపండి", "SMS permission is required to send SOS." to "SOS పంపడానికి SMS అనుమతి అవసరం.", "Clear History" to "చరిత్రను క్లియర్ చేయండి", "Are you sure you want to clear all gesture history?" to "అన్ని సంకేత చరిత్రను క్లియర్ చేయాలనుకుంటున్నారా?",
            "Select a word or custom phrase, then record its full sign movement" to "పదం లేదా కస్టమ్ వాక్యాన్ని ఎంచుకుని, దాని పూర్తి సంకేతాన్ని రికార్డ్ చేయండి", "Select an ISL sign or choose Custom Gesture and enter its meaning" to "ISL సంకేతాన్ని ఎంచుకోండి లేదా కస్టమ్ సంకేతాన్ని ఎంచుకుని దాని అర్థాన్ని నమోదు చేయండి", "Perform the complete sign" to "పూర్తి సంకేతాన్ని చేయండి", "Word saved" to "పదం సేవ్ అయింది", "ISL word video template saved!" to "ISL పద వీడియో టెంప్లేట్ సేవ్ అయింది!", "Not enough hand frames. Try again with your hand visible." to "తగినంత చేతి ఫ్రేమ్‌లు లేవు. చేతిని కెమెరా ముందు ఉంచి మళ్లీ ప్రయత్నించండి.", "Gesture saved" to "సంకేతం సేవ్ అయింది", "Gesture saved successfully!" to "సంకేతం విజయవంతంగా సేవ్ అయింది!", "Select another ISL sign or choose Custom Gesture" to "మరో ISL సంకేతాన్ని ఎంచుకోండి లేదా కస్టమ్ సంకేతాన్ని ఎంచుకోండి", "ISL DEFAULT" to "ISL డిఫాల్ట్", "PERSONAL" to "వ్యక్తిగత", "COMMUNITY" to "కమ్యూనిటీ",
            "Settings" to "సెట్టింగ్‌లు", "History" to "చరిత్ర", "Use Gesture" to "సంకేతాన్ని ఉపయోగించండి", "Record Gesture" to "సంకేతాన్ని రికార్డ్ చేయండి",
            "Community" to "సముదాయం", "Clear" to "క్లియర్", "Speak" to "మాట్లాడండి", "SOS Emergency" to "SOS అత్యవసరం",
            "Show your hand" to "మీ చేతిని చూపండి", "Show a gesture" to "సంకేతాన్ని చూపండి", "Confidence" to "నమ్మకం",
            "PLEASE" to "దయచేసి", "WELCOME" to "స్వాగతం", "GOOD" to "మంచిది", "BAD" to "చెడు", "COME" to "రండి", "GO" to "వెళ్లండి",
            "HOME" to "ఇల్లు", "HOSPITAL" to "ఆసుపత్రి", "EMERGENCY" to "అత్యవసరం", "POLICE" to "పోలీసు", "DOCTOR" to "డాక్టర్",
            "AMBULANCE" to "అంబులెన్స్", "FIRE" to "మంట", "DANGER" to "ప్రమాదం", "SAFE" to "సురక్షితం", "WAIT" to "వేచి ఉండండి",
            "START" to "ప్రారంభం", "FINISH" to "ముగిసింది", "AGAIN" to "మళ్లీ", "NOW" to "ఇప్పుడు", "LATER" to "తర్వాత",
            "TODAY" to "ఈరోజు", "TOMORROW" to "రేపు", "YESTERDAY" to "నిన్న", "MORNING" to "ఉదయం", "NIGHT" to "రాత్రి",
            "MILK" to "పాలు", "TEA" to "టీ", "COFFEE" to "కాఫీ", "HEADACHE" to "తలనొప్పి", "FEVER" to "జ్వరం",
            "HURT" to "నొప్పి", "HELP" to "సహాయం", "HELP_ME" to "నాకు సహాయం చేయండి", "CALL" to "కాల్ చేయండి", "PHONE" to "ఫోన్",
            "FAMILY" to "కుటుంబం", "FRIEND" to "స్నేహితుడు", "MOTHER" to "అమ్మ", "FATHER" to "నాన్న", "BROTHER" to "సోదరుడు", "SISTER" to "సోదరి",
            "NAME" to "పేరు", "WHERE" to "ఎక్కడ", "WHAT" to "ఏమిటి", "WHY" to "ఎందుకు", "THANKS" to "ధన్యవాదాలు", "THANK YOU" to "ధన్యవాదాలు",
            "YES" to "అవును", "NO" to "కాదు", "WATER" to "నీరు", "FOOD" to "ఆహారం", "PAIN" to "నొప్పి", "TOILET" to "టాయిలెట్",
            "MEDICINE" to "మందు", "SORRY" to "క్షమించండి", "STOP" to "ఆపండి", "HELLO" to "నమస్కారం",
            "← Back" to "← వెనక్కి", "Gesture Library" to "సంకేత లైబ్రరీ", "Pre-loaded" to "ముందే అందుబాటులో", "Your own" to "మీ స్వంత",
            "ISL DEFAULT GESTURES" to "ISL డిఫాల్ట్ సంకేతాలు", "YOUR PERSONAL GESTURES" to "మీ వ్యక్తిగత సంకేతాలు", "No personal gestures yet." to "ఇంకా వ్యక్తిగత సంకేతాలు లేవు.",
            "Tap Record Gesture to add your own!" to "మీ సంకేతాన్ని జోడించడానికి సంకేతాన్ని రికార్డ్ చేయండి నొక్కండి!", "RECORD NEW GESTURE" to "కొత్త సంకేతాన్ని రికార్డ్ చేయండి",
            "Word Video Mode" to "పద వీడియో మోడ్", "Letter / Number Mode" to "అక్షరం / సంఖ్య మోడ్", "ISL alphabet / number" to "ISL అక్షరం / సంఖ్య",
            "Samples collected" to "సేకరించిన నమూనాలు", "Start Recording" to "రికార్డింగ్ ప్రారంభించండి", "Get ready" to "సిద్ధంగా ఉండండి", "HOLD YOUR GESTURE NOW!" to "ఇప్పుడు మీ సంకేతాన్ని స్థిరంగా ఉంచండి!",
            "Recording" to "రికార్డింగ్ జరుగుతోంది", "frames saved" to "ఫ్రేమ్‌లు సేవ్ అయ్యాయి", "samples" to "నమూనాలు", "frames" to "ఫ్రేమ్‌లు",
            "Show the word…" to "పద సంకేతాన్ని చూపండి…", "Record a word first" to "ముందుగా ఒక పదాన్ని రికార్డ్ చేయండి", "No word samples saved" to "పద నమూనాలు సేవ్ కాలేదు",
            "Words will appear here as you gesture…" to "మీరు సంకేతం చేసినప్పుడు పదాలు ఇక్కడ కనిపిస్తాయి…", "Use Gesture" to "సంకేతాన్ని ఉపయోగించండి", "Camera · Speak" to "కెమెరా · మాట్లాడండి",
            "Train · Personalize" to "శిక్షణ · వ్యక్తిగతీకరణ", "Browse · Download · Share gestures" to "సంకేతాలను చూడండి · డౌన్‌లోడ్ · షేర్ చేయండి",
            "Community powered · Trust scored" to "కమ్యూనిటీ ఆధారితం · నమ్మక స్కోర్", "Gesture History" to "సంకేత చరిత్ర", "recognitions" to "గుర్తింపులు",
            "No history yet" to "ఇంకా చరిత్ర లేదు", "Go to Use Gesture and show" to "సంకేతాన్ని ఉపయోగించండి తెరిచి", "your hand to the camera" to "మీ చేతిని కెమెరాకు చూపండి",
            "Save Settings" to "సెట్టింగ్‌లను సేవ్ చేయండి", "Enter phone number" to "ఫోన్ నంబర్ నమోదు చేయండి", "Language" to "భాష", "Speech speed" to "మాట వేగం",
            "Minimum confidence to accept a gesture" to "సంకేతాన్ని అంగీకరించడానికి కనీస నమ్మకం", "ISL Default Gestures" to "ISL డిఫాల్ట్ సంకేతాలు",
            "Personal Gestures" to "వ్యక్తిగత సంకేతాలు", "Your own recorded gestures" to "మీరు రికార్డ్ చేసిన సంకేతాలు"
        )
    )

    private val extraTranslations = mapOf(
        HINDI to mapOf(
            "3-SOURCE GESTURE ECOSYSTEM" to "3-स्रोत संकेत प्रणाली", "QUICK ACTIONS" to "त्वरित क्रियाएँ", "NEW" to "नया", "SDG 9 · SDG 11" to "SDG 9 · SDG 11",
            "Deaf & Mute Communication" to "बधिर और मूक संचार", "For Deaf and Dumb Communication" to "बधिर और मूक लोगों के संचार के लिए", "Giving voice to silent hands" to "मूक हाथों को आवाज़ देना",
            "Fully offline · Free" to "पूरी तरह ऑफलाइन · निःशुल्क", "Show a gesture" to "संकेत दिखाएँ", "Phone speaks it" to "फोन इसे बोलता है", "gestures" to "संकेत",
            "QUICK ACTIONS" to "त्वरित क्रियाएँ", "Camera · Speak" to "कैमरा · बोलें", "Train · Personalize" to "प्रशिक्षण · व्यक्तिगत बनाएं", "Community Gestures" to "सामुदायिक संकेत",
            "History" to "इतिहास", "Settings" to "सेटिंग्स", "Browse · Download · Share gestures" to "संकेत देखें · डाउनलोड · साझा करें", "Personal" to "व्यक्तिगत", "Shared" to "साझा",
            "Suggested" to "सुझाए गए", "Smart AI" to "स्मार्ट AI", "Your own" to "आपके अपने", "ISL alphabet / number" to "ISL अक्षर / संख्या",
            "LANGUAGE" to "भाषा", "Output / Speech Language" to "आउटपुट / बोलने की भाषा", "Recognized words and speech use the selected language." to "पहचाने गए शब्द और आवाज़ चयनित भाषा का उपयोग करते हैं।",
            "SPEECH SETTINGS" to "वाणी सेटिंग्स", "Speech Speed" to "बोलने की गति", "Fast (2.0x)" to "तेज़ (2.0x)", "Slow (0.5x)" to "धीमा (0.5x)",
            "RECOGNITION SETTINGS" to "पहचान सेटिंग्स", "Confidence Threshold" to "विश्वास सीमा", "Minimum confidence to accept a gesture" to "संकेत स्वीकार करने के लिए न्यूनतम विश्वास",
            "GESTURE SOURCES" to "संकेत स्रोत", "ISL Default Gestures" to "ISL डिफ़ॉल्ट संकेत", "100 gesture library entries (35 trained classes + customizable library)" to "100 संकेत पुस्तकालय प्रविष्टियाँ (35 प्रशिक्षित वर्ग + अनुकूलन योग्य पुस्तकालय)",
            "Personal Gestures" to "व्यक्तिगत संकेत", "Your own recorded gestures" to "आपके द्वारा रिकॉर्ड किए गए संकेत", "No gestures recorded yet." to "अभी कोई संकेत रिकॉर्ड नहीं किया गया।",
            "Go to Record Gesture to add some!" to "कुछ जोड़ने के लिए संकेत रिकॉर्ड करें खोलें!", "Emergency Phone Number" to "आपातकालीन फोन नंबर", "SMS will be sent to this number in emergency" to "आपातकाल में इस नंबर पर SMS भेजा जाएगा",
            "My Gestures" to "मेरे संकेत", "SENTENCE" to "वाक्य", "🔊 Speak" to "🔊 बोलें", "🔤 Letters" to "🔤 अक्षर", "🗑 Clear" to "🗑 साफ़ करें",
            "🗑" to "🗑", "Record Gesture" to "संकेत रिकॉर्ड करें", "⏺  Start Recording" to "⏺  रिकॉर्डिंग शुरू करें", "Enter gesture name and press record" to "संकेत का अर्थ/नाम दर्ज करें और रिकॉर्ड दबाएँ",
            "Gesture name (e.g. WATER, HELP, PAIN)" to "संकेत का अर्थ/नाम (जैसे पानी, मदद, दर्द)", "Word Video Mode" to "शब्द वीडियो मोड", "Letter / Number Mode" to "अक्षर / संख्या मोड",
            "Custom Gesture" to "कस्टम संकेत", "Custom Word / Phrase" to "कस्टम शब्द / वाक्य", "Gesture meaning / word / phrase" to "संकेत का अर्थ / शब्द / वाक्य",
            "Record the meaning you want the phone to speak." to "वह अर्थ रिकॉर्ड करें जिसे आप फोन से बुलवाना चाहते हैं।"
        ),
        KANNADA to mapOf(
            "3-SOURCE GESTURE ECOSYSTEM" to "3-ಮೂಲ ಸಂಕೇತ ವ್ಯವಸ್ಥೆ", "QUICK ACTIONS" to "ತ್ವರಿತ ಕ್ರಿಯೆಗಳು", "NEW" to "ಹೊಸ", "SDG 9 · SDG 11" to "SDG 9 · SDG 11",
            "Deaf & Mute Communication" to "ಕಿವುಡ ಮತ್ತು ಮೂಕರ ಸಂವಹನ", "For Deaf and Dumb Communication" to "ಕಿವುಡ ಮತ್ತು ಮೂಕ ಜನರ ಸಂವಹನಕ್ಕಾಗಿ", "Giving voice to silent hands" to "ಮೌನ ಕೈಗಳಿಗೆ ಧ್ವನಿ ನೀಡುವುದು",
            "Fully offline · Free" to "ಸಂಪೂರ್ಣ ಆಫ್‌ಲೈನ್ · ಉಚಿತ", "Phone speaks it" to "ಫೋನ್ ಇದನ್ನು ಮಾತನಾಡುತ್ತದೆ", "gestures" to "ಸಂಕೇತಗಳು", "Community Gestures" to "ಸಮುದಾಯ ಸಂಕೇತಗಳು",
            "Browse · Download · Share gestures" to "ಸಂಕೇತಗಳನ್ನು ವೀಕ್ಷಿಸಿ · ಡೌನ್‌ಲೋಡ್ · ಹಂಚಿಕೊಳ್ಳಿ", "Personal" to "ವೈಯಕ್ತಿಕ", "Shared" to "ಹಂಚಿದ", "Suggested" to "ಸೂಚಿಸಿದ", "Smart AI" to "ಸ್ಮಾರ್ಟ್ AI", "Your own" to "ನಿಮ್ಮದೇ",
            "LANGUAGE" to "ಭಾಷೆ", "Output / Speech Language" to "ಔಟ್‌ಪುಟ್ / ಮಾತಿನ ಭಾಷೆ", "Recognized words and speech use the selected language." to "ಗುರುತಿಸಲಾದ ಪದಗಳು ಮತ್ತು ಧ್ವನಿ ಆಯ್ಕೆ ಮಾಡಿದ ಭಾಷೆಯನ್ನು ಬಳಸುತ್ತವೆ.",
            "SPEECH SETTINGS" to "ಮಾತಿನ ಸೆಟ್ಟಿಂಗ್‌ಗಳು", "Speech Speed" to "ಮಾತಿನ ವೇಗ", "Fast (2.0x)" to "ವೇಗ (2.0x)", "Slow (0.5x)" to "ನಿಧಾನ (0.5x)",
            "RECOGNITION SETTINGS" to "ಗುರುತಿಸುವಿಕೆ ಸೆಟ್ಟಿಂಗ್‌ಗಳು", "Confidence Threshold" to "ವಿಶ್ವಾಸ ಮಿತಿ", "GESTURE SOURCES" to "ಸಂಕೇತ ಮೂಲಗಳು",
            "100 gesture library entries (35 trained classes + customizable library)" to "100 ಸಂಕೇತ ಗ್ರಂಥಾಲಯ ನಮೂದುಗಳು (35 ತರಬೇತಿ ವರ್ಗಗಳು + ಕಸ್ಟಮೈಸ್ ಮಾಡಬಹುದಾದ ಗ್ರಂಥಾಲಯ)",
            "Personal Gestures" to "ವೈಯಕ್ತಿಕ ಸಂಕೇತಗಳು", "Your own recorded gestures" to "ನೀವು ದಾಖಲಿಸಿದ ಸಂಕೇತಗಳು", "No gestures recorded yet." to "ಇನ್ನೂ ಯಾವುದೇ ಸಂಕೇತ ದಾಖಲಿಸಲಾಗಿಲ್ಲ.",
            "Go to Record Gesture to add some!" to "ಸಂಕೇತ ಸೇರಿಸಲು ಸಂಕೇತ ದಾಖಲಿಸಿ ತೆರೆಯಿರಿ!", "Emergency Phone Number" to "ತುರ್ತು ಫೋನ್ ಸಂಖ್ಯೆ", "SMS will be sent to this number in emergency" to "ತುರ್ತು ಸಂದರ್ಭದಲ್ಲಿ ಈ ಸಂಖ್ಯೆಗೆ SMS ಕಳುಹಿಸಲಾಗುತ್ತದೆ",
            "My Gestures" to "ನನ್ನ ಸಂಕೇತಗಳು", "SENTENCE" to "ವಾಕ್ಯ", "🔊 Speak" to "🔊 ಮಾತನಾಡಿ", "🔤 Letters" to "🔤 ಅಕ್ಷರಗಳು", "🗑 Clear" to "🗑 ಅಳಿಸಿ",
            "Record Gesture" to "ಸಂಕೇತ ದಾಖಲಿಸಿ", "⏺  Start Recording" to "⏺  ದಾಖಲಿಸುವಿಕೆ ಪ್ರಾರಂಭಿಸಿ", "Enter gesture name and press record" to "ಸಂಕೇತದ ಅರ್ಥ/ಹೆಸರನ್ನು ನಮೂದಿಸಿ ಮತ್ತು ದಾಖಲಿಸಿ ಒತ್ತಿರಿ",
            "Gesture name (e.g. WATER, HELP, PAIN)" to "ಸಂಕೇತದ ಅರ್ಥ/ಹೆಸರು (ಉದಾ. ನೀರು, ಸಹಾಯ, ನೋವು)", "Custom Gesture" to "ಕಸ್ಟಮ್ ಸಂಕೇತ", "Custom Word / Phrase" to "ಕಸ್ಟಮ್ ಪದ / ವಾಕ್ಯ",
            "Gesture meaning / word / phrase" to "ಸಂಕೇತದ ಅರ್ಥ / ಪದ / ವಾಕ್ಯ", "Record the meaning you want the phone to speak." to "ಫೋನ್ ಮಾತನಾಡಬೇಕಾದ ಅರ್ಥವನ್ನು ದಾಖಲಿಸಿ."
        ),
        TELUGU to mapOf(
            "3-SOURCE GESTURE ECOSYSTEM" to "3-మూలాల సంకేత వ్యవస్థ", "QUICK ACTIONS" to "త్వరిత చర్యలు", "NEW" to "కొత్త", "SDG 9 · SDG 11" to "SDG 9 · SDG 11",
            "Deaf & Mute Communication" to "చెవిటి మరియు మూగవారి కమ్యూనికేషన్", "For Deaf and Dumb Communication" to "చెవిటి మరియు మూగవారి కమ్యూనికేషన్ కోసం", "Giving voice to silent hands" to "నిశ్శబ్ద చేతులకు స్వరం ఇవ్వడం",
            "Fully offline · Free" to "పూర్తిగా ఆఫ్‌లైన్ · ఉచితం", "Phone speaks it" to "ఫోన్ దీన్ని మాట్లాడుతుంది", "gestures" to "సంకేతాలు", "Community Gestures" to "కమ్యూనిటీ సంకేతాలు",
            "Browse · Download · Share gestures" to "సంకేతాలను చూడండి · డౌన్‌లోడ్ · షేర్ చేయండి", "Personal" to "వ్యక్తిగత", "Shared" to "షేర్ చేసిన", "Suggested" to "సూచించిన", "Smart AI" to "స్మార్ట్ AI", "Your own" to "మీ స్వంత",
            "LANGUAGE" to "భాష", "Output / Speech Language" to "అవుట్‌పుట్ / మాట భాష", "Recognized words and speech use the selected language." to "గుర్తించిన పదాలు మరియు మాటలు ఎంచుకున్న భాషను ఉపయోగిస్తాయి.",
            "SPEECH SETTINGS" to "మాట సెట్టింగ్‌లు", "Speech Speed" to "మాట వేగం", "Fast (2.0x)" to "వేగంగా (2.0x)", "Slow (0.5x)" to "నెమ్మదిగా (0.5x)",
            "RECOGNITION SETTINGS" to "గుర్తింపు సెట్టింగ్‌లు", "Confidence Threshold" to "నమ్మక పరిమితి", "GESTURE SOURCES" to "సంకేత మూలాలు",
            "100 gesture library entries (35 trained classes + customizable library)" to "100 సంకేత లైబ్రరీ ఎంట్రీలు (35 శిక్షణ పొందిన తరగతులు + అనుకూలీకరించగల లైబ్రరీ)",
            "Personal Gestures" to "వ్యక్తిగత సంకేతాలు", "Your own recorded gestures" to "మీరు రికార్డ్ చేసిన సంకేతాలు", "No gestures recorded yet." to "ఇంకా సంకేతాలు రికార్డ్ కాలేదు.",
            "Go to Record Gesture to add some!" to "సంకేతం జోడించడానికి సంకేతాన్ని రికార్డ్ చేయండి తెరవండి!", "Emergency Phone Number" to "అత్యవసర ఫోన్ నంబర్", "SMS will be sent to this number in emergency" to "అత్యవసర సమయంలో ఈ నంబర్‌కు SMS పంపబడుతుంది",
            "My Gestures" to "నా సంకేతాలు", "SENTENCE" to "వాక్యం", "🔊 Speak" to "🔊 మాట్లాడండి", "🔤 Letters" to "🔤 అక్షరాలు", "🗑 Clear" to "🗑 క్లియర్",
            "Record Gesture" to "సంకేతాన్ని రికార్డ్ చేయండి", "⏺  Start Recording" to "⏺  రికార్డింగ్ ప్రారంభించండి", "Enter gesture name and press record" to "సంకేతం అర్థం/పేరు నమోదు చేసి రికార్డ్ నొక్కండి",
            "Gesture name (e.g. WATER, HELP, PAIN)" to "సంకేతం అర్థం/పేరు (ఉదా. నీరు, సహాయం, నొప్పి)", "Custom Gesture" to "కస్టమ్ సంకేతం", "Custom Word / Phrase" to "కస్టమ్ పదం / వాక్యం",
            "Gesture meaning / word / phrase" to "సంకేతం అర్థం / పదం / వాక్యం", "Record the meaning you want the phone to speak." to "ఫోన్ మాట్లాడాలని మీరు కోరుకునే అర్థాన్ని రికార్డ్ చేయండి."
        )
    )

    fun selected(context: Context): String = context.getSharedPreferences(SettingsActivity.PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_LANGUAGE, ENGLISH) ?: ENGLISH

    private fun lookup(lang: String, text: String): String? {
        val map = translations[lang] ?: return null
        extraTranslations[lang]?.entries?.firstOrNull { it.key.equals(text, ignoreCase = true) }?.value?.let { return it }
        map.entries.firstOrNull { it.key.equals(text, ignoreCase = true) }?.value?.let { return it }
        return null
    }

    fun translate(context: Context, text: String): String {
        val lang = selected(context)
        if (lang == ENGLISH) return text
        lookup(lang, text)?.let { return it }
        return text.split(" ").joinToString(" ") { token ->
            lookup(lang, token) ?: token
        }
    }

    fun translateWhole(context: Context, text: String): String {
        val lang = selected(context)
        if (lang == ENGLISH) return text
        lookup(lang, text)?.let { return it }
        return text.split(" ").joinToString(" ") { token ->
            lookup(lang, token) ?: token
        }
    }

    fun localeFor(context: Context): Locale = when (selected(context)) {
        HINDI -> Locale("hi", "IN")
        KANNADA -> Locale("kn", "IN")
        TELUGU -> Locale("te", "IN")
        else -> Locale("en", "IN")
    }

    fun localizeTree(context: Context, root: View) {
        if (root is TextView) {
            val original = originalText.getOrPut(root) { root.text?.toString() ?: "" }
            if (original.isNotBlank()) root.text = translateWhole(context, original)
            val hint = originalHints.getOrPut(root) { root.hint?.toString() ?: "" }
            if (hint.isNotBlank()) root.hint = translateWhole(context, hint)
        }
        if (root is TextInputLayout) {
            val hint = originalHints.getOrPut(root) { root.hint?.toString() ?: "" }
            if (hint.isNotBlank()) root.hint = translateWhole(context, hint)
        }
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) localizeTree(context, root.getChildAt(i))
        }
    }

    fun translated(context: Context, text: String): String = translateWhole(context, text)

}
