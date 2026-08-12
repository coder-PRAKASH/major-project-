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
        return if (location != null) {
            "🚨 EMERGENCY ALERT from SilentSpeak!\n" +
                    "A deaf/mute person needs immediate help!\n" +
                    "Location: https://maps.google.com/?q=" +
                    "${location.latitude},${location.longitude}\n" +
                    "Please respond immediately!"
        } else {
            "🚨 EMERGENCY ALERT from SilentSpeak!\n" +
                    "A deaf/mute person needs immediate help!\n" +
                    "Location not available.\n" +
                    "Please respond immediately!"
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