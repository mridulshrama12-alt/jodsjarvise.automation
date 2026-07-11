package com.jarvislite.assistant.core

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.Settings
import android.telephony.SmsManager

object ActionExecutor {

    /** Executes the parsed command and returns a short string to speak back to the user. */
    fun execute(context: Context, cmd: ParsedCommand): String {
        return try {
            when (cmd.action) {
                "CALL" -> doCall(context, cmd.target)
                "SMS" -> doSms(context, cmd.target, cmd.message)
                "OPEN_APP" -> doOpenApp(context, cmd.target)
                "WEB_SEARCH" -> doWebSearch(context, cmd.target)
                "ALARM" -> doAlarm(context, cmd.time)
                "FLASHLIGHT" -> doFlashlight(context, cmd.target)
                "WIFI" -> doWifi(context)
                "CHAT" -> cmd.message ?: "Okay."
                else -> "I'm not sure how to do that yet."
            }
        } catch (e: SecurityException) {
            "I need permission to do that. Please grant it in app settings."
        } catch (e: Exception) {
            "Something went wrong: ${e.message}"
        }
    }

    private fun doCall(context: Context, target: String?): String {
        if (target.isNullOrBlank()) return "Who should I call?"
        val number = if (target.any { it.isDigit() }) target else lookupContactNumber(context, target)
        return if (number != null) {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Calling $target."
        } else {
            "I couldn't find a contact named \"$target\". Add a number instead, or check the contact exists."
        }
    }

    private fun doSms(context: Context, target: String?, message: String?): String {
        if (target.isNullOrBlank()) return "Who should I text?"
        val number = if (target.any { it.isDigit() }) target else lookupContactNumber(context, target)
        if (number == null) {
            return "I couldn't find a contact named \"$target\". Add a number instead, or check the contact exists."
        }
        val smsManager = context.getSystemService(SmsManager::class.java)
        smsManager.sendTextMessage(number, null, message ?: "", null, null)
        return "Message sent to $target."
    }

    /** Looks up a phone number for a contact by display name. Requires READ_CONTACTS permission. */
    private fun lookupContactNumber(context: Context, name: String): String? {
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("%$name%")

        context.contentResolver.query(uri, projection, selection, selectionArgs, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                return cursor.getString(numberIndex)
            }
        }
        return null
    }

    private fun doOpenApp(context: Context, target: String?): String {
        if (target.isNullOrBlank()) return "Which app should I open?"
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)
        val match = apps.firstOrNull {
            pm.getApplicationLabel(it).toString().contains(target, ignoreCase = true)
        }
        return if (match != null) {
            val launchIntent = pm.getLaunchIntentForPackage(match.packageName)
            if (launchIntent != null) {
                context.startActivity(launchIntent)
                "Opening ${pm.getApplicationLabel(match)}."
            } else "Found $target but couldn't launch it."
        } else "I couldn't find an app called $target."
    }

    private fun doWebSearch(context: Context, target: String?): String {
        if (target.isNullOrBlank()) return "What should I search for?"
        val intent = Intent(Intent.ACTION_WEB_SEARCH)
        intent.putExtra("query", target)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return "Searching for $target."
    }

    private fun doAlarm(context: Context, time: String?): String {
        if (time.isNullOrBlank()) return "What time should the alarm be?"
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return "I didn't understand that time."
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        return "Alarm set for $time."
    }

    private fun doFlashlight(context: Context, target: String?): String {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.firstOrNull() ?: return "No flashlight found."
        val turnOn = target?.equals("on", ignoreCase = true) ?: true
        cameraManager.setTorchMode(cameraId, turnOn)
        return if (turnOn) "Flashlight on." else "Flashlight off."
    }

    private fun doWifi(context: Context): String {
        // Direct programmatic WiFi toggling is restricted since Android 10.
        // We open the WiFi settings panel so the user can flip it in one tap.
        val intent = Intent(Settings.Panel.ACTION_WIFI)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        return "Opening WiFi settings."
    }
}
