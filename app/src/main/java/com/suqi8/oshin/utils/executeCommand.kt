package com.suqi8.oshin.utils

import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

/**
 * Whitelisted root operations only. Arbitrary shell strings are rejected.
 * Hardened fork: no open-ended `su -c <user string>`.
 * CPU frequency toys and device-name writes were removed to shrink root attack surface.
 */
sealed class AllowedRootCommand {
    data object PingRoot : AllowedRootCommand()
    data object KernelSuVersion : AllowedRootCommand()
    data object MagiskVersion : AllowedRootCommand()
    data object KillSystemUi : AllowedRootCommand()
    data object Reboot : AllowedRootCommand()
    data object ReadBatterySysfs : AllowedRootCommand()

    data class KillPackage(val packageName: String) : AllowedRootCommand()

    fun toShellOrNull(): String? = when (this) {
        PingRoot -> "echo Connected"
        KernelSuVersion -> "/data/adb/ksud -V"
        MagiskVersion -> "magisk -v"
        KillSystemUi -> "killall com.android.systemui"
        Reboot -> "reboot"
        ReadBatterySysfs -> """
            echo "charge_full=$(cat /sys/class/oplus_chg/battery/charge_full 2>/dev/null)"
            echo "charge_counter=$(cat /sys/class/power_supply/battery/charge_counter 2>/dev/null)"
            echo "fcc=$(cat /sys/class/oplus_chg/battery/battery_fcc 2>/dev/null)"
            echo "soh=$(cat /sys/class/oplus_chg/battery/battery_soh 2>/dev/null)"
            echo "cc=$(cat /sys/class/oplus_chg/battery/battery_cc 2>/dev/null)"
            echo "charge_full_design=$(cat /sys/class/power_supply/battery/charge_full_design 2>/dev/null)"
            echo "health=$(cat /sys/class/power_supply/battery/health 2>/dev/null)"
            echo "chip_soc=$(cat /sys/class/oplus_chg/battery/chip_soc 2>/dev/null)"
        """.trimIndent()
        is KillPackage -> {
            if (!PACKAGE_NAME_REGEX.matches(packageName)) null
            else "pkill -f $packageName"
        }
    }

    private companion object {
        val PACKAGE_NAME_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
    }
}

/**
 * Executes a whitelisted root command via `su -c`.
 * Returns stdout on success, or empty string on rejection / failure.
 */
fun executeCommand(command: AllowedRootCommand): String {
    val shell = command.toShellOrNull()
    if (shell == null) {
        Log.w(com.suqi8.oshin.TAG, "Rejected non-whitelisted or invalid root command: $command")
        return ""
    }

    var process: Process? = null
    val outputStringBuilder = StringBuilder()
    val errorStringBuilder = StringBuilder()
    var exitCode = -1

    try {
        Log.d(com.suqi8.oshin.TAG, "Executing whitelisted su command: $command")
        process = Runtime.getRuntime().exec(arrayOf("su", "-c", shell))

        BufferedReader(InputStreamReader(process.inputStream)).use { reader ->
            reader.forEachLine { outputStringBuilder.append(it).append("\n") }
        }

        BufferedReader(InputStreamReader(process.errorStream)).use { reader ->
            reader.forEachLine { errorStringBuilder.append(it).append("\n") }
        }

        val finished = process.waitFor(1, TimeUnit.MINUTES)

        if (finished) {
            exitCode = process.exitValue()
            Log.d(com.suqi8.oshin.TAG, "Command finished with exit code: $exitCode")
            val errorOutput = errorStringBuilder.toString().trim()
            if (errorOutput.isNotEmpty()) {
                Log.e(com.suqi8.oshin.TAG, "Command stderr:\n$errorOutput")
            }
        } else {
            Log.e(com.suqi8.oshin.TAG, "Command timed out: $command")
            process.destroy()
            return ""
        }
    } catch (e: Exception) {
        Log.e(com.suqi8.oshin.TAG, "executeCommand failed for: $command", e)
        process?.destroy()
        return ""
    } finally {
        process?.destroy()
    }

    return outputStringBuilder.toString().trim()
}
