package com.example.device

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import com.example.model.SupportedApp
import java.io.BufferedReader
import java.io.InputStreamReader

object DeviceBridge {

    data class DeviceTelemetry(
        val batteryPct: Int,
        val isCharging: Boolean,
        val tempCelsius: Float,
        val networkLabel: String,
        val isOnline: Boolean,
        val torchAvailable: Boolean
    )

    fun readDeviceTelemetry(context: Context): DeviceTelemetry {
        val batteryIntent = try {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        } catch (_: Exception) {
            null
        }
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val rawTemp = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        val tempCelsius = rawTemp / 10f

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNet = cm?.activeNetwork
        val caps = if (activeNet != null) cm.getNetworkCapabilities(activeNet) else null
        val isOnline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val networkLabel = when {
            caps == null || !isOnline -> "Offline"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi + VPN"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi Online"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Mobile Data"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Connected"
        }

        val torchAvailable = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        return DeviceTelemetry(
            batteryPct = batteryPct,
            isCharging = isCharging,
            tempCelsius = tempCelsius,
            networkLabel = networkLabel,
            isOnline = isOnline,
            torchAvailable = torchAvailable
        )
    }

    fun setTorchEnabled(context: Context, enabled: Boolean): Boolean {
        return try {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
            val torchCameraId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val facing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && facing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull { id ->
                cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            cm.setTorchMode(torchCameraId, enabled)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun showSystemVolumePanel(context: Context): Boolean {
        return try {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
            audio.adjustVolume(AudioManager.ADJUST_SAME, AudioManager.FLAG_SHOW_UI)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun isAppInstalled(context: Context, packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        return context.packageManager.getLaunchIntentForPackage(packageName) != null
    }

    fun shareText(context: Context, text: String, chooserTitle: String = "Share with Anaya") {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareToAppOrFallback(context: Context, packageName: String, text: String): Boolean {
        val specific = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            setPackage(packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(specific)
            true
        } catch (_: Exception) {
            shareText(context, text)
            false
        }
    }

    fun sharePostWithMedia(
        context: Context,
        text: String,
        mediaUri: Uri?,
        targetApp: SupportedApp? = null
    ): Boolean {
        if (mediaUri == null) {
            val pkg = targetApp?.packageName
            return if (!pkg.isNullOrBlank()) {
                shareToAppOrFallback(context, pkg, text)
            } else {
                shareText(context, text, "Upload / Share Post")
                true
            }
        }
        val mime = context.contentResolver.getType(mediaUri) ?: "image/*"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, mediaUri)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            targetApp?.packageName?.let { setPackage(it) }
        }
        return try {
            if (targetApp?.packageName != null) {
                context.startActivity(intent)
            } else {
                val chooser = Intent.createChooser(intent, "Upload Post & Media").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(chooser)
            }
            true
        } catch (_: Exception) {
            val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                type = mime
                putExtra(Intent.EXTRA_STREAM, mediaUri)
                putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(fallbackIntent, "Upload Post & Media").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                context.startActivity(chooser)
            } catch (_: Exception) {
                shareText(context, text)
            }
            false
        }
    }

    fun launchSupportedApp(context: Context, app: SupportedApp): Boolean {
        if (!app.settingsAction.isNullOrBlank()) {
            return openSettingsScreen(context, app.settingsAction)
        }
        val pkg = app.packageName
        if (!pkg.isNullOrBlank()) {
            return launchAppOrUrl(context, pkg, app.fallbackUrl)
        }
        if (app.fallbackUrl.isNotBlank()) {
            openUrl(context, app.fallbackUrl)
        }
        return false
    }

    fun launchAppOrUrl(context: Context, packageName: String, fallbackUrl: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        } else {
            if (fallbackUrl.isNotBlank()) {
                openUrl(context, fallbackUrl)
            }
            false
        }
    }

    fun openUrl(context: Context, url: String): Boolean {
        val raw = url.trim()
        if (raw.isEmpty()) return false
        val normalized = when {
            raw.startsWith("http://", ignoreCase = true) ||
                raw.startsWith("https://", ignoreCase = true) ||
                raw.startsWith("mailto:", ignoreCase = true) -> raw
            raw.startsWith("localhost", ignoreCase = true) ||
                raw.startsWith("127.0.0.1") ||
                raw.startsWith("192.168.") ||
                raw.startsWith("10.") -> "http://$raw"
            else -> "https://$raw"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    const val TERMUX_RUN_COMMAND_PERMISSION = "com.termux.permission.RUN_COMMAND"
    const val TERMUX_HOME = "/data/data/com.termux/files/home"
    const val TERMUX_PROJECTS_DIR = "/data/data/com.termux/files/home/anaya-apps"

    fun hasTermuxCommandPermission(context: Context): Boolean =
        androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            TERMUX_RUN_COMMAND_PERMISSION
        ) == PackageManager.PERMISSION_GRANTED

    enum class TermuxDispatchResult {
        SENT_TO_TERMUX_SERVICE,
        PERMISSION_REQUIRED_COPIED_AND_OPENED,
        COPIED_AND_OPENED_TERMUX,
        COPIED_AND_OPENED_INSTALL_PAGE,
        EMPTY_COMMAND
    }

    fun extractShellScript(rawText: String): String {
        val normalized = rawText.replace("\r\n", "\n").replace('\r', '\n').trim()
        if (normalized.isEmpty()) return ""

        val fencedRegex = Regex("```(?:bash|sh|shell|zsh)?\\s*\\n([\\s\\S]*?)```", RegexOption.IGNORE_CASE)
        val matches = fencedRegex.findAll(normalized).map { it.groupValues[1].trim() }.filter { it.isNotEmpty() }.toList()
        if (matches.isNotEmpty()) {
            return matches.joinToString("\n\n")
        }

        return normalized
    }

    fun buildTermuxOneClickSetupScript(): String = """
        #!/data/data/com.termux/files/usr/bin/bash
        set -e
        mkdir -p ~/.termux ~/.android ~/anaya-apps
        touch ~/.termux/termux.properties
        if grep -qE '^#?\s*allow-external-apps' ~/.termux/termux.properties; then
          sed -i 's/^#*\s*allow-external-apps.*/allow-external-apps = true/' ~/.termux/termux.properties
        else
          echo 'allow-external-apps = true' >> ~/.termux/termux.properties
        fi
        termux-reload-settings || true
        pkg update -y && pkg upgrade -y
        pkg install -y git python nodejs-lts openjdk-17 gradle aapt2 gh openssh
        termux-setup-storage || true
        if [ ! -f ~/.android/debug.keystore ]; then
          keytool -genkeypair -v -keystore ~/.android/debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
        fi
        SHA1=${'$'}(keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android 2>/dev/null | grep -m1 'SHA1:' | sed 's/.*SHA1:\s*//')
        SHA256=${'$'}(keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android 2>/dev/null | grep -m1 'SHA256:' | sed 's/.*SHA256:\s*//')
        {
          echo "Termux Permanent Debug Keystore (~/.android/debug.keystore)"
          echo "SHA1=${'$'}SHA1"
          echo "SHA256=${'$'}SHA256"
        } > ~/anaya-apps/GOOGLE_LOGIN_SHA.txt
        echo ""
        echo "✅ Anaya Termux Ultra Dev Stack is ready in ~/anaya-apps!"
        echo "🔑 Permanent Termux Debug SHA-1 (for Firebase Google Login): ${'$'}SHA1"
        echo "📄 Saved to ~/anaya-apps/GOOGLE_LOGIN_SHA.txt"
    """.trimIndent()

    fun buildTermuxApkGoogleAuthScript(): String = """
        #!/data/data/com.termux/files/usr/bin/bash
        set -e
        echo "=== Anaya Termux ARM64 APK + Google Login Builder ==="
        command -v java >/dev/null 2>&1 && command -v gradle >/dev/null 2>&1 && command -v aapt2 >/dev/null 2>&1 || pkg install -y git openjdk-17 gradle aapt2

        # 1. Ensure permanent debug.keystore so SHA-1 never changes across builds
        mkdir -p ~/.android ~/anaya-apps
        if [ ! -f "./debug.keystore" ]; then
          if [ ! -f ~/.android/debug.keystore ]; then
            keytool -genkeypair -v -keystore ~/.android/debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
          fi
          cp ~/.android/debug.keystore ./debug.keystore
          echo "✅ Linked ~/.android/debug.keystore -> ./debug.keystore"
        fi

        # 2. Extract exact SHA-1 & SHA-256 for Firebase Google Sign-In
        SHA1=${'$'}(keytool -list -v -keystore ./debug.keystore -alias androiddebugkey -storepass android -keypass android 2>/dev/null | grep -m1 'SHA1:' | sed 's/.*SHA1:\s*//')
        SHA256=${'$'}(keytool -list -v -keystore ./debug.keystore -alias androiddebugkey -storepass android -keypass android 2>/dev/null | grep -m1 'SHA256:' | sed 's/.*SHA256:\s*//')
        SHA1_HEX=${'$'}(echo "${'$'}SHA1" | tr -d ':' | tr '[:upper:]' '[:lower:]')
        echo "🔑 APK Signing SHA-1:   ${'$'}SHA1"
        echo "🔑 APK Signing SHA-256: ${'$'}SHA256"
        printf "SHA1=%s\nSHA256=%s\n" "${'$'}SHA1" "${'$'}SHA256" > ~/anaya-apps/GOOGLE_LOGIN_SHA.txt
        command -v termux-clipboard-set >/dev/null 2>&1 && printf "%s" "${'$'}SHA1" | termux-clipboard-set || true

        # 3. Verify Google Sign-In config in app/google-services.json
        if [ -f "app/google-services.json" ]; then
          if grep -qi "${'$'}SHA1_HEX" app/google-services.json; then
            echo "✅ Google Login SHA-1 matches app/google-services.json!"
          else
            echo "⚠️  Google Login Notice: Add this SHA-1 in Firebase Console -> Project Settings -> Android App, then update app/google-services.json:"
            echo "    ${'$'}SHA1"
            echo "    https://console.firebase.google.com/project/_/settings/general"
          fi
        else
          echo "⚠️  app/google-services.json missing — Google Sign-In requires google-services.json in app/."
        fi

        # 4. Auto-configure Android SDK path if present in Termux
        if [ ! -f "local.properties" ]; then
          for SDK_CANDIDATE in "${'$'}ANDROID_HOME" "${'$'}ANDROID_SDK_ROOT" "${'$'}HOME/android-sdk" "/data/data/com.termux/files/usr/opt/android-sdk"; do
            if [ -n "${'$'}SDK_CANDIDATE" ] && [ -d "${'$'}SDK_CANDIDATE" ]; then
              echo "sdk.dir=${'$'}SDK_CANDIDATE" > local.properties
              echo "✅ Configured local.properties -> ${'$'}SDK_CANDIDATE"
              break
            fi
          done
        fi

        # 5. Build Debug APK with Termux ARM64 aapt2 override
        AAPT2_BIN="${'$'}(command -v aapt2 || true)"
        if [ -f "./gradlew" ]; then
          chmod +x ./gradlew
          if [ -n "${'$'}AAPT2_BIN" ]; then
            ./gradlew assembleDebug -Pandroid.aapt2FromMavenOverride="${'$'}AAPT2_BIN"
          else
            ./gradlew assembleDebug
          fi
        elif [ -f "build.gradle.kts" ] || [ -f "build.gradle" ]; then
          if [ -n "${'$'}AAPT2_BIN" ]; then
            gradle assembleDebug -Pandroid.aapt2FromMavenOverride="${'$'}AAPT2_BIN"
          else
            gradle assembleDebug
          fi
        else
          echo "ℹ️ No Gradle project in current folder — cd into your Android project folder first and re-run!"
          exit 0
        fi

        echo ""
        echo "✅ APK Built Successfully!"
        ls -lh app/build/outputs/apk/debug/*.apk 2>/dev/null || find . -name "*-debug.apk" -maxdepth 6
    """.trimIndent()

    fun buildBulletproofTermuxScript(blueprint: com.example.model.GeneratedAppBlueprint): String {
        val slug = blueprint.appName
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "anaya_project" }

        val sb = StringBuilder()
        sb.appendLine("#!/data/data/com.termux/files/usr/bin/bash")
        sb.appendLine("set -e")
        sb.appendLine("mkdir -p \"\$HOME/anaya-apps/$slug\"")
        sb.appendLine("cd \"\$HOME/anaya-apps/$slug\"")
        sb.appendLine()

        // Ensure runtime toolchain packages exist for the target stack
        when (blueprint.stack) {
            com.example.model.AppStack.PYTHON_TERMUX -> {
                sb.appendLine("command -v python >/dev/null 2>&1 || pkg install -y python git")
            }
            com.example.model.AppStack.NODE_API -> {
                sb.appendLine("command -v node >/dev/null 2>&1 || pkg install -y nodejs-lts git")
            }
            com.example.model.AppStack.ANDROID_KOTLIN -> {
                sb.appendLine("if ! command -v java >/dev/null 2>&1 || ! command -v gradle >/dev/null 2>&1; then")
                sb.appendLine("  pkg install -y openjdk-17 gradle aapt2 git")
                sb.appendLine("fi")
            }
            com.example.model.AppStack.WEB_LIVE,
            com.example.model.AppStack.FIREBASE_FULLSTACK,
            com.example.model.AppStack.SUPABASE_FULLSTACK -> {
                sb.appendLine("if ! command -v python >/dev/null 2>&1 && ! command -v node >/dev/null 2>&1; then")
                sb.appendLine("  pkg install -y python nodejs-lts git")
                sb.appendLine("fi")
            }
        }
        sb.appendLine()

        if (blueprint.files.isNotEmpty()) {
            blueprint.files.forEachIndexed { idx, file ->
                val cleanRelPath = file.path
                    .replace('\\', '/')
                    .trimStart('/')
                    .split('/')
                    .filter { it.isNotBlank() && it != "." && it != ".." }
                    .joinToString("/")
                    .ifBlank { "file_$idx.txt" }
                val normalizedCode = file.code.replace("\r\n", "\n").replace('\r', '\n')
                var eofTag = "__ANAYA_EOF_${idx}__"
                while (normalizedCode.contains(eofTag)) {
                    eofTag += "_X"
                }
                val safePathArg = cleanRelPath.replace("'", "'\"'\"'")
                sb.appendLine("mkdir -p \"\$(dirname '$safePathArg')\"")
                sb.appendLine("cat << '$eofTag' > '$safePathArg'")
                sb.appendLine(normalizedCode.trimEnd('\n'))
                sb.appendLine(eofTag)
                sb.appendLine()
            }

            // Ensure liveWebPreviewHtml is also runnable locally as index.html when missing
            val hasIndexHtml = blueprint.files.any { it.path.endsWith("index.html", ignoreCase = true) }
            if (!hasIndexHtml && blueprint.liveWebPreviewHtml.isNotBlank()) {
                val htmlCode = blueprint.liveWebPreviewHtml.replace("\r\n", "\n").replace('\r', '\n')
                var htmlEof = "__ANAYA_HTML_EOF__"
                while (htmlCode.contains(htmlEof)) htmlEof += "_X"
                sb.appendLine("cat << '$htmlEof' > 'index.html'")
                sb.appendLine(htmlCode.trimEnd('\n'))
                sb.appendLine(htmlEof)
                sb.appendLine()
            }

            when (blueprint.stack) {
                com.example.model.AppStack.PYTHON_TERMUX -> {
                    val reqFile = blueprint.files.firstOrNull { it.path.endsWith("requirements.txt", ignoreCase = true) }
                    val pyEntry = blueprint.files.firstOrNull {
                        it.path.endsWith("main.py", ignoreCase = true) ||
                            it.path.endsWith("app.py", ignoreCase = true) ||
                            it.path.endsWith("bot.py", ignoreCase = true)
                    } ?: blueprint.files.firstOrNull { it.path.endsWith(".py", ignoreCase = true) }
                    if (reqFile != null) {
                        sb.appendLine("pip install -r '${reqFile.path.trimStart('/')}' || true")
                    }
                    if (pyEntry != null) {
                        sb.appendLine("python '${pyEntry.path.trimStart('/')}'")
                    } else {
                        sb.appendLine("ls -la")
                    }
                }
                com.example.model.AppStack.NODE_API -> {
                    val hasPkgJson = blueprint.files.any { it.path.endsWith("package.json", ignoreCase = true) }
                    val jsEntry = blueprint.files.firstOrNull {
                        it.path.endsWith("server.js", ignoreCase = true) ||
                            it.path.endsWith("index.js", ignoreCase = true) ||
                            it.path.endsWith("app.js", ignoreCase = true)
                    } ?: blueprint.files.firstOrNull { it.path.endsWith(".js", ignoreCase = true) }
                    if (hasPkgJson) {
                        sb.appendLine("npm install")
                        sb.appendLine("npm start || node '${jsEntry?.path?.trimStart('/') ?: "index.js"}'")
                    } else if (jsEntry != null) {
                        sb.appendLine("node '${jsEntry.path.trimStart('/')}'")
                    }
                }
                com.example.model.AppStack.ANDROID_KOTLIN -> {
                    sb.appendLine("mkdir -p ~/.android")
                    sb.appendLine("if [ ! -f \"./debug.keystore\" ]; then")
                    sb.appendLine("  if [ ! -f ~/.android/debug.keystore ]; then")
                    sb.appendLine("    keytool -genkeypair -v -keystore ~/.android/debug.keystore -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname \"CN=Android Debug,O=Android,C=US\"")
                    sb.appendLine("  fi")
                    sb.appendLine("  cp ~/.android/debug.keystore ./debug.keystore")
                    sb.appendLine("fi")
                    sb.appendLine("SHA1=\$(keytool -list -v -keystore ./debug.keystore -alias androiddebugkey -storepass android -keypass android 2>/dev/null | grep -m1 'SHA1:' | sed 's/.*SHA1:\\s*//')")
                    sb.appendLine("SHA256=\$(keytool -list -v -keystore ./debug.keystore -alias androiddebugkey -storepass android -keypass android 2>/dev/null | grep -m1 'SHA256:' | sed 's/.*SHA256:\\s*//')")
                    sb.appendLine("echo \"🔑 Termux Signing SHA-1 (for Firebase Google Login): \$SHA1\"")
                    sb.appendLine("echo \"🔑 Termux Signing SHA-256: \$SHA256\"")
                    sb.appendLine("printf \"SHA1=%s\\nSHA256=%s\\n\" \"\$SHA1\" \"\$SHA256\" > GOOGLE_LOGIN_SHA.txt")
                    sb.appendLine("if [ ! -f \"local.properties\" ]; then")
                    sb.appendLine("  for SDK_DIR in \"\$ANDROID_HOME\" \"\$ANDROID_SDK_ROOT\" \"\$HOME/android-sdk\" \"/data/data/com.termux/files/usr/opt/android-sdk\"; do")
                    sb.appendLine("    if [ -n \"\$SDK_DIR\" ] && [ -d \"\$SDK_DIR\" ]; then echo \"sdk.dir=\$SDK_DIR\" > local.properties; break; fi")
                    sb.appendLine("  done")
                    sb.appendLine("fi")
                    sb.appendLine("AAPT2_BIN=\"\$(command -v aapt2 || true)\"")
                    sb.appendLine("if [ -f \"./gradlew\" ]; then")
                    sb.appendLine("  chmod +x ./gradlew")
                    sb.appendLine("  if [ -n \"\$AAPT2_BIN\" ]; then")
                    sb.appendLine("    ./gradlew assembleDebug -Pandroid.aapt2FromMavenOverride=\"\$AAPT2_BIN\"")
                    sb.appendLine("  else")
                    sb.appendLine("    ./gradlew assembleDebug")
                    sb.appendLine("  fi")
                    sb.appendLine("elif [ -f \"build.gradle.kts\" ] || [ -f \"build.gradle\" ]; then")
                    sb.appendLine("  if [ -n \"\$AAPT2_BIN\" ]; then")
                    sb.appendLine("    gradle assembleDebug -Pandroid.aapt2FromMavenOverride=\"\$AAPT2_BIN\"")
                    sb.appendLine("  else")
                    sb.appendLine("    gradle assembleDebug")
                    sb.appendLine("  fi")
                    sb.appendLine("else")
                    sb.appendLine("  echo \"✅ Kotlin/Compose files + debug.keystore written to \$PWD. Add them to an Android Gradle template to compile APK!\"")
                    sb.appendLine("  ls -la")
                    sb.appendLine("fi")
                }
                com.example.model.AppStack.WEB_LIVE,
                com.example.model.AppStack.FIREBASE_FULLSTACK,
                com.example.model.AppStack.SUPABASE_FULLSTACK -> {
                    if (blueprint.stack == com.example.model.AppStack.FIREBASE_FULLSTACK) {
                        sb.appendLine("echo \"🔐 Firebase Auth Tip: Ensure '127.0.0.1' and 'localhost' are in Firebase Console -> Authentication -> Authorized domains.\"")
                    }
                    val hasPkgJson = blueprint.files.any { it.path.endsWith("package.json", ignoreCase = true) }
                    if (hasPkgJson) {
                        sb.appendLine("npm install && (npm run dev -- --host 0.0.0.0 --port 8080 || npx vite --host)")
                    } else {
                        sb.appendLine("echo \"🌐 Serving on http://127.0.0.1:8080\"")
                        sb.appendLine("if command -v python >/dev/null 2>&1; then")
                        sb.appendLine("  python -m http.server 8080")
                        sb.appendLine("else")
                        sb.appendLine("  npx --yes serve -l 8080 .")
                        sb.appendLine("fi")
                    }
                }
            }
        } else if (blueprint.termuxBuildScript.isNotBlank()) {
            sb.appendLine(extractShellScript(blueprint.termuxBuildScript))
        }
        return sb.toString().trim()
    }

    fun runTermuxCommand(
        context: Context,
        command: String,
        workdir: String = TERMUX_HOME
    ): TermuxDispatchResult {
        val cleanCmd = extractShellScript(command)
        if (cleanCmd.isEmpty()) return TermuxDispatchResult.EMPTY_COMMAND

        copyToClipboard(context, "Termux Command", cleanCmd)

        val installed = isAppInstalled(context, SupportedApp.TERMUX.packageName)
        if (!installed) {
            openUrl(context, SupportedApp.TERMUX.fallbackUrl)
            return TermuxDispatchResult.COPIED_AND_OPENED_INSTALL_PAGE
        }

        if (!hasTermuxCommandPermission(context)) {
            launchAppOrUrl(context, "com.termux", SupportedApp.TERMUX.fallbackUrl)
            return TermuxDispatchResult.PERMISSION_REQUIRED_COPIED_AND_OPENED
        }

        val runIntent = Intent("com.termux.RUN_COMMAND").apply {
            setClassName("com.termux", "com.termux.app.RunCommandService")
            putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
            putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-lc", cleanCmd))
            putExtra("com.termux.RUN_COMMAND_WORKDIR", workdir)
            putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
            putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0")
        }

        val canResolve = context.packageManager.resolveService(runIntent, 0) != null
        if (canResolve) {
            try {
                try {
                    context.startService(runIntent)
                } catch (_: IllegalStateException) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(runIntent)
                    } else {
                        throw IllegalStateException("Cannot start Termux service")
                    }
                }
                return TermuxDispatchResult.SENT_TO_TERMUX_SERVICE
            } catch (_: SecurityException) {
                // Termux allow-external-apps=true not enabled or signature/runtime denied
            } catch (_: Exception) {
            }
        }

        launchAppOrUrl(context, "com.termux", SupportedApp.TERMUX.fallbackUrl)
        return TermuxDispatchResult.COPIED_AND_OPENED_TERMUX
    }

