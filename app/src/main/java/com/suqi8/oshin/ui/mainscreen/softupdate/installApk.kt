package com.suqi8.oshin.ui.mainscreen.softupdate

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import com.suqi8.oshin.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

/**
 * Hardened fork: always use PackageInstaller / system installer via FileProvider.
 * Root `pm install` path removed (no arbitrary su install commands).
 */
@SuppressLint("QueryPermissionsNeeded")
fun installApk(
    context: Context,
    apkFile: File,
    launcher: ActivityResultLauncher<Intent>,
    scope: CoroutineScope
) {
    val TAG = "InstallApk"
    Log.d(TAG, "开始安装流程 (PackageInstaller): ${apkFile.absolutePath}")
    scope.launch(Dispatchers.Main) {
        fallbackInstall(context, apkFile, launcher)
    }
}

fun fallbackInstall(
    context: Context,
    apkFile: File,
    launcher: ActivityResultLauncher<Intent>
) {
    val TAG = "FallbackInstall"
    Log.d(TAG, "开始系统安装器安装: ${apkFile.absolutePath}")
    try {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            apkFile
        )
        Log.d(TAG, "生成 Content URI: $uri")

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        launcher.launch(intent)
    } catch (e: Exception) {
        Log.e(TAG, "启动安装 Intent 失败", e)
        Toast.makeText(
            context,
            context.getString(R.string.install_error_fallback, e.message ?: ""),
            Toast.LENGTH_SHORT
        ).show()
    }
}
