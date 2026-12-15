package com.billabadmas.aistudio

import android.os.Bundle
import android.media.MediaMetadataRetriever
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.pm.PackageManager
import android.Manifest
import android.os.Build
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Context
import android.content.Intent
import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import androidx.media3.common.MediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.OutputStreamWriter
import com.google.firebase.auth.FirebaseAuth
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF090909)
private val Panel = Color(0xFF191919)
private val Gold = Color(0xFFFFC928)
private val Red = Color(0xFFE32636)
private const val PROFILE_PHOTO_BASE64 = "/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDABcQERQRDhcUEhQaGBcbIjklIh8fIkYyNSk5UkhXVVFIUE5bZoNvW2F8Yk5QcptzfIeLkpSSWG2grJ+OqoOPko3/2wBDARgaGiIeIkMlJUONXlBejY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY2NjY3/wAARCABgAGADASIAAhEBAxEB/8QAGgAAAgMBAQAAAAAAAAAAAAAABAUBAgMGAP/EAC4QAAEEAQMDBAAGAgMAAAAAAAEAAgMRBBIhMQVBURMiYXEUMkJSgZEjobHB0f/EABkBAAIDAQAAAAAAAAAAAAAAAAMEAQIFAP/EACERAAIDAAICAwEBAAAAAAAAAAABAgMREiEEMRMiQTJR/9oADAMBAAIRAxEAPwDHp8uzZb5FIgYwm6vA+jTRrd9jhJ+mTVbe7TYXR4DxJLNLtsQwfxuURScfRp2ZZWps16g4tw3OBohzT/tJWyxZPW5A+w2YaWO8EI7rGTph9IcncpCzU97S004EEV5Vq4rhKTF5ycOGe+2dW97MfFurDBVeUjfI6R5fI4/XhFRxyTAGZ5cfFrU4Ic3hLcxiFnDvOxRJlBmzQSflDOLpHW4ptlYOiyWihtaBkxCBqa/gI1VsYvWLXystWb0Y00Dx891QztYP/FUxnV77VgxoG4tasZua2JmOKi8ZnLkgimghWxgXHUfCyLW6uETAKZapWpSs2X4TLEujCO4JRINwOQmLes+kzTCwt7oAna62WZrkBAsojupjNfkThHiET5z8gkvsucbJRnTmD8zhzwlfJ2TXEsAJK76rimMVzdkuUhxDSOjHtS2JxR8T9glkEmtNJIw9pFIGXp7HCxYTAOCnZXBp4IMnCBiLQPc38pSbWASDyuyyIxpulyvU8cR5b9tnbhOeJbJPgB8iCa5AJIJruimimgIZjB6gFV3RfAWnSm9bEpgrh5JVK8WrEebtVr7QJey6N4I2PDQB7g6yfhFsk0u5ApZdOj1Pd4W2ZhOMfqRtJr8wCy7V92h+DyCaN480tdy1w+CmWNktlG1g+FzWNDK+QhjbPyaT3p0MoNOaRshNYXjLl7GTXrVr0JM70R7jR+UOzP8AdWkOHwVBOaMZnWwhc11iUDIA8N3T0SiVthczmky5L63t1Jjxk/k1fgK7+MMYAHOLuERaoYHY88kR5bv/AApFd1uU44JmdNNSxhg6HkkAufG2/N7KsnQstgsOjcO1Or/ldSQTZ4CDyjIGlsMRefDeyzHcwvAT9PxX4znNmFOvi+E6gaEqxZn5DpDI0tkY7S4HlMInFoSNj2TY/BfRBMjWNbs0WpxRyTyg55fUGkOpyiCPIibQfqJ3BcqFlHo26pjOysZ7I9n1sVzTI3w6mkua9vFDk/K66MlwBcKdW69LDG46ixpI70rp4gbXYtx2yfgtZpshZydt0p6fCJupRB5FDffunHUoppYBFA3UOXUk+I25nchw48gpulcanL/SYx+W1QDOv44ZLHMOHN0n7CVHcEhOOpH1sFpO5bvulNUBQ4Wh4r2vBTyYcZ9naFwXmgVsqFhvV8bK0RptLMZVCnOw342Wc6L3RuFStHIH7lrE5rgKIIKZ90PLhR1cAEThxXB/hClHQ9dmdMClwGPcXtBa48lppTDDkRimyl9cB4RkYlDPfGQf7V/UGwok+AEPBhWdYDwPf+sU7uFrLM2KJ0khprRZKjRIXEiM/Z2Xn4TZ3N/EOD2Df062v58qVFspKaROGfVhbMN2v3H0pmxIJTrdGNf7hsUS2gNIFUoeNFH9J5COhZTaeoWZuBIMYiO3treuQueezTIQV2odQrmuEvz+mw5lvZ/jmrkcH7CaouVbx+jrZytS32gxrrYfhVj4P2qtaQXD9xv6WgFCkoVLH4XgVF7LwXHEk7/Ckmu6oeV4rji43FrxsUoadlYbs+lxBRx0kFatIcP+lnKPYCF6M0AuJPC2vcz+vpQQQeFdw9+3YKCRW6sQnh//2Q=="

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7301)
        }
        setContent { StudioApp() }
    }
}

@Composable
fun StudioApp() {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("होम") }
    var language by remember { mutableStateOf("हिन्दी") }
    var prompt by remember { mutableStateOf("") }
    var storyDraft by remember { mutableStateOf(context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).getString("story_draft", "").orEmpty()) }
    var storyStepNotice by remember { mutableStateOf("") }
    var storySaved by remember { mutableStateOf(false) }
    var storyPage by remember { mutableStateOf(0) }
    var selectedVoice by remember { mutableStateOf(context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).getString("story_voice", "Hindi • Natural").orEmpty()) }
    var selectedEmotion by remember { mutableStateOf(context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).getString("story_emotion", "Natural").orEmpty()) }
    var voiceRate by remember { mutableStateOf(context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).getFloat("story_voice_rate", 1.0f)) }
    LaunchedEffect(storyDraft) {
        context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).edit().putString("story_draft", storyDraft).apply()
        storySaved = storyDraft.isNotBlank()
    }
    var type by remember { mutableStateOf("एआई वीडियो") }
    var quality by remember { mutableStateOf("1080p") }
    var notice by remember { mutableStateOf("") }
    var generationNotice by remember { mutableStateOf("") }
    var generationBusy by remember { mutableStateOf(false) }
    var generationId by remember { mutableStateOf("") }
    var generationResultUrl by remember { mutableStateOf("") }
    val auth = remember { FirebaseAuth.getInstance() }
    var signedInEmail by remember { mutableStateOf(auth.currentUser?.email.orEmpty()) }
    var authBusy by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf("") }
    DisposableEffect(auth) {
        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            signedInEmail = firebaseAuth.currentUser?.email.orEmpty()
            if (firebaseAuth.currentUser != null) authBusy = false
        }
        auth.addAuthStateListener(authListener)
        onDispose { auth.removeAuthStateListener(authListener) }
    }
    var cloudBusy by remember { mutableStateOf(false) }
    var cloudNotice by remember { mutableStateOf("") }
    var updateNotice by remember { mutableStateOf("App update check ho raha hai...") }
    var updateUrl by remember { mutableStateOf("") }
    var updateNotes by remember { mutableStateOf("") }
    var updateAvailable by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        checkForAppUpdate(context) { available, url, notes, message ->
            updateAvailable = available
            updateUrl = url
            updateNotes = notes
            updateNotice = message
        }
    }
    val projects = remember {
        mutableStateListOf<String>().apply {
            val stored = context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE)
                .getString("projects", "[]") ?: "[]"
            runCatching {
                val array = JSONArray(stored)
                for (i in 0 until array.length()) add(array.getString(i))
            }
        }
    }
    val tools = listOf("एआई वीडियो", "एआई फोटो", "एआई आवाज़", "Script Writer")

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Black, surface = Panel)) {
        if (signedInEmail.isBlank()) {
            AuthScreen(authBusy, authError,
                onSignIn = { email, password ->
                    authBusy = true
                    authError = ""
                    auth.signInWithEmailAndPassword(email.trim(), password).addOnCompleteListener { task ->
                        authBusy = false
                        if (task.isSuccessful) {
                            signedInEmail = auth.currentUser?.email.orEmpty()
                            authError = ""
                        } else {
                            authError = task.exception?.localizedMessage ?: "Login failed. Email/password aur internet check karein."
                        }
                    }
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        if (authBusy) {
                            authBusy = false
                            authError = "Firebase se response nahi mila. Internet check karke dobara try karein; Firebase Console mein Email/Password sign-in enabled hona chahiye."
                        }
                    }, 20000L)
                },
                onSignUp = { email, password ->
                    authBusy = true
                    authError = ""
                    auth.createUserWithEmailAndPassword(email.trim(), password).addOnCompleteListener { task ->
                        authBusy = false
                        if (task.isSuccessful) {
                            signedInEmail = auth.currentUser?.email.orEmpty()
                            authError = ""
                        } else {
                            authError = task.exception?.localizedMessage ?: "Sign up failed. Internet aur Firebase Email/Password provider check karein."
                        }
                    }
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        if (authBusy) {
                            authBusy = false
                            authError = "Firebase se response nahi mila. Internet check karke dobara try karein; Firebase Console mein Email/Password sign-in enabled hona chahiye."
                        }
                    }, 20000L)
                }
            )
        } else Scaffold(containerColor = Black, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("होम", "बनाएँ", "प्रोजेक्ट", "मीडिया", "सहायता", "प्रोफ़ाइल").forEach { item ->
                    NavigationBarItem(selected = tab == item, onClick = { tab = item },
                        icon = { Text(when(item) { "होम" -> "⌂"; "बनाएँ" -> "✦"; "प्रोजेक्ट" -> "▣"; "मीडिया" -> "▤"; "सहायता" -> "?"; else -> "●" }) },
                        label = { Text(item) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Gold, selectedTextColor = Gold, indicatorColor = Red.copy(alpha = .2f)))
                }
            }
        }) { inset ->
            Column(Modifier.fillMaxSize().background(Black).padding(inset)) {
                Header(language) { language = it }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                when (tab) {
                    "होम" -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        AppUpdatePanel(updateAvailable, updateNotice, updateNotes) {
                            if (updateUrl.isNotBlank()) runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(updateUrl)))
                            }.onFailure { updateNotice = "Update link open nahi hua." }
                        }
                        HomeScreen(tools, projects, cloudBusy, cloudNotice, {
                            cloudBusy = true
                            cloudNotice = "Cloud drafts load ho rahe hain..."
                            restoreDraftsFromSupabase { success, restored, detail ->
                                cloudBusy = false
                                cloudNotice = if (success) restored.toString() + " cloud draft(s) restore hue." else "Cloud restore pending: " + detail
                                if (success && restored > 0) {
                                    val stored = context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).getString("projects", "[]") ?: "[]"
                                    val merged = JSONArray(stored)
                                    val seen = mutableSetOf<String>()
                                    for (i in 0 until merged.length()) seen.add(merged.optString(i))
                                    restoredItemsCache.forEach { item -> if (seen.add(item)) projects.add(0, item) }
                                    val out = JSONArray()
                                    projects.forEach { out.put(it) }
                                    context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).edit().putString("projects", out.toString()).apply()
                                }
                            }
                        }) { type = it; tab = "बनाएँ" }
                    }
                    "बनाएँ" -> if (type == "Script Writer") {
                        if (storyPage == 0) StoryWritingScreen(storyDraft, { storyDraft = it; storyStepNotice = "" }, storyStepNotice, {
                            if (storyDraft.isBlank()) storyStepNotice = "पहले अपनी कहानी लिखें।"
                            else if (storyDraft.trim().length < 20) storyStepNotice = "कहानी थोड़ी और विस्तार से लिखें (कम से कम 20 अक्षर)।"
                            else if (storyDraft.trim().length > 2500) storyStepNotice = "कहानी 2500 अक्षरों से छोटी रखें ताकि वीडियो सेटिंग्स के साथ request सीमा में रहे।"
                            else {
                                context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).edit().putString("story_draft", storyDraft.trim()).apply()
                                storyPage = 1
                                storyStepNotice = ""
                            }
                        }) else if (storyPage == 1) VoiceSelectionScreen(storyDraft, selectedVoice, { selectedVoice = it; context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).edit().putString("story_voice", it).apply() }, selectedEmotion, { selectedEmotion = it; context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).edit().putString("story_emotion", it).apply() }, voiceRate, { voiceRate = it; context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).edit().putFloat("story_voice_rate", it).apply() }, { storyPage = 0 }, { storyPage = 2 }) else StoryThemeScreen(storyDraft, { storyPage = 1 }, {
                        val prefs = context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE)
                        val style = prefs.getString("story_visual_style", "Cinematic Realistic").orEmpty()
                        val chosenTheme = prefs.getString("story_theme", "Auto (Story Based)").orEmpty().let { if (it == "Auto (Story Based)") inferStoryTheme(storyDraft) else it }
                        val chosenMusic = prefs.getString("story_music", "Auto (Story Based)").orEmpty().let { if (it == "Auto (Story Based)") inferMusicMood(storyDraft) else it }
                        val musicVolume = (prefs.getFloat("story_music_intensity", 0.55f) * 100).toInt()
                        val voiceMode = if (prefs.getBoolean("story_auto_voice_emotion", true)) "Auto emotion" else selectedEmotion
                        prompt = "${storyDraft.trim()}\n\nVIDEO SETTINGS: Visual style=$style; story theme=$chosenTheme; background music=$chosenMusic; music volume=$musicVolume%; voice=$selectedVoice; emotion=$voiceMode; speech rate=$voiceRate. Create coherent scenes that follow the story in order."
                        type = "एआई वीडियो"
                        storyPage = 0
                    })
                    } else CreateScreen(prompt, { prompt = it }, type, { type = it }, quality, { quality = it }, notice, generationNotice, generationBusy, generationId, generationResultUrl, {
                        if (prompt.isBlank()) notice = "Pehle apna idea likhiye."
                        else {
                            projects.add(0, "$type • ${prompt.take(55)} • $quality")
                            val array = JSONArray()
                            projects.forEach { array.put(it) }
                            context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE)
                                .edit().putString("projects", array.toString()).apply()
                            val savedPrompt = prompt
                            val savedType = type
                            val savedQuality = quality
                            prompt = ""
                            notice = "Device par save ho gaya. Cloud backup ho raha hai..."
                            syncDraftToSupabase(context, savedType, savedPrompt, savedQuality) { success, detail ->
                                notice = if (success) "Device + Supabase cloud par draft save ho gaya." else "Device par save ho gaya; cloud backup pending: $detail"
                            }
                        }
                    }, onGenerate = {
                        if (prompt.isBlank()) generationNotice = "Pehle apna AI video prompt likhiye."
                        else if (prompt.trim().length > 3000) generationNotice = "Prompt 3000 characters se chhota rakhein."
                        else if (type == "एआई आवाज़") {
                            generationNotice = "AI Voice ke liye neeche PLAY VOICE button use karein. Yeh phone ke installed Hindi/English voice engine par offline chalta hai; cloud voice cloning abhi enabled nahi hai."
                        }
                        else {
                            generationBusy = true
                            generationNotice = "Realistic AI video request submit ho rahi hai..."
                            val videoPrompt = if (type == "एआई वीडियो") "Create photorealistic live-action cinematic footage based on: ${prompt.trim()}. Real human-like subjects, natural motion, realistic skin and textures, physically accurate lighting, cinematic camera movement, detailed real-world environment, 16:9 landscape, 5 seconds, no cartoon, no slideshow, no text or watermark." else prompt
                            val outputQuality = quality
                            submitAiGenerationRequest(context, type, videoPrompt, outputQuality) { success, id, detail ->
                                generationBusy = false
                                generationNotice = detail
                                if (success) {
                                    generationId = id
                                    generationResultUrl = ""
                                    projects.add(0, "$type • ${prompt.take(55)} • $outputQuality • queued")
                                    if (type == "एआई वीडियो") {
                                        generationBusy = true
                                        pollAndSaveAiVideo(context, id) { status, url, message ->
                                            generationNotice = message
                                            if (status == "completed" && !url.isNullOrBlank()) generationResultUrl = url
                                            if (status == "completed" || status == "failed" || status == "timeout") generationBusy = false
                                        }
                                    }
                                }
                            }
                        }
                    }, onCheckStatus = {
                        if (generationId.isBlank()) generationNotice = "Pehle AI request submit karein."
                        else {
                            generationBusy = true
                            checkAiGenerationStatus(context, generationId) { status, url, detail ->
                                generationBusy = false
                                generationNotice = detail
                                if (status == "completed" && !url.isNullOrBlank()) generationResultUrl = url
                            }
                        }
                    })
                    "प्रोजेक्ट" -> ProjectsScreen(projects, cloudBusy, cloudNotice) {
                        cloudBusy = true
                        cloudNotice = "Cloud drafts load ho rahe hain..."
                        restoreDraftsFromSupabase { success, restored, detail ->
                            cloudBusy = false
                            cloudNotice = if (success) "$restored cloud draft(s) restore hue." else "Cloud restore pending: $detail"
                            if (success && restored > 0) {
                                val stored = context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE)
                                    .getString("projects", "[]") ?: "[]"
                                val merged = JSONArray(stored)
                                val seen = mutableSetOf<String>()
                                for (i in 0 until merged.length()) seen.add(merged.optString(i))
                                restoredItemsCache.forEach { item ->
                                    if (seen.add(item)) projects.add(0, item)
                                }
                                val out = JSONArray()
                                projects.forEach { out.put(it) }
                                context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE)
                                    .edit().putString("projects", out.toString()).apply()
                            }
                        }
                    }
                    "मीडिया" -> MediaScreen { uri, done ->
                        uploadMediaToSupabase(context, uri) { success, detail -> done(success, detail) }
                    }
                    "सहायता" -> SupportScreen { subject, message, done ->
                        submitSupportTicket(subject, message) { success, detail -> done(success, detail) }
                    }
                    else -> ProfileScreen(language, projects.size, signedInEmail) {
                        auth.signOut()
                        signedInEmail = ""
                    }
                }
                }
            }
        }
    }
}

