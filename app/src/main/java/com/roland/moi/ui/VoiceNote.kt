package com.roland.moi.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.roland.moi.data.Store
import kotlinx.coroutines.delay
import java.io.File

/** Fichiers audio du journal vocal, rangés dans le stockage privé de l'appli. */
object VoiceNotes {
    fun dir(c: Context): File = File(c.filesDir, "voice").apply { mkdirs() }
    fun file(c: Context, name: String): File = File(dir(c), name)
    fun delete(c: Context, name: String) {
        if (name.isNotBlank()) runCatching { file(c, name).delete() }
    }
}

/** Bouton d'enregistrement vocal : demande le micro la première fois, puis enregistre. */
@Composable
fun VoiceRecorder(current: String, onRecorded: (String) -> Unit) {
    val ctx = LocalContext.current
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var pendingName by remember { mutableStateOf("") }
    var recording by remember { mutableStateOf(false) }
    var seconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(recording) {
        while (recording) { delay(1000); seconds++ }
    }
    DisposableEffect(Unit) {
        onDispose { runCatching { recorder?.release() } }
    }

    fun start() {
        val name = "${Store.newId()}.m4a"
        @Suppress("DEPRECATION")
        val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else MediaRecorder()
        val ok = runCatching {
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(64_000)
            r.setAudioSamplingRate(44_100)
            r.setOutputFile(VoiceNotes.file(ctx, name).absolutePath)
            r.prepare()
            r.start()
        }.isSuccess
        if (!ok) { runCatching { r.release() }; return }
        recorder = r
        pendingName = name
        seconds = 0
        recording = true
    }

    fun stop() {
        val r = recorder ?: return
        val ok = runCatching { r.stop() }.isSuccess
        runCatching { r.release() }
        recorder = null
        recording = false
        val f = VoiceNotes.file(ctx, pendingName)
        if (ok && f.length() > 0) onRecorded(pendingName) else f.delete()
    }

    val askMic = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) start()
    }

    Column {
        if (recording) {
            Text("Enregistrement… %02d:%02d".format(seconds / 60, seconds % 60), fontSize = 13.sp)
            PrimaryButton("⏹  Arrêter", Modifier.fillMaxWidth()) { stop() }
        } else {
            GhostButton(
                if (current.isBlank()) "🎙️  Enregistrer ma voix" else "🎙️  Réenregistrer",
                Modifier.fillMaxWidth(),
            ) {
                if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) start()
                else askMic.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }
}

/** Lecture d'un enregistrement vocal : écouter, mettre en pause. */
@Composable
fun VoicePlayer(name: String) {
    val ctx = LocalContext.current
    var player by remember(name) { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember(name) { mutableStateOf(false) }
    DisposableEffect(name) {
        onDispose { runCatching { player?.release() }; player = null }
    }

    GhostButton(if (playing) "⏸  Pause" else "▶  Écouter ma voix", Modifier.fillMaxWidth()) {
        val p = player
        if (p != null && playing) { p.pause(); playing = false; return@GhostButton }
        if (p != null) { p.start(); playing = true; return@GhostButton }
        val np = MediaPlayer()
        runCatching {
            np.setDataSource(VoiceNotes.file(ctx, name).absolutePath)
            np.setOnCompletionListener { mp -> mp.release(); player = null; playing = false }
            np.prepare()
            np.start()
            player = np
            playing = true
        }.onFailure { runCatching { np.release() } }
    }
}