    fun termuxResultMessage(result: TermuxDispatchResult): String = when (result) {
        TermuxDispatchResult.SENT_TO_TERMUX_SERVICE ->
            "Sent & running straight inside Termux!"
        TermuxDispatchResult.PERMISSION_REQUIRED_COPIED_AND_OPENED ->
            "Script copied & Termux opened! Tap 'Allow Termux Bridge' once for 1-tap auto-run, or paste right now."
        TermuxDispatchResult.COPIED_AND_OPENED_TERMUX ->
            "Script copied & Termux opened! Paste to run (enable allow-external-apps = true for auto-run)."
        TermuxDispatchResult.COPIED_AND_OPENED_INSTALL_PAGE ->
            "Script copied! Install Termux from the opened page."
        TermuxDispatchResult.EMPTY_COMMAND ->
            "No shell command found to run."
    }

    fun openGoogleSearch(context: Context, query: String) {
        val encoded = Uri.encode(query.trim())
        openUrl(context, "https://www.google.com/search?q=$encoded")
    }

    fun openFirebaseConsole(context: Context) {
        openUrl(context, SupportedApp.FIREBASE_CONSOLE.fallbackUrl)
    }

    fun openGitHubNewRepo(context: Context, repoName: String, description: String = "") {
        val url = "https://github.com/new?name=${Uri.encode(repoName.trim())}&description=${Uri.encode(description.trim())}"
        openUrl(context, url)
    }