@Composable
private fun AppUpdatePanel(available: Boolean, notice: String, notes: String, onUpdate: () -> Unit) {
    Surface(color = Panel, shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(if (available) "नया ऐप अपडेट उपलब्ध है" else "ऑटो-अपडेट जाँच",
                color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(notice, color = Color.LightGray, fontSize = 11.sp)
            if (available) {
                if (notes.isNotBlank()) Text(notes, color = Color.White, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
                Button(onClick = onUpdate, colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text("अपडेट डाउनलोड करें", color = Color.White)
                }
            }
        }
    }
}

private fun checkForAppUpdate(context: Context, onResult: (Boolean, String, String, String) -> Unit) {
    Thread {
        var connection: HttpURLConnection? = null
        try {
            val endpoint = "https://api.github.com/repos/billabadmas121-source/BILLA-BADMAS-AI-STUDIO/releases/latest"
            connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12000
                readTimeout = 12000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            }
            if (connection.responseCode !in 200..299) throw IllegalStateException("Latest release not available")
            val release = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val tag = release.optString("tag_name", "")
            val latest = Regex("(\\d+)").find(tag)?.groupValues?.get(1)?.toIntOrNull() ?: 0
            val notes = release.optString("body", "")
            val assets = release.optJSONArray("assets") ?: JSONArray()
            var apk = ""
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                    apk = asset.optString("browser_download_url", "")
                    break
                }
            }
            val currentCode = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionCode }.getOrDefault(1)
            val available = latest > currentCode && apk.startsWith("https://")
            val message = when {
                available -> "Version $tag available hai. Notification se APK download karein."
                else -> "Aap latest published version par hain."
            }
            if (available) showAppUpdateNotification(context, latest, tag, apk, notes)
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                onResult(available, apk, notes, message)
            }
        } catch (_: Exception) {
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                onResult(false, "", "", "Update check abhi nahi ho saka. Internet milne par dobara try karein.")
            }
        } finally { connection?.disconnect() }
    }.start()
}

private fun showAppUpdateNotification(context: Context, versionCode: Int, versionName: String, apkUrl: String, notes: String) {
    if (Build.VERSION.SDK_INT >= 33 &&
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return

    val channelId = "billa_app_updates"
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= 26) {
        manager.createNotificationChannel(NotificationChannel(
            channelId, "App Updates", NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "BILLA BADMAS app update alerts" })
    }

    val preferences = context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE)
    if (preferences.getInt("last_update_notification", 0) >= versionCode) return

    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl)).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val pendingIntent = PendingIntent.getActivity(
        context, versionCode, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = if (Build.VERSION.SDK_INT >= 26) {
        android.app.Notification.Builder(context, channelId)
    } else {
        @Suppress("DEPRECATION") android.app.Notification.Builder(context)
    }.setSmallIcon(android.R.drawable.stat_sys_download_done)
        .setContentTitle("BILLA BADMAS का नया अपडेट उपलब्ध है")
        .setContentText("Version $versionName डाउनलोड करने के लिए टैप करें")
        .setStyle(android.app.Notification.BigTextStyle().bigText(
            if (notes.isBlank()) "नया अपडेट डाउनलोड करें और इंस्टॉल करें।" else notes.take(220)
        ))
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    manager.notify(7302, notification)
    preferences.edit().putInt("last_update_notification", versionCode).apply()
}

