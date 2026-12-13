package com.example

import com.example.device.DeviceBridge
import com.example.model.AppStack
import com.example.model.ChatActionParser
import com.example.model.ChatActionType
import com.example.model.GeneratedAppBlueprint
import com.example.model.GeneratedFile
import com.example.model.SupportedApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TermuxBridgeUnitTest {

    @Test
    fun extractShellScript_extractsFencedBashFromMixedProse() {
        val aiReply = """
            Haan boss! Yeh command Termux mein chalao:
            ```bash
            pkg install -y python git
            python app.py
            ```
            Bas done ho jayega!
        """.trimIndent()

        val extracted = DeviceBridge.extractShellScript(aiReply)
        assertEquals("pkg install -y python git\npython app.py", extracted)
    }

    @Test
    fun buildBulletproofTermuxScript_androidKotlinUsesAapt2OverrideAndCollisionSafeHeredoc() {
        val blueprint = GeneratedAppBlueprint(
            appName = "My Wallet APK",
            stack = AppStack.ANDROID_KOTLIN,
            architectureSummary = "Compose wallet",
            files = listOf(
                GeneratedFile(
                    path = "/app/src/main/MainActivity.kt",
                    language = "kotlin",
                    code = "val marker = \"__ANAYA_EOF_0__\"\r\nprintln(marker)"
                )
            ),
            termuxBuildScript = "",
            githubWorkflowCommands = "",
            firebaseNotes = ""
        )

        val script = DeviceBridge.buildBulletproofTermuxScript(blueprint)
        assertTrue(script.contains("mkdir -p \"\$HOME/anaya-apps/my-wallet-apk\""))
        assertTrue(script.contains("__ANAYA_EOF_0___X"))
        assertTrue(script.contains("-Pandroid.aapt2FromMavenOverride=\"\$AAPT2_BIN\""))
        assertFalse(script.contains("\r"))
    }

    @Test
    fun buildBulletproofTermuxScript_webAppWritesFallbackIndexHtmlFromLivePreview() {
        val blueprint = GeneratedAppBlueprint(
            appName = "Neon Calc",
            stack = AppStack.WEB_LIVE,
            architectureSummary = "Live web app",
            files = listOf(
                GeneratedFile(
                    path = "app.js",
                    language = "javascript",
                    code = "console.log('ready');"
                )
            ),
            termuxBuildScript = "",
            githubWorkflowCommands = "",
            firebaseNotes = "",
            liveWebPreviewHtml = "<html><body><h1>Hi</h1></body></html>"
        )

        val script = DeviceBridge.buildBulletproofTermuxScript(blueprint)
        assertTrue(script.contains("cat << '__ANAYA_HTML_EOF__' > 'index.html'"))
        assertTrue(script.contains("python -m http.server 8080"))
    }

    @Test
    fun chatActionParser_prioritizesTermuxOverShareForSendTermuxPrompts() {
        val action = ChatActionParser.inferFromPrompt(
            userPrompt = "turmex ko script send kro or app bana do",
            replyText = "```bash\necho building\n```"
        )
        assertNotNull(action)
        assertEquals(ChatActionType.CODE_OR_FILE, action?.type)
        assertEquals(SupportedApp.TERMUX, action?.app)
    }

    @Test
    fun termuxApkGoogleAuthScript_persistsKeystoreExtractsShaAndChecksGoogleServices() {
        val setup = DeviceBridge.buildTermuxOneClickSetupScript()
        assertTrue(setup.contains("~/.android/debug.keystore"))
        assertTrue(setup.contains("GOOGLE_LOGIN_SHA.txt"))

        val apkScript = DeviceBridge.buildTermuxApkGoogleAuthScript()
        assertTrue(apkScript.contains("keytool -genkeypair"))
        assertTrue(apkScript.contains("app/google-services.json"))
        assertTrue(apkScript.contains("aapt2FromMavenOverride"))
        assertTrue(apkScript.contains("./gradlew assembleDebug"))
    }
}
