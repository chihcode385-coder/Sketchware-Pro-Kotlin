package <?package_name?>

import android.content.Context
import android.content.Intent
import android.util.Log
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader

import <?class_name_package?>.<?class_name?>

/**
 * This class provides a mechanism to read and broadcast logcat messages to a designated receiver.
 * It utilizes a dedicated thread to continuously read logcat output and send it via a broadcast intent.
 *
 * Usage:
 * - Call `SketchLogger.startLogging()` to begin logging.
 * - Call `SketchLogger.stopLogging()` to stop logging.
 * - Use `SketchLogger.broadcastLog(String)` to manually send a debug log message.
 */
object SketchLogger {
    @Volatile
    private var isRunning = false

    private val loggerThread = object : Thread() {
        override fun run() {
            isRunning = true

            try {
                Runtime.getRuntime().exec("logcat -c")
                val process = Runtime.getRuntime().exec("logcat")

                process.inputStream.bufferedReader().use { bufferedReader ->
                    var logTxt = bufferedReader.readLine()
                    while (isRunning && logTxt != null) {
                        broadcastLog(logTxt)
                        logTxt = bufferedReader.readLine()
                    }

                    if (isRunning) {
                        broadcastLog("Logger got killed. Restarting.")
                        startLogging()
                    } else {
                        broadcastLog("Logger stopped.")
                    }
                }
            } catch (e: IOException) {
                broadcastLog(e.message ?: "")
            }
        }
    }

    @Synchronized
    @JvmStatic
    fun startLogging() {
        if (!isRunning) {
            loggerThread.start()
        } else {
            broadcastLog("Logger already running")
        }
    }

    @Synchronized
    @JvmStatic
    fun stopLogging() {
        if (isRunning) {
            isRunning = false
            broadcastLog("Stopping logger by user request.")
        } else {
            broadcastLog("Logger not running")
        }
    }

    @JvmStatic
    fun broadcastLog(log: String) {
        val context = <?class_name?>.getContext() ?: return

        val intent = Intent()
        intent.action = "pro.sketchware.ACTION_NEW_DEBUG_LOG"
        intent.putExtra("log", log)
        intent.putExtra("packageName", context.packageName)
        context.sendBroadcast(intent)
    }
}