@Composable
private fun Header(language: String, onLanguage: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text("BILLA BADMAS", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Black)
            Text("AI STUDIO • CREATE WITHOUT LIMITS", color = Color.LightGray, fontSize = 9.sp)
        }
        Box {
            TextButton(onClick = { expanded = true }) { Text(language, color = Gold) }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                listOf("हिन्दी", "English", "Hinglish").forEach {
                    DropdownMenuItem(text = { Text(it) }, onClick = { onLanguage(it); expanded = false })
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(tools: List<String>, projects: List<String>, cloudBusy: Boolean, cloudNotice: String, onRestore: () -> Unit, onCreateContent: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("बॉस की तरह बनाएँ", color = Gold, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("आपका क्रिएटिव स्टूडियो यहाँ से शुरू होता है।", color = Color.LightGray)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { onCreateContent("एआई वीडियो") }, colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text("बनाना शुरू करें", color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(15.dp)) {
                Text("आपके सभी ड्राफ्ट", color = Gold, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("इस स्क्रीन पर Device और Supabase Cloud के सेव किए हुए ड्राफ्ट देखें।", color = Color.LightGray, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onRestore, enabled = !cloudBusy, modifier = Modifier.fillMaxWidth()) {
                    Text(if (cloudBusy) "CLOUD DRAFTS लोड हो रहे हैं..." else "DEVICE + CLOUD REFRESH / SYNC", color = Gold)
                }
                if (cloudNotice.isNotBlank()) Text(cloudNotice, color = Gold, fontSize = 11.sp, modifier = Modifier.padding(vertical = 5.dp))
                Text("DEVICE DRAFTS (" + projects.size + ")", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                if (projects.isEmpty()) Text("अभी Device पर कोई draft नहीं है।", color = Color.LightGray, fontSize = 12.sp)
                else projects.take(8).forEach { item -> Text("• " + item, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(vertical = 3.dp)) }
                if (projects.size > 8) Text("+ " + (projects.size - 8) + " और drafts — Projects टैब में देखें", color = Color.Gray, fontSize = 11.sp)
                Text("CLOUD DRAFTS", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                Text(if (cloudNotice.contains("restore", true) || cloudNotice.contains("cloud", true)) cloudNotice else "Cloud drafts देखने के लिए ऊपर Refresh / Sync दबाएँ.", color = Color.LightGray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("रचनात्मक टूल", color = Gold, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.fillMaxWidth().height(((tools.size + 1) / 2 * 112).dp),
            userScrollEnabled = false,
            verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            gridItems(tools) { tool ->
                Surface(color = Panel, shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onCreateContent(tool) }) {
                    Column(Modifier.padding(15.dp)) {
                        Text("✦", color = Red, fontSize = 22.sp)
                        Text(tool, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("स्टूडियो खोलें ›", color = Gold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateScreen(prompt: String, onPrompt: (String) -> Unit, type: String, onType: (String) -> Unit,
                         quality: String, onQuality: (String) -> Unit, notice: String, generationNotice: String, generationBusy: Boolean, generationId: String, generationResultUrl: String, onSave: () -> Unit, onGenerate: () -> Unit, onCheckStatus: () -> Unit) {
    val context = LocalContext.current
    var freeVideoBusy by remember { mutableStateOf(false) }
    var socialPlatform by remember { mutableStateOf("YouTube Shorts") }
    var socialCaption by remember { mutableStateOf("") }
    var socialHashtags by remember { mutableStateOf("") }
    var freeVideoNotice by remember { mutableStateOf("") }
    var providerCheckBusy by remember { mutableStateOf(false) }
    var providerCheckNotice by remember { mutableStateOf("") }
    var aiVideoVoiceUri by remember { mutableStateOf<Uri?>(null) }
    var aiVideoSyncBusy by remember { mutableStateOf(false) }
    var aiVideoSyncNotice by remember { mutableStateOf("") }
    val aiVideoVoicePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        aiVideoVoiceUri = uri
        aiVideoSyncNotice = if (uri == null) "Voice selection cancelled." else "Voice selected. Sync and export to MP4."
    }
    var offlineScript by remember { mutableStateOf("") }
    var episodeGenre by remember { mutableStateOf("गाँव की कहानी") }
    var episodeVoiceLanguage by remember { mutableStateOf("Hindi") }
    var episodeVisualStyle by remember { mutableStateOf("3D Animation") }
    var episodeParts by remember { mutableIntStateOf(5) }
    var storyIdeas by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedStory by remember { mutableStateOf("") }
    var storyBusy by remember { mutableStateOf(false) }
    var storyNotice by remember { mutableStateOf("") }
    var episodePartScripts by remember { mutableStateOf<List<String>>(emptyList()) }
    var episodeScriptBusy by remember { mutableStateOf(false) }
    val partVideoIds = remember { mutableStateMapOf<Int, String>() }
    val partVideoStatuses = remember { mutableStateMapOf<Int, String>() }
    val partVideoUrls = remember { mutableStateMapOf<Int, String>() }
    val partVideoBusy = remember { mutableStateMapOf<Int, Boolean>() }
    var voiceNotice by remember { mutableStateOf("") }
    var ttsReady by remember { mutableStateOf(false) }
    var slideshowUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var exportBusy by remember { mutableStateOf(false) }
    var exportNotice by remember { mutableStateOf("") }
    var voiceAudioUri by remember { mutableStateOf<Uri?>(null) }
    var backgroundMusicUri by remember { mutableStateOf<Uri?>(null) }
    var backgroundMusicVolume by remember { mutableFloatStateOf(0.22f) }
    val slideshowPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        slideshowUris = uris
        exportNotice = if (uris.isEmpty()) "No photos selected." else uris.size.toString() + " photos selected."
    }
    val voiceAudioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        voiceAudioUri = uri
        if (uri != null) exportNotice = "Voice-over audio selected. MP4 will include this narration."
    }
    val backgroundMusicPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        backgroundMusicUri = uri
        exportNotice = if (uri == null) "Music selection cancelled." else "Background music selected. It will be mixed under narration."
    }
    val localTts = remember {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }
    DisposableEffect(localTts) {
        onDispose {
            localTts.stop()
            localTts.shutdown()
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
        Text("अपना कंटेंट बनाएँ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text("अपना विचार लिखें और प्रोजेक्ट का ड्राफ्ट बनाएँ।", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        Text("कंटेंट का प्रकार", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("एआई वीडियो", "एआई फोटो", "एआई आवाज़", "Script Writer").forEach {
                FilterChip(selected = type == it, onClick = { onType(it) }, label = { Text(it, fontSize = 11.sp) })
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("अपना विचार / निर्देश लिखें", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = prompt, onValueChange = onPrompt, modifier = Modifier.fillMaxWidth().height(145.dp),
            placeholder = { Text("उदाहरण: एक रॉयल गैंगस्टर बिल्ली की सिनेमाई कहानी...") },
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedBorderColor = Gold, unfocusedBorderColor = Color.Gray, cursorColor = Gold))
        Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp)) {
                Text("SOCIAL MEDIA CAPTION STUDIO", color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("अपने आइडिया से पोस्ट कैप्शन और हैशटैग तैयार करें — यह फीचर ऑफलाइन भी काम करता है।", color = Color.LightGray, fontSize = 11.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("YouTube Shorts", "Instagram", "Facebook").forEach { platform ->
                        FilterChip(selected = socialPlatform == platform, onClick = { socialPlatform = platform },
                            label = { Text(platform, fontSize = 10.sp) })
                    }
                }
                Button(onClick = {
                    val seed = prompt.trim()
                    if (seed.isBlank()) {
                        socialCaption = "पहले ऊपर अपना वीडियो या पोस्ट का आइडिया लिखें।"
                        socialHashtags = ""
                    } else {
                        val cleanWords = seed.split(Regex("\\s+")).map {
                            it.lowercase().replace(Regex("[^\\p{L}\\p{N}]"), "")
                        }.filter { it.length > 2 }.distinct().take(7)
                        val tags = (cleanWords + listOf("BillaBadmas", "AIStudio", "Trending")).distinct()
                            .take(10).joinToString(" ") { "#$it" }
                        socialCaption = when (socialPlatform) {
                            "Instagram" -> "$seed\\n\\n✨ ऐसी ही शानदार क्रिएशन के लिए जुड़े रहें!\\nआपको यह पोस्ट कैसी लगी? कमेंट में बताइए।"
                            "Facebook" -> "$seed\\n\\nअपनी राय कमेंट में जरूर बताएं और दोस्तों के साथ शेयर करें।"
                            else -> "$seed\\n\\n🔥 वीडियो पसंद आए तो LIKE, SHARE और SUBSCRIBE करें!"
                        }
                        socialHashtags = tags
                    }
                }, enabled = prompt.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                    Text("CAPTION + HASHTAGS बनाएँ", color = Black)
                }
                if (socialCaption.isNotBlank()) {
                    Text(socialCaption, color = Color.White, fontSize = 12.sp)
                    Text(socialHashtags, color = Gold, fontSize = 12.sp)
                    OutlinedButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Billa Badmas social caption", "$socialCaption\\n\\n$socialHashtags"))
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("कैप्शन और हैशटैग कॉपी करें", color = Gold)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (type == "एआई वीडियो") {
            Spacer(Modifier.height(12.dp))
            Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("BILLA BADMAS • REALISTIC AI VIDEO", color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("अपना पूरा video idea लिखें। एक बटन से realistic AI footage generate होगी और तैयार होने पर Gallery में save होगी। Provider availability/limits पर निर्भर है।", color = Color.LightGray, fontSize = 11.sp)
                    Button(onClick = onGenerate, enabled = !generationBusy, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                        Text(if (generationBusy) "AI VIDEO REQUEST SUBMIT HO RAHI HAI..." else "CLOUD AI VIDEO बनाएँ • 720p", color = Black)
                    }
                    if (generationNotice.isNotBlank()) Text(generationNotice, color = Gold, fontSize = 11.sp)
                    OutlinedButton(
                        onClick = {
                            providerCheckBusy = true
                            providerCheckNotice = "AI video provider configuration check ho raha hai..."
                            checkAiVideoProviderStatus(context) { ok, detail ->
                                providerCheckBusy = false
                                providerCheckNotice = detail
                            }
                        },
                        enabled = !providerCheckBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (providerCheckBusy) "CHECKING PROVIDER..." else "CHECK AI VIDEO SETUP", color = Gold)
                    }
                    if (providerCheckNotice.isNotBlank()) Text(providerCheckNotice, color = Gold, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("BILLA BADMAS • AI EPISODE MAKER", color = Gold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("5–6 शब्द लिखें, कहानी के सुझाव पाएँ, एक कहानी चुनें और उसे छोटे Parts में तैयार करें।", color = Color.LightGray, fontSize = 11.sp)
            Text("कहानी का प्रकार", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Horror", "Comedy", "गाँव की कहानी").forEach { g ->
                    FilterChip(selected = episodeGenre == g, onClick = { episodeGenre = g }, label = { Text(g, fontSize = 10.sp) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Action", "Suspense", "Romance").forEach { g ->
                    FilterChip(selected = episodeGenre == g, onClick = { episodeGenre = g }, label = { Text(g, fontSize = 10.sp) })
                }
            }
            Button(onClick = {
                storyBusy = true
                storyNotice = "AI story ideas ban rahe hain..."
                requestEpisodeStoryIdeas(context, prompt, episodeGenre, episodeVoiceLanguage) { ideas, detail ->
                    storyBusy = false; storyIdeas = ideas; storyNotice = detail; selectedStory = ""
                }
            }, enabled = prompt.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size in 5..6 && !storyBusy,
                modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                Text(if (storyBusy) "AI SUGGESTIONS..." else "AI SE 3 STORY SUGGESTIONS", color = Black)
            }
            if (storyNotice.isNotBlank()) Text(storyNotice, color = Gold, fontSize = 11.sp)
            storyIdeas.forEachIndexed { index, idea ->
                Surface(color = if (selectedStory == idea) Red.copy(alpha = .22f) else Panel,
                    shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().clickable { selectedStory = idea }) {
                    Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selectedStory == idea, onClick = { selectedStory = idea })
                        Text("कहानी ${index + 1}: $idea", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            if (selectedStory.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    episodeScriptBusy = true
                    storyNotice = "AI poori kahani ko $episodeParts connected Parts mein likh raha hai..."
                    requestEpisodeParts(context, selectedStory, episodeGenre, episodeVoiceLanguage, episodeVisualStyle, episodeParts) { parts, detail ->
                        episodeScriptBusy = false
                        episodePartScripts = parts
                        partVideoIds.clear()
                        partVideoStatuses.clear()
                        partVideoUrls.clear()
                        partVideoBusy.clear()
                        storyNotice = detail
                    }
                }, enabled = !episodeScriptBusy, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                    Text(if (episodeScriptBusy) "EPISODES LIKHE JA RAHE HAIN..." else "GENERATE FULL STORY • $episodeParts PARTS", color = Black)
                }
                episodePartScripts.forEachIndexed { index, part ->
                    Surface(color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text("PART ${index + 1}", color = Gold, fontWeight = FontWeight.Bold)
                            Text(part, color = Color.White, fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    partVideoBusy[index] = true
                                    partVideoStatuses[index] = "Submitting video request..."
                                    val videoPrompt = "Create a standalone moving-scene AI short video, not a slideshow. Series: $selectedStory. Genre: $episodeGenre. Episode part ${index + 1} of ${episodePartScripts.size}. Maintain visual continuity, same characters and setting. Voice/dialogue language: $episodeVoiceLanguage. Visual style: $episodeVisualStyle. Scene and action: $part. Show motion, camera movement, character expressions and cinematic sound atmosphere. End with a transition/cliffhanger to the next episode. Generate video only."
                                    submitAiGenerationRequest(context, "एआई वीडियो", videoPrompt, "720p", seconds = 12) { success, id, detail ->
                                        partVideoBusy[index] = false
                                        partVideoStatuses[index] = detail
                                        if (success && id.isNotBlank()) {
                                            partVideoIds[index] = id
                                            partVideoBusy[index] = true
                                            partVideoStatuses[index] = "Video request accepted. Automatic status checking started..."
                                            pollEpisodePartVideo(context, id) { status, url, message ->
                                                partVideoBusy[index] = false
                                                partVideoStatuses[index] = "$status • $message"
                                                if (!url.isNullOrBlank()) partVideoUrls[index] = url
                                            }
                                        }
                                    }
                                },
                                enabled = partVideoBusy[index] != true && partVideoIds[index].isNullOrBlank(),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Red)
                            ) {
                                Text(if (partVideoBusy[index] == true) "SUBMITTING PART ${index + 1}..." else "GENERATE PART ${index + 1} AI VIDEO (720p)", color = Color.White)
                            }
                            val jobId = partVideoIds[index].orEmpty()
                            if (jobId.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        partVideoBusy[index] = true
                                        checkAiGenerationStatus(context, jobId) { status, url, detail ->
                                            partVideoBusy[index] = false
                                            partVideoStatuses[index] = detail
                                            partVideoStatuses[index] = "$status • $detail"
                                            if (!url.isNullOrBlank()) partVideoUrls[index] = url
                                        }
                                    },
                                    enabled = partVideoBusy[index] != true && partVideoUrls[index].isNullOrBlank(),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (partVideoBusy[index] == true) "CHECKING..." else "CHECK PART ${index + 1} VIDEO STATUS", color = Gold)
                                }
                            }
                            val videoUrl = partVideoUrls[index].orEmpty()
                            if (videoUrl.isNotBlank()) {
                                Button(
                                    onClick = {
                                        partVideoBusy[index] = true
                                        downloadGeneratedVideoToGallery(context, videoUrl) { _, detail ->
                                            partVideoBusy[index] = false
                                            partVideoStatuses[index] = detail
                                        }
                                    },
                                    enabled = partVideoBusy[index] != true,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold)
                                ) {
                                    Text("DOWNLOAD PART ${index + 1} MP4 TO GALLERY", color = Black)
                                }
                            }
                            partVideoStatuses[index]?.takeIf { it.isNotBlank() }?.let {
                                Text(it, color = Gold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            Text("आवाज़ की भाषा", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Hindi", "Hinglish", "English", "Bhojpuri", "Urdu").forEach { lang ->
                    FilterChip(selected = episodeVoiceLanguage == lang, onClick = { episodeVoiceLanguage = lang }, label = { Text(lang, fontSize = 10.sp) })
                }
            }
            Text("वीडियो स्टाइल", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("3D Animation", "Cartoon", "Realistic").forEach { style ->
                    FilterChip(selected = episodeVisualStyle == style, onClick = { episodeVisualStyle = style }, label = { Text(style, fontSize = 10.sp) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Cinematic", "Village Style", "Horror Style").forEach { style ->
                    FilterChip(selected = episodeVisualStyle == style, onClick = { episodeVisualStyle = style }, label = { Text(style, fontSize = 10.sp) })
                }
            }
            Text("कितने छोटे Parts?  $episodeParts", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Slider(value = episodeParts.toFloat(), onValueChange = { episodeParts = it.toInt() }, valueRange = 5f..6f)
            Button(onClick = {
                if (selectedStory.isBlank()) storyNotice = "Pehle ek story select karein."
                else {
                    onPrompt("IDEA: $prompt\\nGENRE: $episodeGenre\\nSELECTED STORY: $selectedStory\\nVOICE: $episodeVoiceLanguage\\nVIDEO STYLE: $episodeVisualStyle\\nPARTS: $episodeParts\\nCreate connected short episodes with a cliffhanger in every part.")
                    storyNotice = "Settings save ho gayi. Agnes AI provider configured hone par har Part ka 720p video generate hoga; Flash model 4–12 second clips banata hai."
                }
            }, enabled = selectedStory.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                Text("NEXT • SETTINGS CONFIRM", color = Color.White)
            }
        }
        Text("OUTPUT / DRAFT QUALITY", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        if (type == "एआई वीडियो") {
            Text("Current AI video provider output is fixed at 720p. 1080p and 4K rendering are not enabled yet.", color = Color.LightGray, fontSize = 11.sp)
        } else if (type == "एआई फोटो") {
            Text("AI Photo currently returns a square image up to 1024 × 1024 pixels; 4K image output is not enabled.", color = Color.LightGray, fontSize = 11.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("720p", "1080p", "4K").forEach {
                FilterChip(selected = quality == it, onClick = { onQuality(it) }, label = { Text(it) })
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = onSave, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
            Text("SAVE PROJECT DRAFT", color = Color.White)
        }
        if (notice.isNotBlank()) Text(notice, color = Gold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(8.dp))
        if (type != "Script Writer" && type != "एआई वीडियो" && type != "एआई आवाज़") {
            Button(onClick = onGenerate, enabled = !generationBusy, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                Text(if (generationBusy) "SUBMITTING AI REQUEST..." else "GENERATE AI PHOTO", color = Black)
            }
            if (generationNotice.isNotBlank()) Text(generationNotice, color = Gold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        if (generationId.isNotBlank() && type == "एआई वीडियो") {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onCheckStatus, enabled = !generationBusy, modifier = Modifier.fillMaxWidth()) {
                Text(if (generationBusy) "CHECKING..." else "CHECK GENERATION STATUS", color = Gold)
            }
        }
        if (generationResultUrl.isNotBlank()) {
            var downloadBusy by remember { mutableStateOf(false) }
            var downloadNotice by remember { mutableStateOf("") }
            Text("YOUR GENERATED AI VIDEO IS READY", color = Gold, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Button(
                onClick = {
                    downloadBusy = true
                    downloadNotice = "MP4 download ho raha hai..."
                    downloadGeneratedVideoToGallery(context, generationResultUrl) { success, detail ->
                        downloadBusy = false
                        downloadNotice = detail
                    }
                },
                enabled = !downloadBusy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Gold)
            ) {
                Text(if (downloadBusy) "DOWNLOADING MP4..." else "DOWNLOAD MP4 TO PHONE", color = Black)
            }
            TextButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(generationResultUrl))) } }) {
                Text("OPEN VIDEO LINK", color = Gold)
            }
            OutlinedButton(onClick = { aiVideoVoicePicker.launch("audio/*") }, enabled = !aiVideoSyncBusy, modifier = Modifier.fillMaxWidth()) {
                Text(if (aiVideoVoiceUri == null) "VOICE AUDIO चुनें और VIDEO से SYNC करें" else "VOICE SELECTED • CHANGE", color = Gold)
            }
            Button(onClick = {
                val voiceUri = aiVideoVoiceUri
                if (voiceUri == null) aiVideoSyncNotice = "Pehle narration audio select karein."
                else {
                    aiVideoSyncBusy = true
                    aiVideoSyncNotice = "Voice aur AI video sync karke MP4 render ho raha hai..."
                    mergeAiVideoWithVoice(context, Uri.parse(generationResultUrl), voiceUri) { success, detail ->
                        aiVideoSyncBusy = false
                        aiVideoSyncNotice = detail
                    }
                }
            }, enabled = !aiVideoSyncBusy && aiVideoVoiceUri != null, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                Text(if (aiVideoSyncBusy) "VOICE-VIDEO SYNC HO RAHA HAI..." else "SYNC VOICE + EXPORT FINAL MP4", color = Color.White)
            }
            if (aiVideoSyncNotice.isNotBlank()) Text(aiVideoSyncNotice, color = Gold, fontSize = 11.sp)
            if (downloadNotice.isNotBlank()) Text(downloadNotice, color = Gold, fontSize = 11.sp)
        }
        Spacer(Modifier.height(10.dp))
        if (type == "Script Writer") {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onGenerate,
                enabled = prompt.isNotBlank() && !generationBusy,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Red)
            ) { Text(if (generationBusy) "AI SCREENPLAY LIKHI JA RAHI HAI..." else "AI SE FULL SCREENPLAY LIKHEIN", color = Color.White) }
            if (generationNotice.isNotBlank()) Text(generationNotice, color = Gold, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { offlineScript = buildOfflineScript(prompt) },
                enabled = prompt.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Gold)
            ) { Text("पूरी स्क्रिप्ट तैयार करें", color = Black) }
            if (offlineScript.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(offlineScript, color = Color.White, modifier = Modifier.padding(14.dp), fontSize = 13.sp)
                }
            }
            Text("Offline template-based script builder. It works without an AI API; it is not cloud AI.", color = Color.LightGray, fontSize = 11.sp)
        }
        if (type == "एआई वीडियो") {
            Spacer(Modifier.height(10.dp))
            Text("OFFLINE VIDEO STORYBOARD", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Prompt se 7-scene script, narration aur editing cues banayein. Yeh planning tool ke saath photo slideshow MP4 export bhi deta hai; AI moving scenes alag feature hain.",
                color = Color.LightGray, fontSize = 11.sp)
            Button(
                onClick = { offlineScript = buildOfflineScript(prompt) },
                enabled = prompt.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Red)
            ) { Text("BUILD 7-SCENE VIDEO PLAN", color = Color.White) }
            if (offlineScript.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(offlineScript, color = Color.White, modifier = Modifier.padding(14.dp), fontSize = 13.sp)
                }
            }
        }
        if (type == "एआई वीडियो") {
            Spacer(Modifier.height(12.dp))
            Text("PHOTO SLIDESHOW TO MP4", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Gallery se 2 ya zyada photos chunein. Har photo 3 second rahegi. Export phone par offline hoga.", color = Color.LightGray, fontSize = 11.sp)
            OutlinedButton(onClick = { slideshowPicker.launch("image/*") }, enabled = !exportBusy, modifier = Modifier.fillMaxWidth()) {
                Text("PHOTOS CHUNEIN (" + slideshowUris.size + ")", color = Gold)
            }
            OutlinedButton(onClick = { voiceAudioPicker.launch("audio/*") }, enabled = !exportBusy, modifier = Modifier.fillMaxWidth()) {
                Text(if (voiceAudioUri == null) "VOICE-OVER AUDIO चुनें (OPTIONAL)" else "VOICE-OVER AUDIO SELECTED • CHANGE", color = Gold)
            }
            OutlinedButton(onClick = { backgroundMusicPicker.launch("audio/*") }, enabled = !exportBusy, modifier = Modifier.fillMaxWidth()) {
                Text(if (backgroundMusicUri == null) "BACKGROUND MUSIC चुनें (OPTIONAL)" else "BACKGROUND MUSIC SELECTED • CHANGE", color = Gold)
            }
            Text("Background music volume: ${(backgroundMusicVolume * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
            Slider(value = backgroundMusicVolume, onValueChange = { backgroundMusicVolume = it }, valueRange = 0f..1f, enabled = !exportBusy)
            Button(onClick = {
                exportBusy = true
                exportNotice = "MP4 render ho raha hai. App ko khula rakhein..."
                val narration = voiceAudioUri
                val music = backgroundMusicUri
                if (narration != null || music != null) {
                    exportPhotoSlideshowWithVoice(context, slideshowUris, narration, music, backgroundMusicVolume) { _, detail -> exportBusy = false; exportNotice = detail }
                } else {
                    exportPhotoSlideshow(context, slideshowUris) { _, detail -> exportBusy = false; exportNotice = detail }
                }
            }, enabled = !exportBusy && slideshowUris.size >= 2, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                Text(if (exportBusy) "MP4 EXPORT HO RAHA HAI..." else if (voiceAudioUri != null) "VOICE-OVER के साथ MP4 EXPORT" else "OFFLINE MP4 EXPORT", color = Color.White)
            }
            if (exportNotice.isNotBlank()) Text(exportNotice, color = Gold, fontSize = 11.sp)
        }
        if (type == "एआई आवाज़") {
            var voiceLanguage by remember { mutableStateOf("Hindi") }
            var voiceMenu by remember { mutableStateOf(false) }
            var voiceChoiceMenu by remember { mutableStateOf(false) }
            var selectedVoiceName by remember { mutableStateOf("") }
            var speechRate by remember { mutableFloatStateOf(1.0f) }
            var speechPitch by remember { mutableFloatStateOf(1.0f) }
            val voiceLocale = when (voiceLanguage) {
                "English" -> Locale.forLanguageTag("en-IN")
                "Urdu" -> Locale.forLanguageTag("ur-PK")
                "Bhojpuri" -> Locale.forLanguageTag("bho-IN")
                else -> Locale.forLanguageTag("hi-IN")
            }
            val deviceVoices = localTts.voices?.filter { it.locale.language == voiceLocale.language }
                ?.sortedBy { it.name } ?: emptyList()
            Spacer(Modifier.height(10.dp))
            Text("VOICE LANGUAGE", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Box {
                OutlinedButton(onClick = { voiceMenu = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("$voiceLanguage  ▾", color = Gold)
                }
                DropdownMenu(expanded = voiceMenu, onDismissRequest = { voiceMenu = false }) {
                    listOf("Hindi", "Hinglish", "English", "Bhojpuri", "Urdu").forEach { option ->
                        DropdownMenuItem(text = { Text(option) }, onClick = {
                            voiceLanguage = option
                            selectedVoiceName = ""
                            voiceMenu = false
                        })
                    }
                }
            }
            Text("DEVICE VOICE", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Box {
                OutlinedButton(onClick = { voiceChoiceMenu = true }, enabled = ttsReady && deviceVoices.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()) {
                    Text(if (selectedVoiceName.isBlank()) "Default installed voice  ▾" else "$selectedVoiceName  ▾", color = Gold)
                }
                DropdownMenu(expanded = voiceChoiceMenu, onDismissRequest = { voiceChoiceMenu = false }) {
                    deviceVoices.forEach { voice ->
                        DropdownMenuItem(text = { Text(voice.name) }, onClick = {
                            selectedVoiceName = voice.name
                            voiceChoiceMenu = false
                        })
                    }
                }
            }
            Text("SPEAKING SPEED  ${String.format("%.1fx", speechRate)}", color = Gold, fontSize = 11.sp)
            Slider(value = speechRate, onValueChange = { speechRate = it }, valueRange = 0.7f..1.3f)
            Text("VOICE PITCH  ${String.format("%.1fx", speechPitch)}", color = Gold, fontSize = 11.sp)
            Slider(value = speechPitch, onValueChange = { speechPitch = it }, valueRange = 0.7f..1.3f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val status = localTts.setLanguage(voiceLocale)
                    if (status == TextToSpeech.LANG_MISSING_DATA || status == TextToSpeech.LANG_NOT_SUPPORTED) {
                        voiceNotice = "$voiceLanguage voice is not installed on this device. Install its speech data in Android Text-to-Speech settings."
                    } else {
                        val chosen = deviceVoices.firstOrNull { it.name == selectedVoiceName }
                        if (chosen != null) localTts.voice = chosen
                        localTts.setSpeechRate(speechRate)
                        localTts.setPitch(speechPitch)
                        localTts.speak(prompt, TextToSpeech.QUEUE_FLUSH, null, "billa-offline-preview")
                        voiceNotice = "Playing installed $voiceLanguage device voice. Free local preview; voice availability depends on this phone."
                    }
                }, enabled = ttsReady && prompt.isNotBlank(), modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
                    Text("PLAY VOICE", color = Black)
                }
                OutlinedButton(onClick = { localTts.stop(); voiceNotice = "Voice stopped." }, enabled = ttsReady) {
                    Text("STOP", color = Gold)
                }
            }
            if (voiceNotice.isNotBlank()) Text(voiceNotice, color = Gold, fontSize = 11.sp)
            Text("Hinglish uses the Hindi voice. Bhojpuri/Urdu work only if your phone has a compatible installed voice. This is local device TTS, not a cloud AI voice clone; male/female choices depend on voices installed on your phone.",
                color = Color.LightGray, fontSize = 11.sp)
        }
        Text("₹0 FREE MODE: Local voice preview and offline drafts work without paid APIs. Cloud AI video rendering and downloadable studio-grade voice generation are still under development.",
            color = Color.Gray, fontSize = 11.sp)
    }
}

private fun buildOfflineScript(idea: String): String {
    val topic = idea.trim().ifBlank { "Billa Badmas ki ek zabardast kahani" }.take(220)
    val title = topic.split(Regex("[.!?]")).firstOrNull()?.take(70)?.ifBlank { "एक दमदार कहानी" } ?: "एक दमदार कहानी"
    val scenes = listOf(
        Triple("ओपनिंग हुक", "0:00–0:15", "पहले ही शॉट में $topic का सबसे रहस्यमय या रोमांचक पल दिखाएँ। तेज़ क्लोज़-अप, बड़ा सवाल और दमदार साउंड हिट।"),
        Triple("कहानी की शुरुआत", "0:15–0:45", "मुख्य किरदार और जगह दिखाएँ। दर्शक को समझाएँ कि किरदार क्या चाहता है और उसके लिए यह क्यों ज़रूरी है।"),
        Triple("समस्या सामने आती है", "0:45–1:15", "एक बड़ी रुकावट या विरोधी सामने आए। कैमरा किरदार के चेहरे, माहौल और प्रतिक्रिया पर कट करे।"),
        Triple("पहला मुकाबला", "1:15–1:50", "किरदार पहली कोशिश करे। तनाव बढ़े, योजना में कमी दिखे और कहानी में नया मोड़ आए।"),
        Triple("बड़ा ट्विस्ट", "1:50–2:20", "ऐसी जानकारी सामने आए जो दर्शक की उम्मीद बदल दे। संगीत रोककर एक छोटा dramatic pause दें।"),
        Triple("क्लाइमैक्स", "2:20–3:00", "किरदार हिम्मत और समझदारी से अंतिम चुनौती का सामना करे। तेज़ कट, wide shot और reaction shot इस्तेमाल करें।"),
        Triple("दमदार अंत", "3:00–3:20", "कहानी का नतीजा दिखाएँ, आखिरी यादगार संवाद दें और अगले भाग के लिए छोटा suspense छोड़ें।")
    )
    return buildString {
        appendLine("शीर्षक: $title")
        appendLine("आपका आइडिया: $topic")
        appendLine("फॉर्मेट: पूरी हिंदी शॉर्ट फिल्म / वीडियो स्क्रिप्ट")
        appendLine("अनुमानित अवधि: 3 मिनट 20 सेकंड")
        appendLine("टोन: सिनेमैटिक, भावनात्मक और रोमांचक")
        appendLine()
        scenes.forEachIndexed { index, scene ->
            appendLine("सीन \${index + 1}: \${scene.first} (\${scene.second})")
            appendLine("विजुअल: \${scene.third}")
            appendLine("वॉइसओवर: आज की कहानी में $topic — और आगे जो होगा, उसकी किसी ने उम्मीद नहीं की।")
            appendLine("डायलॉग: मुख्य किरदार बोले — मैं पीछे हटने वालों में से नहीं हूँ। सच सामने लाकर रहूँगा!")
            appendLine("एडिट: हिंदी सबटाइटल, साफ़ संवाद, सीन के मूड के अनुसार संगीत और ट्रांज़िशन।")
            appendLine()
        }
        appendLine("अंतिम CTA: वीडियो पसंद आए तो BILLA BADMAS AI STUDIO को फॉलो करें।")
        appendLine("नोट: यह डिवाइस पर बना ऑफलाइन ड्राफ्ट है; इसे अपने किरदारों और असली संवादों से और बेहतर करें।")
    }
}

@Composable
private fun ProjectsScreen(projects: List<String>, cloudBusy: Boolean, cloudNotice: String, onRestore: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("मेरे प्रोजेक्ट", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onRestore, enabled = !cloudBusy, modifier = Modifier.fillMaxWidth()) {
            Text(if (cloudBusy) "RESTORING..." else "RESTORE CLOUD DRAFTS", color = Gold)
        }
        if (cloudNotice.isNotBlank()) Text(cloudNotice, color = Gold, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
        if (projects.isEmpty()) Text("Abhi koi project nahi hai. बनाएँ tab se pehla draft banayein.", color = Color.LightGray)
        else Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            projects.forEach { project ->
                Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(project, color = Color.White, modifier = Modifier.padding(15.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileScreen(language: String, count: Int, email: String, onSignOut: () -> Unit) {
    val profileBitmap = remember {
        runCatching {
            val bytes = Base64.decode(PROFILE_PHOTO_BASE64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text("YOUR STUDIO", color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(14.dp))
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (profileBitmap != null) {
                    Image(bitmap = profileBitmap, contentDescription = "Profile photo",
                        modifier = Modifier.size(116.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop)
                }
                Spacer(Modifier.height(12.dp))
                Text("BILLA BADMAS AI STUDIO", color = Color.White, fontWeight = FontWeight.Bold)
                Text("CREATE WITHOUT LIMITS", color = Gold, fontSize = 11.sp)
                Spacer(Modifier.height(10.dp))
                Text("Signed in: $email", color = Color.LightGray)
                Text("App language: $language", color = Color.LightGray)
                Text("Draft projects: $count", color = Color.LightGray)
                Text("Plan: Free testing build", color = Color.LightGray)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Device drafts are stored locally. Cloud drafts, support tickets and private media use Firebase-verified Supabase access. AI tools depend on provider credentials, availability and usage limits.", color = Color.Gray, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onSignOut) { Text("SIGN OUT", color = Gold) }
    }
}

@Composable
private fun AuthScreen(
    busy: Boolean,
    error: String,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Black).verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("BILLA BADMAS", color = Gold, fontSize = 28.sp, fontWeight = FontWeight.Black)
        Text("AI STUDIO • CREATE WITHOUT LIMITS", color = Color.LightGray, fontSize = 11.sp)
        Spacer(Modifier.height(28.dp))
        Text(if (isSignUp) "CREATE ACCOUNT" else "WELCOME BACK", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Password") }, singleLine = true)
        if (isSignUp) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(value = confirm, onValueChange = { confirm = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Confirm password") }, singleLine = true)
        }
        if (error.isNotBlank()) Text(error, color = Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = {
                if (isSignUp) onSignUp(email, password) else onSignIn(email, password)
            },
            enabled = !busy && email.contains("@") && password.length >= 6 && (!isSignUp || password == confirm),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Red)
        ) { Text(if (busy) "PLEASE WAIT..." else if (isSignUp) "CREATE ACCOUNT" else "SIGN IN", color = Color.White) }
        TextButton(onClick = { isSignUp = !isSignUp; confirm = "" }) {
            Text(if (isSignUp) "Already have an account? Sign in" else "New here? बनाएँ account", color = Gold)
        }
        Text("Email/password provider must be enabled in Firebase Console.", color = Color.Gray, fontSize = 11.sp)
    }
}


private fun callFirebaseData(
    payload: JSONObject,
    onResult: (Int, JSONObject) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) { onResult(401, JSONObject().put("message", "Login required")); return }
    user.getIdToken(true).addOnSuccessListener { tokenResult ->
        val token = tokenResult.token
        if (token.isNullOrBlank()) { onResult(401, JSONObject().put("message", "Firebase token missing")); return@addOnSuccessListener }
        Thread {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL("${BuildConfig.SUPABASE_URL}/functions/v1/firebase-data").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"; connectTimeout = 20000; readTimeout = 90000; doOutput = true
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                }
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload.toString()) }
                val code = connection.responseCode
                val raw = (if (code in 200..299) connection.inputStream else connection.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val data = try { JSONObject(raw) } catch (_: Exception) { JSONObject().put("message", raw.take(300)) }
                android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(code, data) }
            } catch (e: Exception) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(0, JSONObject().put("message", e.localizedMessage ?: "Network error"))
                }
            } finally { connection?.disconnect() }
        }.start()
    }.addOnFailureListener {
        onResult(401, JSONObject().put("message", it.localizedMessage ?: "Firebase token error"))
    }
}


private fun syncDraftToSupabase(
    context: Context, projectType: String, prompt: String, quality: String,
    onResult: (Boolean, String) -> Unit
) {
    val payload = JSONObject().apply {
        put("action", "draft_save"); put("title", prompt.take(120))
        put("project_type", projectType); put("prompt", prompt); put("quality", quality)
    }
    callFirebaseData(payload) { code, data ->
        val ok = code in 200..299 && data.optBoolean("success")
        onResult(ok, if (ok) "Synced" else data.optString("message").ifBlank { data.optString("detail").ifBlank { "HTTP $code" } })
    }
}


private var restoredItemsCache: List<String> = emptyList()


private fun restoreDraftsFromSupabase(onResult: (Boolean, Int, String) -> Unit) {
    callFirebaseData(JSONObject().put("action", "draft_list")) { code, data ->
        if (code in 200..299 && data.optBoolean("success")) {
            val array = data.optJSONArray("items") ?: JSONArray()
            val items = mutableListOf<String>()
            for (i in 0 until array.length()) {
                val row = array.optJSONObject(i) ?: continue
                val title = row.optString("title", "Untitled")
                val projectType = row.optString("project_type", "Project")
                val settings = row.optJSONObject("settings") ?: JSONObject()
                items.add("$projectType • ${title.take(55)} • ${settings.optString("quality", "1080p")}")
            }
            restoredItemsCache = items
            onResult(true, items.size, "Cloud drafts restored.")
        } else onResult(false, 0, data.optString("message").ifBlank { data.optString("detail").ifBlank { "HTTP $code" } })
    }
}


@Composable
private fun SupportScreen(onSubmit: (String, String, (Boolean, String) -> Unit) -> Unit) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("ग्राहक सहायता", color = Gold, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text("Apni problem likhein. सहायता ticket aapke account se save hoga.", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = subject, onValueChange = { subject = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("विषय") }, singleLine = true)
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("अपनी समस्या बताएँ") }, minLines = 5)
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            busy = true
            notice = "Ticket submit ho raha hai..."
            onSubmit(subject.trim(), message.trim()) { success, detail ->
                busy = false
                notice = if (success) "सहायता ticket submit ho gaya. Ticket status: OPEN." else "Ticket submit nahi hua: $detail"
                if (success) { subject = ""; message = "" }
            }
        }, enabled = !busy && subject.trim().length >= 3 && message.trim().length >= 10,
            modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
            Text(if (busy) "भेजा जा रहा है..." else "सहायता अनुरोध भेजें", color = Color.White)
        }
        if (notice.isNotBlank()) Text(notice, color = Gold, fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
    }
}

private fun submitSupportTicket(subject: String, message: String, onResult: (Boolean, String) -> Unit) {
    if (subject.trim().length < 3 || message.trim().length < 10) {
        onResult(false, "विषय कम से कम 3 और message कम से कम 10 अक्षर का होना चाहिए.")
        return
    }
    val payload = JSONObject().put("action", "support_submit")
        .put("subject", subject.trim()).put("message", message.trim())
    callFirebaseData(payload) { code, data ->
        val ok = code in 200..299 && data.optBoolean("success")
        onResult(ok, if (ok) "Support request submit ho gayi." else data.optString("message").ifBlank { data.optString("detail").ifBlank { "HTTP $code" } })
    }
}


@Composable
private fun MediaScreen(onUpload: (Uri, (Boolean, String) -> Unit) -> Unit) {
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("Images, audio aur videos ko private cloud storage mein upload karein.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            busy = true
            notice = "File upload ho rahi hai..."
            onUpload(uri) { success, detail ->
                busy = false
                notice = if (success) "Upload successful: $detail" else "Upload failed: $detail"
            }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("मेरी मीडिया", color = Gold, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text("Private storage • Only your account can access uploaded files.", color = Color.LightGray, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("फोटो / वीडियो / ऑडियो अपलोड करें", color = Gold, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Maximum 4 MB per file for secure cloud upload.", color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = { picker.launch("*/*") }, enabled = !busy, modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text(if (busy) "अपलोड हो रहा है..." else "फ़ाइल चुनें और अपलोड करें", color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(notice, color = Gold, fontSize = 12.sp)
    }
}

private fun uploadMediaToSupabase(context: Context, uri: Uri, onResult: (Boolean, String) -> Unit) {
    val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
    val allowed = listOf("image/jpeg", "image/png", "image/webp", "video/mp4", "audio/mpeg", "audio/wav")
    if (mime !in allowed) { onResult(false, "Unsupported file type: $mime"); return }
    Thread {
        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val out = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > 4 * 1024 * 1024) throw IllegalArgumentException("Maximum upload size is 4 MB for secure cloud upload.")
                    out.write(buffer, 0, count)
                }
                out.toByteArray()
            } ?: throw IllegalStateException("Selected file could not be opened.")
            val payload = JSONObject().put("action", "media_upload")
                .put("mime_type", mime)
                .put("file_base64", android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP))
            callFirebaseData(payload) { code, data ->
                val ok = code in 200..299 && data.optBoolean("success")
                onResult(ok, if (ok) "Private file cloud mein save ho gayi (${bytes.size / 1024} KB)." else data.optString("message").ifBlank { data.optString("detail").ifBlank { "HTTP $code" } })
            }
        } catch (e: Exception) {
            android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(false, e.localizedMessage ?: "Upload error") }
        }
    }.start()
}


private fun saveGeneratedImageToGallery(context: Context, encoded: String, mimeType: String): Boolean {
    return try {
        val bytes = android.util.Base64.decode(encoded, android.util.Base64.DEFAULT)
        if (bytes.isEmpty() || bytes.size > 20 * 1024 * 1024) return false
        val extension = if (mimeType.contains("jpeg", true)) "jpg" else "png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "BillaBadmas_AI_" + System.currentTimeMillis() + ".$extension")
            put(MediaStore.Images.Media.MIME_TYPE, if (extension == "jpg") "image/jpeg" else "image/png")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BillaBadmas")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return false
        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return false
        if (Build.VERSION.SDK_INT >= 29) {
            context.contentResolver.update(uri, ContentValues().apply {
                put(MediaStore.Images.Media.IS_PENDING, 0)
            }, null, null)
        }
        true
    } catch (_: Exception) { false }
}


private fun submitAiGenerationRequest(
    context: Context,
    type: String,
    prompt: String,
    quality: String,
    seconds: Int = 5,
    onResult: (Boolean, String, String) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) { onResult(false, "", "Login required"); return }
    user.getIdToken(true).addOnSuccessListener { tokenResult ->
        val token = tokenResult.token
        if (token.isNullOrBlank()) { onResult(false, "", "Firebase token missing"); return@addOnSuccessListener }
        Thread {
            var connection: HttpURLConnection? = null
            try {
                val endpoint = "${BuildConfig.SUPABASE_URL}/functions/v1/ai-generate"
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20000
                    readTimeout = 30000
                    doOutput = true
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                }
                val payload = JSONObject().apply {
                    put("type", when (type) { "एआई वीडियो" -> "AI Video"; "एआई फोटो" -> "AI Photo"; "एआई आवाज़" -> "AI Voice"; else -> type })
                    put("prompt", prompt.trim())
                    put("quality", quality)
                    put("language", "Hindi")
                    if (type == "एआई वीडियो") put("seconds", seconds.coerceIn(4, 12))
                }.toString()
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload) }
                val code = connection.responseCode
                val raw = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                val data = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
                val message = data.optString("message").ifBlank {
                    data.optString("detail").ifBlank { data.optString("error").ifBlank { "HTTP $code" } }
                }
                if (type == "Script Writer" && code in 200..299 && data.optBoolean("generated") &&
                    data.optString("text").isNotBlank()) {
                    val screenplay = data.optString("text")
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        onResult(true, "", "AI screenplay ready:\\n\\n$screenplay")
                    }
                } else if (type == "एआई फोटो" && code in 200..299 && data.optBoolean("generated") &&
                    data.optString("image_base64").isNotBlank()) {
                    val saved = saveGeneratedImageToGallery(context, data.optString("image_base64"), data.optString("mime_type", "image/png"))
                    val display = if (saved) "AI photo generate hokar Gallery/Pictures/BillaBadmas mein save ho gayi."
                        else "AI photo generate hui, lekin Gallery mein save nahi ho saki. Storage space check karein."
                    android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(saved, "", display) }
                } else {
                    val success = type == "एआई वीडियो" && code == 202 && data.optString("id").isNotBlank()
                    val display = if (success) "AI video request queue mein submit ho gayi. $message"
                        else "AI request failed: $message"
                    val id = data.optString("id")
                    android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(success, id, display) }
                }
            } catch (e: Exception) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(false, "", e.localizedMessage ?: "Network error")
                }
            } finally { connection?.disconnect() }
        }.start()
    }.addOnFailureListener { onResult(false, "", it.localizedMessage ?: "Firebase token error") }
}

private fun checkAiVideoProviderStatus(context: Context, onResult: (Boolean, String) -> Unit) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) { onResult(false, "Firebase login required."); return }
    user.getIdToken(true).addOnSuccessListener { tokenResult ->
        val token = tokenResult.token
        if (token.isNullOrBlank()) { onResult(false, "Firebase ID token missing. Sign in again."); return@addOnSuccessListener }
        Thread {
            var connection: HttpURLConnection? = null
            try {
                val endpoint = "${BuildConfig.SUPABASE_URL}/functions/v1/ai-generate"
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15000
                    readTimeout = 20000
                    doOutput = true
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                }
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use {
                    it.write(JSONObject().put("action", "status").toString())
                }
                val code = connection.responseCode
                val raw = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                val data = JSONObject(raw)
                val videoReady = data.optJSONObject("capabilities")?.optBoolean("ai_video", false) == true
                val provider = data.optString("video_provider", "unknown")
                val message = data.optString("message").ifBlank { data.optString("error").ifBlank { "HTTP $code" } }
                val detail = if (videoReady) "AI VIDEO PROVIDER READY • $provider\n$message"
                    else "AI VIDEO NOT CONFIGURED • $provider\n$message\nSupabase Edge Function Secrets mein AGNES_API_KEY add karna zaroori hai."
                android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(videoReady, detail) }
            } catch (e: Exception) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(false, "Provider check failed: ${e.localizedMessage ?: "network error"}")
                }
            } finally { connection?.disconnect() }
        }.start()
    }.addOnFailureListener { onResult(false, "Firebase token error: ${it.localizedMessage ?: "unknown"}") }
}

private fun checkAiGenerationStatus(
    context: Context,
    id: String,
    onResult: (String, String?, String) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) { onResult("failed", null, "Login required"); return }
    user.getIdToken(true).addOnSuccessListener { tokenResult ->
        val token = tokenResult.token
        if (token.isNullOrBlank()) { onResult("failed", null, "Firebase token missing"); return@addOnSuccessListener }
        Thread {
            var connection: HttpURLConnection? = null
            try {
                val endpoint = "${BuildConfig.SUPABASE_URL}/functions/v1/ai-generate"
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20000
                    readTimeout = 90000
                    doOutput = true
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                }
                val payload = JSONObject().apply { put("action", "status"); put("id", id) }.toString()
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload) }
                val code = connection.responseCode
                val raw = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                val data = try { JSONObject(raw) } catch (_: Exception) { JSONObject() }
                val status = data.optString("status", "failed")
                val url = data.optString("result_url").takeIf { it.startsWith("https://") }
                val detail = when (status) {
                    "completed" -> "AI video ready. OPEN / DOWNLOAD RESULT se MP4 kholein."
                    "processing" -> "AI video processing mein hai. Kuch der baad dobara check karein."
                    "queued" -> "AI video queue mein hai. Queue busy ho sakti hai; kuch der baad check karein."
                    else -> data.optString("message").ifBlank { data.optString("error").ifBlank { "HTTP $code" } }
                }
                android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(status, url, detail) }
            } catch (e: Exception) {
                android.os.Handler(android.os.Looper.getMainLooper()).post { onResult("failed", null, e.localizedMessage ?: "Status check failed") }
            } finally { connection?.disconnect() }
        }.start()
    }.addOnFailureListener { onResult("failed", null, it.localizedMessage ?: "Firebase token error") }
}

private fun downloadGeneratedVideoToGallery(context: Context, videoUrl: String, onResult: (Boolean, String) -> Unit) {
    if (!videoUrl.startsWith("https://")) {
        onResult(false, "Secure HTTPS video link required.")
        return
    }
    Thread {
        var connection: HttpURLConnection? = null
        var savedUri: Uri? = null
        try {
            connection = (URL(videoUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 20000
                readTimeout = 120000
                instanceFollowRedirects = true
            }
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Video download failed: HTTP $code")
            val mime = connection.contentType?.substringBefore(";")?.trim().orEmpty()
            if (mime.isNotBlank() && !mime.startsWith("video/") && mime != "application/octet-stream") {
                throw IllegalStateException("Server ne MP4 video nahi bheja ($mime).")
            }
            val fileName = "BillaBadmas_AI_" + System.currentTimeMillis() + ".mp4"
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/BillaBadmas")
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
                savedUri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("Gallery mein file create nahi hui.")
                val target = context.contentResolver.openOutputStream(savedUri!!)
                    ?: throw IllegalStateException("Gallery output stream nahi khula.")
                target.use { output ->
                    connection.inputStream.use { input ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            if (total > 1024L * 1024L * 1024L) throw IllegalStateException("Video 1 GB se bada hai; download roka gaya.")
                            output.write(buffer, 0, count)
                        }
                        if (total == 0L) throw IllegalStateException("Downloaded video empty hai.")
                    }
                }
                context.contentResolver.update(savedUri!!, ContentValues().apply {
                    put(MediaStore.Video.Media.IS_PENDING, 0)
                }, null, null)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(true, "MP4 Gallery ke Movies/BillaBadmas folder mein save ho gaya.")
                }
            } else {
                val folder = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                    ?: throw IllegalStateException("Phone storage folder unavailable.")
                val output = File(folder, fileName)
                connection.inputStream.use { input ->
                    output.outputStream().use { stream ->
                        val buffer = ByteArray(64 * 1024)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            if (total > 1024L * 1024L * 1024L) throw IllegalStateException("Video 1 GB se bada hai; download roka gaya.")
                            stream.write(buffer, 0, count)
                        }
                        if (total == 0L) throw IllegalStateException("Downloaded video empty hai.")
                    }
                }
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(true, "MP4 app ke Movies folder mein save ho gaya: $fileName")
                }
            }
        } catch (e: Exception) {
            savedUri?.let { runCatching { context.contentResolver.delete(it, null, null) } }
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                onResult(false, "MP4 save nahi hua: " + (e.localizedMessage ?: "unknown error"))
            }
        } finally {
            connection?.disconnect()
        }
    }.start()
}

private fun createFreeAnimatedVideo(context: Context, prompt: String, onResult: (Boolean, String) -> Unit) {
    Thread {
        val frames = mutableListOf<File>()
        try {
            val words = prompt.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.size != 5) throw IllegalArgumentException("Exactly 5 words required.")
            val title = words.joinToString(" ").uppercase()
            for (scene in 0 until 5) for (frame in 0 until 10) {
                val bitmap = android.graphics.Bitmap.createBitmap(720, 1280, android.graphics.Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                paint.shader = android.graphics.LinearGradient(0f, 0f, 720f, 1280f, intArrayOf(0xFF090D20.toInt(), 0xFF35102D.toInt(), 0xFF080808.toInt()), null, android.graphics.Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, 720f, 1280f, paint); paint.shader = null
                paint.color = 0x33FFC857; canvas.drawCircle(90f + scene * 105f + frame * 12f, 280f + kotlin.math.sin(frame.toDouble()).toFloat() * 55f, 115f, paint)
                paint.color = 0x55E63946; canvas.drawCircle(650f - frame * 10f, 980f - scene * 30f, 145f, paint)
                paint.textAlign = android.graphics.Paint.Align.CENTER
                paint.typeface = android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.BOLD)
                paint.color = 0xFFFFC857.toInt(); paint.textSize = 30f; canvas.drawText("BILLA BADMAS AI STUDIO", 360f, 135f, paint)
                paint.color = android.graphics.Color.WHITE; paint.textSize = 43f
                title.chunked(18).forEachIndexed { i, line -> canvas.drawText(line, 360f, 560f + i * 62f, paint) }
                paint.color = 0xFFFFC857.toInt(); paint.textSize = 30f; canvas.drawText("CHAPTER 0${scene + 1}", 360f, 850f, paint)
                paint.color = android.graphics.Color.WHITE; paint.textSize = 34f
                canvas.drawText(listOf("THE BEGINNING", "A NEW CHALLENGE", "THE BIG TWIST", "THE FINAL MOVE", "THE END")[scene], 360f, 925f, paint)
                paint.color = 0xFFAAAAAA.toInt(); paint.textSize = 22f; canvas.drawText("FREE • OFFLINE • 720p", 360f, 1160f, paint)
                val file = File(context.cacheDir, "bb-frame-${scene}-${frame}.png")
                file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }; bitmap.recycle(); frames.add(file)
            }
            val output = File(context.cacheDir, "BillaBadmas_Free_${System.currentTimeMillis()}.mp4")
            val items = frames.map { file -> EditedMediaItem.Builder(MediaItem.Builder().setUri(Uri.fromFile(file)).setImageDurationMs(200).build()).setFrameRate(30).build() }
            val composition = Composition.Builder(EditedMediaItemSequence.Builder(items).build()).build()
            val transformer = Transformer.Builder(context).addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    Thread {
                        var saved: Uri? = null
                        try {
                            if (Build.VERSION.SDK_INT >= 29) {
                                val values = ContentValues().apply { put(MediaStore.Video.Media.DISPLAY_NAME, "BillaBadmas_Free_${System.currentTimeMillis()}.mp4"); put(MediaStore.Video.Media.MIME_TYPE, "video/mp4"); put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/BillaBadmas"); put(MediaStore.Video.Media.IS_PENDING, 1) }
                                saved = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: throw IllegalStateException("Gallery file create nahi hui.")
                                context.contentResolver.openOutputStream(saved!!)?.use { out -> output.inputStream().use { it.copyTo(out) } } ?: throw IllegalStateException("Gallery stream nahi khula.")
                                context.contentResolver.update(saved!!, ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }, null, null)
                            } else { val folder = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: throw IllegalStateException("Movies folder unavailable."); output.copyTo(File(folder, output.name), overwrite = true) }
                            output.delete(); frames.forEach { it.delete() }
                            android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(true, "Free animated MP4 Movies/BillaBadmas folder mein save ho gaya.") }
                        } catch (e: Exception) { saved?.let { runCatching { context.contentResolver.delete(it, null, null) } }; android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(false, "Save error: ${e.localizedMessage ?: "unknown"}") } }
                    }.start()
                }
                override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) { frames.forEach { it.delete() }; android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(false, "Render error: ${exportException.localizedMessage ?: "unknown"}") } }
            }).build()
            transformer.start(composition, output.absolutePath)
        } catch (e: Exception) { frames.forEach { it.delete() }; android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(false, "Video nahi bana: ${e.localizedMessage ?: "unknown"}") } }
    }.start()
}
private fun generateCloudAiVoice(
    context: Context,
    text: String,
    language: String,
    voiceId: String,
    emotion: String,
    onResult: (Boolean, String) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) { onResult(false, "Login required."); return }
    user.getIdToken(true).addOnSuccessListener { tokenResult ->
        val token = tokenResult.token
        if (token.isNullOrBlank()) { onResult(false, "Firebase token missing."); return@addOnSuccessListener }
        Thread {
            var connection: HttpURLConnection? = null
            try {
                val endpoint = "${BuildConfig.SUPABASE_URL}/functions/v1/ai-generate"
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 20000
                    readTimeout = 120000
                    doOutput = true
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                }
                val payload = JSONObject().apply {
                    put("type", "AI Voice")
                    put("prompt", text)
                    put("quality", "1080p")
                    put("language", language)
                    put("voice_id", voiceId)
                    put("emotion", emotion)
                }.toString()
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload) }
                val code = connection.responseCode
                val raw = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                val data = JSONObject(raw)
                if (code !in 200..299 || !data.optBoolean("generated") || data.optString("audio_base64").isBlank()) {
                    throw IllegalStateException(data.optString("message").ifBlank { data.optString("error").ifBlank { "HTTP $code" } })
                }
                val bytes = Base64.decode(data.getString("audio_base64"), Base64.DEFAULT)
                if (bytes.isEmpty()) throw IllegalStateException("Generated audio is empty.")
                val output = File(context.cacheDir, "BillaBadmas_CloudVoice_${System.currentTimeMillis()}.mp3")
                output.writeBytes(bytes)
                val saved = saveGeneratedAudioToGallery(context, output)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(saved, if (saved) "Cloud AI voice MP3 Music/BillaBadmas में save हो गई।" else "AI voice बनी, लेकिन Music folder में save नहीं हो सकी।")
                }
            } catch (e: Exception) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(false, "Cloud AI voice failed: ${e.localizedMessage ?: "unknown error"}")
                }
            } finally { connection?.disconnect() }
        }.start()
    }.addOnFailureListener { onResult(false, it.localizedMessage ?: "Firebase token error") }
}

private fun saveGeneratedAudioToGallery(context: Context, source: File): Boolean {
    return try {
        if (!source.exists() || source.length() == 0L) return false
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, source.name)
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg")
                put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/BillaBadmas")
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Audio file create nahi hui")
            context.contentResolver.openOutputStream(uri)?.use { out -> source.inputStream().use { it.copyTo(out) } }
                ?: throw IllegalStateException("Audio output stream nahi khula")
            context.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
        } else {
            val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "BillaBadmas")
            if (!folder.exists()) folder.mkdirs()
            source.copyTo(File(folder, source.name), overwrite = true)
        }
        source.delete()
        true
    } catch (_: Exception) { false }
}

private fun saveVoiceAudioToGallery(context: Context, source: File): Boolean {
    return try {
        if (!source.exists() || source.length() == 0L) return false
        if (Build.VERSION.SDK_INT >= 29) {
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, source.name)
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/wav")
                put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/BillaBadmas")
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Audio file create nahi hui")
            context.contentResolver.openOutputStream(uri)?.use { out -> source.inputStream().use { it.copyTo(out) } }
                ?: throw IllegalStateException("Audio output stream nahi khula")
            context.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
        } else {
            val folder = File(context.getExternalFilesDir(Environment.DIRECTORY_MUSIC), "BillaBadmas")
            if (!folder.exists()) folder.mkdirs()
            source.copyTo(File(folder, source.name), overwrite = true)
        }
        source.delete()
        true
    } catch (_: Exception) {
        false
    }
}

@OptIn(androidx.media3.common.util.UnstableApi::class)
private fun mergeAiVideoWithVoice(
    context: Context,
    videoUri: Uri,
    voiceUri: Uri,
    onResult: (Boolean, String) -> Unit
) {
    val output = File(context.cacheDir, "BillaBadmas_Synced_${System.currentTimeMillis()}.mp4")
    try {
        val videoItem = EditedMediaItem.Builder(MediaItem.fromUri(videoUri))
            .setRemoveAudio(true)
            .build()
        val voiceItem = EditedMediaItem.Builder(MediaItem.fromUri(voiceUri))
            .setRemoveVideo(true)
            .build()
        val videoSequence = EditedMediaItemSequence.Builder(listOf(videoItem)).build()
        val voiceSequence = EditedMediaItemSequence.Builder(listOf(voiceItem)).build()
        val composition = Composition.Builder(listOf(videoSequence, voiceSequence)).build()
        val transformer = Transformer.Builder(context).addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                Thread {
                    try {
                        if (!output.exists() || output.length() <= 0L) throw IllegalStateException("Synced MP4 empty hai.")
                        if (Build.VERSION.SDK_INT >= 29) {
                            val values = ContentValues().apply {
                                put(MediaStore.Video.Media.DISPLAY_NAME, output.name)
                                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/BillaBadmas")
                                put(MediaStore.Video.Media.IS_PENDING, 1)
                            }
                            val savedUri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                                ?: throw IllegalStateException("Gallery video create nahi hui.")
                            context.contentResolver.openOutputStream(savedUri)?.use { stream ->
                                output.inputStream().use { input -> input.copyTo(stream) }
                            } ?: throw IllegalStateException("Gallery output stream nahi khula.")
                            context.contentResolver.update(savedUri, ContentValues().apply {
                                put(MediaStore.Video.Media.IS_PENDING, 0)
                            }, null, null)
                        } else {
                            val folder = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                                ?: throw IllegalStateException("Movies folder unavailable.")
                            output.copyTo(File(folder, output.name), overwrite = true)
                        }
                        output.delete()
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            onResult(true, "Synced MP4 Movies/BillaBadmas mein save ho gaya. Voice video ke start se sync hai.")
                        }
                    } catch (e: Exception) {
                        output.delete()
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            onResult(false, "Synced MP4 save failed: ${e.localizedMessage ?: "unknown error"}")
                        }
                    }
                }.start()
            }
            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                output.delete()
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(false, "Voice-video render failed: ${exportException.localizedMessage ?: "unsupported media"}")
                }
            }
        }).build()
        transformer.start(composition, output.absolutePath)
    } catch (e: Exception) {
        output.delete()
        onResult(false, "Voice-video sync start failed: ${e.localizedMessage ?: "unknown error"}")
    }
}

@OptIn(androidx.media3.common.util.UnstableApi::class)
private fun exportPhotoSlideshowWithVoice(
    context: Context,
    photos: List<Uri>,
    voiceAudio: Uri?,
    backgroundMusic: Uri?,
    musicVolume: Float,
    onResult: (Boolean, String) -> Unit
) {
    try {
        val audioDurationMs = voiceAudio?.let { audio ->
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, audio)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
            } finally {
                retriever.release()
            }
        } ?: (photos.size * 3000L)
        // Match the slideshow's total duration to the narration exactly.
        val baseFrameDurationMs = (audioDurationMs / photos.size).coerceAtLeast(1L)
        val extraDurationMs = (audioDurationMs - baseFrameDurationMs * photos.size).coerceAtLeast(0L)
        val videoItems = photos.mapIndexed { index, uri ->
            val frameDurationMs = baseFrameDurationMs + if (index == photos.lastIndex) extraDurationMs else 0L
            val image = MediaItem.Builder().setUri(uri).setImageDurationMs(frameDurationMs).build()
            EditedMediaItem.Builder(image).build()
        }
        val videoSequence = EditedMediaItemSequence.Builder(videoItems).build()
        val sequences = mutableListOf(videoSequence)
        voiceAudio?.let { audio ->
            val narrationItem = EditedMediaItem.Builder(MediaItem.fromUri(audio)).setRemoveVideo(true).build()
            sequences.add(EditedMediaItemSequence.Builder(listOf(narrationItem)).build())
        }
        backgroundMusic?.let { music ->
            // Keep background music as a separate audio sequence; Media3 mixes it with narration.
            val musicItem = EditedMediaItem.Builder(MediaItem.fromUri(music))
                .setRemoveVideo(true)
                .build()
            sequences.add(EditedMediaItemSequence.Builder(listOf(musicItem)).build())
        }
        val composition = Composition.Builder(sequences).build()
        val output = File(context.cacheDir, "BillaBadmas_Voiceover_${System.currentTimeMillis()}.mp4")
        val transformer = Transformer.Builder(context).addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                Thread {
                    try {
                        if (Build.VERSION.SDK_INT >= 29) {
                            val values = ContentValues().apply {
                                put(MediaStore.Video.Media.DISPLAY_NAME, output.name)
                                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/BillaBadmas")
                                put(MediaStore.Video.Media.IS_PENDING, 1)
                            }
                            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                                ?: throw IllegalStateException("Gallery file create nahi hui")
                            context.contentResolver.openOutputStream(uri)?.use { stream -> output.inputStream().use { it.copyTo(stream) } }
                                ?: throw IllegalStateException("Gallery stream nahi khula")
                            context.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }, null, null)
                        } else {
                            val folder = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
                                ?: throw IllegalStateException("Movies folder unavailable")
                            output.copyTo(File(folder, output.name), overwrite = true)
                        }
                        output.delete()
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            onResult(true, "Voice-over MP4 Movies/BillaBadmas में save हो गया।")
                        }
                    } catch (e: Exception) {
                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                            onResult(false, "Voice-over MP4 save error: ${e.localizedMessage ?: "unknown"}")
                        }
                    }
                }.start()
            }
            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(false, "Voice-over MP4 render failed: ${exportException.localizedMessage ?: "unsupported format"}")
                }
            }
        }).build()
        transformer.start(composition, output.absolutePath)
    } catch (e: Exception) {
        onResult(false, "Voice-over export start failed: ${e.localizedMessage ?: "unknown error"}")
    }
}

private fun exportPhotoSlideshow(context: Context, photos: List<Uri>, onResult: (Boolean, String) -> Unit) {
    try {
        val output = File(context.cacheDir, "billa-slideshow-" + System.currentTimeMillis() + ".mp4")
        val items = photos.map { uri ->
            val media = MediaItem.Builder().setUri(uri).setImageDurationMs(3000).build()
            EditedMediaItem.Builder(media).build()
        }
        val sequence = EditedMediaItemSequence.Builder(items).build()
        val composition = Composition.Builder(sequence).build()
        val transformer = Transformer.Builder(context).addListener(object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                Thread {
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= 29) {
                            val values = ContentValues().apply {
                                put(MediaStore.Video.Media.DISPLAY_NAME, "BillaBadmas_Slideshow_" + System.currentTimeMillis() + ".mp4")
                                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                                put(MediaStore.Video.Media.RELATIVE_PATH, Environment.DIRECTORY_MOVIES + "/BillaBadmas")
                                put(MediaStore.Video.Media.IS_PENDING, 1)
                            }
                            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                                ?: throw IllegalStateException("Gallery file create nahi hui")
                            context.contentResolver.openOutputStream(uri)?.use { stream -> output.inputStream().use { it.copyTo(stream) } }
                                ?: throw IllegalStateException("Gallery stream nahi khula")
                            context.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }, null, null)
                        } else {
                            val folder = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: throw IllegalStateException("Movies folder unavailable")
                            output.copyTo(File(folder, output.name), overwrite = true)
                        }
                        output.delete()
                        android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(true, "MP4 ready. Gallery ke Movies/BillaBadmas folder mein check karein.") }
                    } catch (e: Exception) {
                        android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(false, "MP4 save error: " + (e.localizedMessage ?: "unknown")) }
                    }
                }.start()
            }
            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(false, "MP4 export failed: " + (exportException.localizedMessage ?: "unsupported format")) }
            }
        }).build()
        transformer.start(composition, output.absolutePath)
    } catch (e: Exception) {
        onResult(false, "Export start failed: " + (e.localizedMessage ?: "unknown error"))
    }
}


private fun requestEpisodeParts(
    context: Context, story: String, genre: String, language: String, style: String, partCount: Int,
    onResult: (List<String>, String) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) { onResult(emptyList(), "Login required."); return }
    user.getIdToken(true).addOnSuccessListener { tokenResult ->
        val token = tokenResult.token
        if (token.isNullOrBlank()) { onResult(emptyList(), "Firebase token missing."); return@addOnSuccessListener }
        Thread {
            var connection: HttpURLConnection? = null
            try {
                val endpoint = "${BuildConfig.SUPABASE_URL}/functions/v1/ai-generate"
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"; connectTimeout = 20000; readTimeout = 90000; doOutput = true
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                }
                val request = "Write exactly $partCount connected short-video episode parts for this selected story: $story\nGenre: $genre. Voice language: $language. Visual style: $style.\nEach part needs scene directions, character dialogue, narration, sound cues and a cliffhanger/transition. Keep character names and continuity consistent.\nReturn ONLY a valid JSON array of exactly $partCount strings. No markdown or text outside JSON."
                val payload = JSONObject().put("type", "Script Writer").put("prompt", request)
                    .put("language", language).put("quality", "720p").toString()
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload) }
                val code = connection.responseCode
                val raw = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                val data = JSONObject(raw)
                if (code !in 200..299) throw IllegalStateException(data.optString("message").ifBlank { data.optString("error", "HTTP $code") })
                val response = data.optString("text")
                val start = response.indexOf('['); val end = response.lastIndexOf(']')
                if (start < 0 || end <= start) throw IllegalStateException("AI script JSON format nahi mila.")
                val arr = JSONArray(response.substring(start, end + 1))
                val parts = (0 until arr.length()).map { arr.getString(it).trim() }.filter { it.isNotBlank() }
                if (parts.size != partCount) throw IllegalStateException("AI ne $partCount ke badle ${parts.size} Parts diye. Dobara try karein.")
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(parts, "AI ke $partCount story Parts ready hain. Har Part ke liye alag 720p moving video generate kar sakte hain.")
                }
            } catch (e: Exception) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(emptyList(), "Episode script generate nahi hui: ${e.localizedMessage ?: "network error"}")
                }
            } finally { connection?.disconnect() }
        }.start()
    }.addOnFailureListener { onResult(emptyList(), it.localizedMessage ?: "Firebase token error") }
}


private fun buildOfflineStoryIdeas(idea: String, genre: String, language: String): List<String> {
    val seed = idea.trim().ifBlank { "ek anokha raaz" }
    val kind = genre.trim().ifBlank { "Suspense" }
    val hindi = language.equals("Hindi", true) || language.equals("हिन्दी", true)
    val hinglish = language.equals("Hinglish", true) || language.equals("हिंग्लिश", true)
    return if (hindi) listOf(
        "$seed: ek chhote gaon mein purani haveli ka band kamra har raat khud khulta hai. $kind kahani mein ek yuva ko us raaz ka saamna karna padta hai.",
        "$seed: shehar ke teen logon ko ek hi anjaan chitthi milti hai. Har episode mein naya clue milta hai aur aakhri sach sabko hairaan kar deta hai.",
        "$seed: ek aam insaan ko aisi diary milti hai jisme agle din hone wali ghatnayein likhi hoti hain. Kya woh kismat badal payega?"
    ) else if (hinglish) listOf(
        "$seed: ek small town ki purani haveli mein har raat ek secret room khulta hai. $kind series ka hero us mystery ko solve karne nikalta hai.",
        "$seed: teen strangers ko same mysterious message milta hai. Har episode ek naya clue aur ek unexpected twist reveal karta hai.",
        "$seed: hero ko ek diary milti hai jo future ki events predict karti hai. Ab uske paas fate change karne ka chance hai."
    ) else listOf(
        "$seed: A mysterious locked room in an old village house opens every midnight, drawing a young investigator into a dangerous $kind mystery.",
        "$seed: Three strangers receive the same anonymous letter. Each episode reveals a new clue, until the final revelation changes everything.",
        "$seed: An ordinary person discovers a diary that predicts tomorrow's events and must decide whether changing the future is worth the cost."
    )
}

private fun requestEpisodeStoryIdeas(context: Context, idea: String, genre: String, language: String,
    onResult: (List<String>, String) -> Unit) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) { onResult(emptyList(), "Login required."); return }
    user.getIdToken(true).addOnSuccessListener { tokenResult ->
        val token = tokenResult.token
        if (token.isNullOrBlank()) { onResult(emptyList(), "Firebase token missing."); return@addOnSuccessListener }
        Thread {
            var connection: HttpURLConnection? = null
            try {
                val endpoint = "${BuildConfig.SUPABASE_URL}/functions/v1/ai-generate"
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"; connectTimeout = 20000; readTimeout = 60000; doOutput = true
                    setRequestProperty("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
                    setRequestProperty("Authorization", "Bearer $token")
                    setRequestProperty("Content-Type", "application/json")
                }
                val request = "Give exactly 3 distinct short original story ideas based on: ${idea.trim()}. Genre: $genre. Language: $language. Return ONLY a JSON array containing 3 short strings. No markdown or extra text. Each should work as a short multi-part episode series."
                val payload = JSONObject().put("type", "Script Writer").put("prompt", request).put("language", language).put("quality", "720p").toString()
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(payload) }
                val code = connection.responseCode
                val raw = (if (code in 200..299) connection.inputStream else connection.errorStream)?.bufferedReader()?.use { it.readText() }.orEmpty()
                val data = JSONObject(raw)
                if (code !in 200..299) throw IllegalStateException(data.optString("message").ifBlank { data.optString("error", "HTTP $code") })
                val response = data.optString("text")
                val start = response.indexOf('['); val end = response.lastIndexOf(']')
                if (start < 0 || end <= start) throw IllegalStateException("AI response format nahi samajh aaya.")
                val arr = JSONArray(response.substring(start, end + 1))
                val ideas = (0 until arr.length()).map { arr.getString(it).trim() }.filter { it.isNotBlank() }.take(3)
                if (ideas.isEmpty()) throw IllegalStateException("AI ne story ideas nahi diye.")
                android.os.Handler(android.os.Looper.getMainLooper()).post { onResult(ideas, "3 AI story ideas ready. Ek select karein.") }
            } catch (e: Exception) {
                val offlineIdeas = buildOfflineStoryIdeas(idea, genre, language)
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    onResult(offlineIdeas, "Server AI abhi unavailable hai. Ye 3 offline story starters hain; internet/AI service theek hone par live AI suggestions milengi.")
                }
            } finally { connection?.disconnect() }
        }.start()
    }.addOnFailureListener {
        val offlineIdeas = buildOfflineStoryIdeas(idea, genre, language)
        onResult(offlineIdeas, "Login token refresh nahi hua. Ye offline story starters use kar sakte hain.")
    }
}


private fun pollEpisodePartVideo(
    context: Context,
    id: String,
    attempt: Int = 0,
    onUpdate: (String, String?, String) -> Unit
) {
    if (attempt >= 40) {
        onUpdate("timeout", null, "Video abhi ready nahi hua. CHECK STATUS dabakar dobara dekhein.")
        return
    }
    checkAiGenerationStatus(context, id) { status, url, detail ->
        when {
            status == "completed" && !url.isNullOrBlank() ->
                onUpdate("completed", url, "Part video ready hai. DOWNLOAD PART button dabayein.")
            status == "failed" ->
                onUpdate("failed", null, detail)
            else -> {
                onUpdate("processing", null, "Video render ho raha hai (${(attempt + 1) * 15}s). $detail")
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    pollEpisodePartVideo(context, id, attempt + 1, onUpdate)
                }, 15000L)
            }
        }
    }
}

private fun pollAndSaveAiVideo(context: Context, id: String, attempt: Int = 0, onUpdate: (String, String?, String) -> Unit) {
    if (attempt >= 40) {
        onUpdate("timeout", null, "AI video abhi ready nahi hua. Status button se dobara check karein.")
        return
    }
    checkAiGenerationStatus(context, id) { status, url, detail ->
        when {
            status == "completed" && !url.isNullOrBlank() -> {
                onUpdate("downloading", url, "AI video ready. Gallery mein save ho raha hai...")
                downloadGeneratedVideoToGallery(context, url) { success, message ->
                    onUpdate(if (success) "completed" else "failed", url, if (success) "Video Gallery mein save ho gaya." else "Video ready, lekin auto-save fail: $message")
                }
            }
            status == "failed" -> onUpdate("failed", null, detail)
            else -> {
                onUpdate("processing", null, "AI video render ho raha hai... ${(attempt + 1) * 15}s • $detail")
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    pollAndSaveAiVideo(context, id, attempt + 1, onUpdate)
                }, 15000L)
            }
        }
    }
}

@Composable
private fun StoryWritingScreen(story: String, onStoryChange: (String) -> Unit, notice: String, onNext: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("कहानी लिखें", color = Gold, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("अपनी कहानी यहाँ लिखें। अगले चरण में इसी कहानी के हिसाब से आवाज़ चुनी जाएगी।", color = Color.LightGray, fontSize = 13.sp)
        Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("आपकी कहानी", color = Gold, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = story, onValueChange = onStoryChange, modifier = Modifier.fillMaxWidth().height(260.dp),
                    placeholder = { Text("उदाहरण: एक छोटे गाँव में एक बहादुर बच्चा रहता था...") },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Gold, unfocusedBorderColor = Color.Gray, cursorColor = Gold))
                Text(story.length.toString() + " अक्षर", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) {
            Text("कहानी सेव करें और Next करें", color = Color.White, fontWeight = FontWeight.Bold)
        }
        if (notice.isNotBlank()) Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(notice, color = Gold, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
        }
        Text("आपकी कहानी पहले Device Draft में सुरक्षित होगी।", color = Color.Gray, fontSize = 11.sp)
    }
}



private data class StoryVoiceLine(val text: String, val emotion: String)

private fun detectStoryEmotion(line: String): String {
    val t = line.lowercase(Locale.ROOT)
    return when {
        listOf("डर", "भय", "अचानक", "रहस्य", "साया", "कौन था", "खतरा", "चौंक", "सस्पेंस").any { t.contains(it) } -> "Suspense"
        listOf("गुस्सा", "क्रोध", "चिल्ल", "नफरत", "मार दूंगा", "धोखा", "जोर से").any { t.contains(it) } -> "Angry"
        listOf("रोया", "रोने", "दुख", "दर्द", "अकेला", "आंसू", "खो दिया", "मौत").any { t.contains(it) } -> "Sad"
        listOf("खुश", "हंसी", "मुस्कुर", "वाह", "जीत", "शाबाश", "धन्यवाद", "प्यार").any { t.contains(it) } -> "Happy"
        else -> "Natural"
    }
}

@Composable
private fun VoiceSelectionScreen(story: String, voice: String, onVoice: (String) -> Unit, emotion: String, onEmotion: (String) -> Unit, rate: Float, onRate: (Float) -> Unit, onBack: () -> Unit, onNext: () -> Unit) {
    val context = LocalContext.current
    val voices = listOf("Hindi • Natural", "Hindi • Storyteller", "Hindi • Soft", "English • Natural", "Bhojpuri • Natural", "Urdu • Natural")
    val emotions = listOf("Natural", "Happy", "Sad", "Angry", "Suspense")
    var autoMode by remember { mutableStateOf(context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).getBoolean("story_auto_voice_emotion", true)) }
    var previewStatus by remember { mutableStateOf("Auto Voice और Auto Emotion चालू हैं। भाव का अनुमान कहानी के शब्दों से लगाया जाता है।") }
    var exportVoiceStatus by remember { mutableStateOf("") }
    var cloudVoiceConsent by remember { mutableStateOf(false) }
    var cloudVoiceBusy by remember { mutableStateOf(false) }
    var cloudVoiceStatus by remember { mutableStateOf("") }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    val lines = remember(story) { story.split(Regex("(?<=[.!?।])\\s+|\\n+")).map { it.trim() }.filter { it.isNotBlank() }.map { StoryVoiceLine(it, detectStoryEmotion(it)) } }
    DisposableEffect(Unit) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) engine?.language = Locale("hi", "IN")
        }
        tts = engine
        onDispose { engine?.stop(); engine?.shutdown(); tts = null }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Step 2 • Voice & Emotion", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Auto mode कहानी के शब्दों से हर हिस्से का mood चुनता है। यह rule-based अनुमान है, cloud AI emotion analysis नहीं।", color = Color.LightGray, fontSize = 12.sp)
        Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Auto Voice + Auto Emotion", color = Gold, fontWeight = FontWeight.Bold)
                    Text("डिफ़ॉल्ट रूप से चालू; चाहें तो Manual चुनें।", color = Color.Gray, fontSize = 11.sp)
                }
                Switch(checked = autoMode, onCheckedChange = {
                    autoMode = it
                    context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE).edit().putBoolean("story_auto_voice_emotion", it).apply()
                })
            }
        }
        Text(if (autoMode) "Base voice: कहानी की भाषा के अनुसार" else "Manual voice चुनें", color = Gold, fontWeight = FontWeight.SemiBold)
        voices.forEach { item ->
            Surface(color = if (voice == item) Color(0xFF39301A) else Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { onVoice(item) }) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = voice == item, onClick = { onVoice(item) })
                    Text(item, color = Color.White)
                }
            }
        }
        if (!autoMode) {
            Text("Manual Emotion", color = Gold, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                emotions.forEach { item -> FilterChip(selected = emotion == item, onClick = { onEmotion(item) }, label = { Text(item) }) }
            }
        }
        Text("बोलने की गति: ${"%.1f".format(rate)}x", color = Color.White)
        Slider(value = rate, onValueChange = onRate, valueRange = 0.7f..1.3f)
        Text("कहानी के हिसाब से पहचाने गए भाव", color = Gold, fontWeight = FontWeight.SemiBold)
        if (lines.isEmpty()) Text("पहले Step 1 में कहानी लिखें।", color = Color.Gray)
        lines.take(30).forEachIndexed { index, line ->
            val chosen = if (autoMode) line.emotion else emotion
            Surface(color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Part ${index + 1} • $chosen", color = Gold, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                    Text(line.text.take(240), color = Color.White, fontSize = 12.sp)
                }
            }
        }
        Button(onClick = {
            val engine = tts
            if (engine == null) previewStatus = "फोन का Text-to-Speech engine अभी तैयार नहीं है।"
            else {
                val locale = when {
                    voice.startsWith("English") -> Locale.ENGLISH
                    voice.startsWith("Urdu") -> Locale("ur")
                    else -> Locale("hi", "IN")
                }
                val result = engine.setLanguage(locale)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) previewStatus = "इस भाषा की TTS आवाज़ फोन में उपलब्ध नहीं है।"
                else {
                    val previewLines = if (autoMode && lines.isNotEmpty()) lines.take(12) else listOf(StoryVoiceLine(story.take(120).ifBlank { "नमस्कार, यह आवाज़ का नमूना है।" }, emotion))
                    previewLines.forEachIndexed { index, item ->
                        val mood = if (autoMode) item.emotion else emotion
                        engine.setSpeechRate((rate * when (mood) { "Happy" -> 1.08f; "Sad" -> 0.88f; "Suspense" -> 0.82f; "Angry" -> 1.12f; else -> 1.0f }).coerceIn(0.6f, 1.5f))
                        engine.setPitch(when (mood) { "Happy" -> 1.12f; "Sad" -> 0.88f; "Angry" -> 0.92f; "Suspense" -> 0.82f; else -> 1.0f })
                        engine.speak(item.text, if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, null, "billa_story_preview_$index")
                    }
                    previewStatus = if (autoMode) "पहचाने गए mood के अनुसार TTS speed/pitch के साथ preview queue किया गया।" else "Manual emotion के साथ TTS preview queue किया गया।"
                }
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("पूरी कहानी का Voice Preview सुनें") }
        Text(previewStatus, color = Color.Gray, fontSize = 12.sp)
        Surface(color = Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cloud AI Voice • Grok TTS", color = Gold, fontWeight = FontWeight.Bold)
                Text("Natural AI narration, 5 expressive voice styles और MP3 download. Hindi/English supported; Hinglish, Bhojpuri और Urdu के लिए auto language detection best-effort है।", color = Color.LightGray, fontSize = 11.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = cloudVoiceConsent, onCheckedChange = { cloudVoiceConsent = it })
                    Text("मैं समझता/समझती हूँ कि Cloud AI Voice paid हो सकती है और usage मेरे Cloudflare account पर charge हो सकता है।", color = Color.White, fontSize = 11.sp)
                }
                Button(onClick = {
                    if (story.isBlank()) {
                        cloudVoiceStatus = "पहले Step 1 में कहानी लिखें।"
                    } else if (!cloudVoiceConsent) {
                        cloudVoiceStatus = "Paid Cloud AI Voice के लिए ऊपर सहमति चुनें।"
                    } else {
                        cloudVoiceBusy = true
                        cloudVoiceStatus = "Cloud AI voice generate हो रही है..."
                        val chosenMood = if (autoMode && lines.isNotEmpty()) lines.first().emotion else emotion
                        val voiceId = when {
                            voice.contains("Storyteller") -> "leo"
                            voice.contains("Soft") -> "ara"
                            voice.startsWith("English") -> "eve"
                            voice.startsWith("Bhojpuri") -> "sal"
                            voice.startsWith("Urdu") -> "ara"
                            else -> "rex"
                        }
                        val voiceLanguage = when {
                            voice.startsWith("English") -> "English"
                            voice.startsWith("Bhojpuri") -> "Bhojpuri"
                            voice.startsWith("Urdu") -> "Urdu"
                            else -> "Hindi"
                        }
                        generateCloudAiVoice(context, story.trim(), voiceLanguage, voiceId, chosenMood) { success, detail ->
                            cloudVoiceBusy = false
                            cloudVoiceStatus = detail
                        }
                    }
                }, enabled = !cloudVoiceBusy && cloudVoiceConsent && story.isNotBlank(), modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Red)) {
                    Text(if (cloudVoiceBusy) "AI VOICE बन रही है..." else "CLOUD AI VOICE बनाएं • MP3", color = Color.White)
                }
                if (cloudVoiceStatus.isNotBlank()) Text(cloudVoiceStatus, color = Gold, fontSize = 12.sp)
            }
        }
        Button(onClick = {
            val engine = tts
            val textToSpeak = story.trim()
            if (engine == null || textToSpeak.isBlank()) {
                exportVoiceStatus = "पहले कहानी लिखें और फोन का TTS engine तैयार होने दें।"
            } else {
                val locale = when {
                    voice.startsWith("English") -> Locale.forLanguageTag("en-IN")
                    voice.startsWith("Urdu") -> Locale.forLanguageTag("ur-PK")
                    voice.startsWith("Bhojpuri") -> Locale.forLanguageTag("bho-IN")
                    else -> Locale.forLanguageTag("hi-IN")
                }
                val languageResult = engine.setLanguage(locale)
                if (languageResult == TextToSpeech.LANG_MISSING_DATA || languageResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    exportVoiceStatus = "इस भाषा की आवाज़ इस फोन में उपलब्ध नहीं है। Android TTS settings में voice data install करें।"
                } else {
                    val mood = if (autoMode && lines.isNotEmpty()) lines.first().emotion else emotion
                    engine.setSpeechRate((rate * when (mood) { "Happy" -> 1.08f; "Sad" -> 0.88f; "Suspense" -> 0.82f; "Angry" -> 1.12f; else -> 1.0f }).coerceIn(0.6f, 1.5f))
                    engine.setPitch(when (mood) { "Happy" -> 1.12f; "Sad" -> 0.88f; "Angry" -> 0.92f; "Suspense" -> 0.82f; else -> 1.0f })
                    val output = File(context.cacheDir, "BillaBadmas_Voice_${System.currentTimeMillis()}.wav")
                    val utteranceId = "billa_voice_export_${System.currentTimeMillis()}"
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) {
                            android.os.Handler(android.os.Looper.getMainLooper()).post { exportVoiceStatus = "Voice audio तैयार हो रहा है..." }
                        }
                        override fun onDone(id: String?) {
                            val saved = saveVoiceAudioToGallery(context, output)
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                exportVoiceStatus = if (saved) "Voice audio Music/BillaBadmas में WAV file के रूप में save हो गई।" else "Voice बनी, लेकिन Gallery/Music में save नहीं हो सकी।"
                            }
                        }
                        override fun onError(id: String?) {
                            android.os.Handler(android.os.Looper.getMainLooper()).post { exportVoiceStatus = "फोन का TTS audio export नहीं कर पाया।" }
                        }
                    })
                    val result = engine.synthesizeToFile(textToSpeak, android.os.Bundle(), output, utteranceId)
                    exportVoiceStatus = if (result == TextToSpeech.SUCCESS) "Voice audio export शुरू हो रहा है..." else "इस फोन का TTS audio file export support नहीं करता।"
                }
            }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Gold)) {
            Text("पूरी कहानी की Voice Audio सेव करें", color = Black)
        }
        if (exportVoiceStatus.isNotBlank()) Text(exportVoiceStatus, color = Gold, fontSize = 12.sp)
        Text("Offline voice export फोन के installed TTS engine से WAV बनाता है। Cloud AI Voice के लिए ऊपर paid-consent के बाद Grok TTS MP3 विकल्प उपलब्ध है; provider access और credentials पर निर्भर।", color = Color.Gray, fontSize = 11.sp)
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("Next • Theme & Music") }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("वापस कहानी पर जाएँ") }
    }
}




private fun inferStoryTheme(story: String): String {
    val t = story.lowercase(Locale.ROOT)
    return when {
        listOf("भूत", "डर", "खून", "रहस्य", "अंधेरा", "साया", "खतरा").any { t.contains(it) } -> "Horror"
        listOf("हंसी", "मजाक", "हंस", "कॉमेडी").any { t.contains(it) } -> "Comedy"
        listOf("प्यार", "प्रेम", "दिल", "शादी", "मोहब्बत").any { t.contains(it) } -> "Romance"
        listOf("युद्ध", "लड़ाई", "बचाओ", "हमला", "बदला").any { t.contains(it) } -> "Action"
        listOf("सफर", "खोज", "जंगल", "खजाना", "यात्रा").any { t.contains(it) } -> "Adventure"
        listOf("सपना", "मेहनत", "सफलता", "हिम्मत", "प्रेरणा").any { t.contains(it) } -> "Inspirational"
        else -> "Cinematic"
    }
}

private fun inferMusicMood(story: String): String {
    return when (detectStoryEmotion(story)) {
        "Happy" -> "Happy"
        "Sad" -> "Sad"
        "Angry" -> "Action"
        "Suspense" -> "Suspense"
        else -> "Cinematic"
    }
}

@androidx.compose.runtime.Composable private fun StoryThemeScreen(story: String, onBack: () -> Unit, onNext: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("billa_studio", Context.MODE_PRIVATE) }
    var visualStyle by remember { mutableStateOf(prefs.getString("story_visual_style", "Cinematic Realistic").orEmpty()) }
    var theme by remember { mutableStateOf(prefs.getString("story_theme", "Auto (Story Based)").orEmpty()) }
    var music by remember { mutableStateOf(prefs.getString("story_music", "Auto (Story Based)").orEmpty()) }
    var intensity by remember { mutableStateOf(prefs.getFloat("story_music_intensity", 0.55f)) }
    val styles = listOf("Cinematic Realistic", "3D Animation", "Anime", "Cartoon", "Documentary", "Fantasy")
    val themes = listOf("Auto (Story Based)", "Adventure", "Romance", "Horror", "Comedy", "Action", "Inspirational")
    val musicOptions = listOf("Auto (Story Based)", "No Music", "Cinematic", "Happy", "Sad", "Suspense", "Action")
    val inferredTheme = inferStoryTheme(story)
    val inferredMusic = inferMusicMood(story)
    fun save() {
        prefs.edit().putString("story_visual_style", visualStyle).putString("story_theme", theme)
            .putString("story_music", music).putFloat("story_music_intensity", intensity).apply()
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Step 3 • Video Theme & Music", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("कहानी के अनुसार Auto विकल्प चुनें या अपनी पसंद बदलें।", color = Color.LightGray, fontSize = 12.sp)
        Text("Visual Style", color = Gold, fontWeight = FontWeight.SemiBold)
        styles.forEach { item ->
            Surface(color = if (visualStyle == item) Color(0xFF39301A) else Panel, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { visualStyle = item; save() }) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = visualStyle == item, onClick = { visualStyle = item; save() })
                    Text(item, color = Color.White)
                }
            }
        }
        Text("Story Theme", color = Gold, fontWeight = FontWeight.SemiBold)
        themes.forEach { item -> FilterChip(selected = theme == item, onClick = { theme = item; save() }, label = { Text(item) }) }
        Text("Background Music", color = Gold, fontWeight = FontWeight.SemiBold)
        musicOptions.forEach { item ->
            Surface(color = if (music == item) Color(0xFF39301A) else Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().clickable { music = item; save() }) {
                Row(Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = music == item, onClick = { music = item; save() })
                    Text(item, color = Color.White)
                }
            }
        }
        Text("Music Volume: ${(intensity * 100).toInt()}%", color = Color.White)
        Slider(value = intensity, onValueChange = { intensity = it; save() }, valueRange = 0f..1f)
        Surface(color = Panel, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("Story Preview", color = Gold, fontWeight = FontWeight.SemiBold)
                Text(story.take(280), color = Color.White, fontSize = 12.sp)
                Text("कहानी से अनुमान: Theme = $inferredTheme • Music = $inferredMusic", color = Gold, fontSize = 11.sp)
                Text("Auto चुनने पर यही सुझाव अगले चरण को दिया जाएगा। अभी इस स्क्रीन पर music playback नहीं होता।", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Button(onClick = { save(); onNext() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red)) { Text("सेटिंग सेव करें और AI वीडियो बनाएँ") }
        OutlinedButton(onClick = { save(); onBack() }, modifier = Modifier.fillMaxWidth()) { Text("वापस Voice Selection") }
    }
}
