package com.gesture.major1

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.telephony.SmsManager
import android.widget.Toast
import androidx.core.content.ContextCompat

class EmergencyManager(private val context: Context) {

    companion object {
        const val EMERGENCY_GESTURE = "EMERGENCY"
    }

    fun triggerEmergency() {
        val prefs = SettingsActivity.getPrefs(context)
        val number = prefs.getString(
            SettingsActivity.KEY_EMERGENCY_NUMBER, ""
        ) ?: ""

        if (number.isEmpty()) {
            Toast.makeText(
                context,
                "⚠️ No emergency contact saved!\nGo to Settings to add one.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val location = getLastLocation()
        val message = buildMessage(location)

        sendSMS(number, message)
    }

    private fun buildMessage(location: Location?): String {
        val lang = LanguageManager.selected(context)
        val head = when (lang) {
            LanguageManager.HINDI -> "🚨 SILENTSPEAK आपातकालीन संदेश!"
            LanguageManager.KANNADA -> "🚨 SILENTSPEAK ತುರ್ತು ಸಂದೇಶ!"
            LanguageManager.TELUGU -> "🚨 SILENTSPEAK అత్యవసర సందేశం!"
            else -> "🚨 EMERGENCY ALERT from SilentSpeak!"
        }
        val help = when (lang) {
            LanguageManager.HINDI -> "तुरंत सहायता की आवश्यकता है।"
            LanguageManager.KANNADA -> "ತಕ್ಷಣ ಸಹಾಯ ಅಗತ್ಯವಿದೆ."
            LanguageManager.TELUGU -> "వెంటనే సహాయం అవసరం."
            else -> "A user needs immediate help."
        }
        val please = when (lang) {
            LanguageManager.HINDI -> "कृपया तुरंत सहायता करें!"
            LanguageManager.KANNADA -> "ದಯವಿಟ್ಟು ತಕ್ಷಣ ಸಹಾಯ ಮಾಡಿ!"
            LanguageManager.TELUGU -> "దయచేసి వెంటనే సహాయం చేయండి!"
            else -> "Please respond immediately!"
        }
        return if (location != null) {
            "$head\n$help\nLocation: https://maps.google.com/?q=${location.latitude},${location.longitude}\n$please"
        } else {
            "$head\n$help\nLocation unavailable.\n$please"
        }
    }

    private fun sendSMS(number: String, message: String) {
        try {
            if (ContextCompat.checkSelfPermission(
                    context, Manifest.permission.SEND_SMS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                val smsManager = SmsManager.getDefault()
                // Split message if too long
                val parts = smsManager.divideMessage(message)
                smsManager.sendMultipartTextMessage(
                    number, null, parts, null, null
                )
                Toast.makeText(
                    context,
                    "🚨 Emergency SMS sent to $number",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    context,
                    "SMS permission not granted!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Failed to send SMS: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun getLastLocation(): Location? {
        return try {
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                val locationManager = context
                    .getSystemService(Context.LOCATION_SERVICE)
                        as LocationManager

                locationManager.getLastKnownLocation(
                    LocationManager.GPS_PROVIDER
                ) ?: locationManager.getLastKnownLocation(
                    LocationManager.NETWORK_PROVIDER
                )
            } else null
        } catch (e: Exception) {
            null
        }
    }
}