    fun openSupabaseDashboard(context: Context) {
        openUrl(context, SupportedApp.SUPABASE.fallbackUrl)
    }

    fun openGmailInbox(context: Context): Boolean =
        launchSupportedApp(context, SupportedApp.GMAIL)

    fun composeGmail(
        context: Context,
        to: String = "",
        subject: String = "Message from Anaya AI Studio",
        body: String = ""
    ): Boolean {
        val mailUri = Uri.parse(
            "mailto:${Uri.encode(to.trim())}" +
                "?subject=${Uri.encode(subject.trim())}" +
                "&body=${Uri.encode(body.trim())}"
        )
        val gmailIntent = Intent(Intent.ACTION_SENDTO, mailUri).apply {
            setPackage("com.google.android.gm")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(gmailIntent)
            true
        } catch (_: Exception) {
            val genericIntent = Intent(Intent.ACTION_SENDTO, mailUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(
                    Intent.createChooser(genericIntent, "Send Email via Gmail").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                true
            } catch (_: Exception) {
                openUrl(
                    context,
                    "https://mail.google.com/mail/?view=cm&to=${Uri.encode(to.trim())}&su=${Uri.encode(subject.trim())}&body=${Uri.encode(body.trim())}"
                )
                false
            }
        }
    }

    fun openSettingsScreen(context: Context, action: String): Boolean {
        return try {
            val intent = Intent(action).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
            }
            false
        }
    }

    fun writeTextToUri(context: Context, uri: Uri, content: String): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
            } != null
        } catch (_: Exception) {
            false
        }
    }

    fun readDocumentSnippet(context: Context, uri: Uri): Pair<String, String>? {
        return try {
            var fileName = "picked_file"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    fileName = cursor.getString(nameIndex) ?: fileName
                }
            }
            val text = context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).readText().take(4000)
            }.orEmpty()
            fileName to text
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
            val maxDim = 1024
            if (raw.width > maxDim || raw.height > maxDim) {
                val scale = maxDim.toFloat() / maxOf(raw.width, raw.height).toFloat()
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(1),
                    (raw.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                raw
            }
        } catch (_: Exception) {
            null
        }
    }
}
