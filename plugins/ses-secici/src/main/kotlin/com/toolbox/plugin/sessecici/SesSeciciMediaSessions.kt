package com.toolbox.plugin.sessecici

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService

/** A real Android media session exposed to the screen after the user grants Notification Access. */
data class SesSeciciMediaSession(
    val key: String,
    val title: String,
    val artist: String,
    val appLabel: String,
    val durationMs: Long,
    val positionMs: Long,
    val isPlaying: Boolean,
    val canSeek: Boolean,
    val canPlay: Boolean,
    val canPause: Boolean,
    val artwork: Bitmap?,
    val controller: MediaController
)

class SesSeciciNotificationListenerService : NotificationListenerService()

object SesSeciciMediaSessions {

    fun hasNotificationAccess(context: Context): Boolean {
        val component = ComponentName(context, SesSeciciNotificationListenerService::class.java)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                context.getSystemService(NotificationManager::class.java)
                    ?.isNotificationListenerAccessGranted(component) == true
            } else {
                val enabled = Settings.Secure.getString(
                    context.contentResolver,
                    "enabled_notification_listeners"
                ).orEmpty()
                enabled.split(':').any { ComponentName.unflattenFromString(it) == component }
            }
        } catch (_: Throwable) {
            false
        }
    }

    fun activeSessions(context: Context): List<SesSeciciMediaSession> {
        if (!hasNotificationAccess(context)) return emptyList()
        return try {
            val manager = context.getSystemService(MediaSessionManager::class.java) ?: return emptyList()
            val listener = ComponentName(context, SesSeciciNotificationListenerService::class.java)
            manager.getActiveSessions(listener)
                .mapNotNull { controller -> toUiSession(context, controller) }
                .distinctBy { it.key }
                .sortedWith(compareByDescending<SesSeciciMediaSession> { it.isPlaying }.thenBy { it.title.lowercase() })
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun toUiSession(context: Context, controller: MediaController): SesSeciciMediaSession? {
        val playback = controller.playbackState ?: return null
        val activeStates = setOf(
            PlaybackState.STATE_PLAYING,
            PlaybackState.STATE_PAUSED,
            PlaybackState.STATE_BUFFERING,
            PlaybackState.STATE_CONNECTING,
            PlaybackState.STATE_FAST_FORWARDING,
            PlaybackState.STATE_REWINDING
        )
        if (playback.state !in activeStates) return null

        val metadata = controller.metadata
        val packageName = controller.packageName
        val appLabel = try {
            val info = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(info).toString()
        } catch (_: Throwable) {
            packageName
        }
        val title = sequenceOf(
            metadata?.getText(MediaMetadata.METADATA_KEY_TITLE)?.toString(),
            metadata?.getText(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)?.toString(),
            appLabel
        ).firstOrNull { !it.isNullOrBlank() }!!.trim()
        val artist = sequenceOf(
            metadata?.getText(MediaMetadata.METADATA_KEY_ARTIST)?.toString(),
            metadata?.getText(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)?.toString(),
            metadata?.getText(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)?.toString()
        ).firstOrNull { !it.isNullOrBlank() }.orEmpty()
        val duration = (metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L).coerceAtLeast(0L)
        val position = playback.position.coerceIn(0L, duration.takeIf { it > 0L } ?: Long.MAX_VALUE)
        val art = try {
            metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        } catch (_: Throwable) {
            null
        }
        val actions = playback.actions
        return SesSeciciMediaSession(
            key = "$packageName:${controller.sessionToken.hashCode()}",
            title = title,
            artist = artist,
            appLabel = appLabel,
            durationMs = duration,
            positionMs = position,
            isPlaying = playback.state == PlaybackState.STATE_PLAYING,
            canSeek = (actions and PlaybackState.ACTION_SEEK_TO) != 0L && duration > 0L,
            canPlay = (actions and (PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PLAY_PAUSE)) != 0L,
            canPause = (actions and (PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE)) != 0L,
            artwork = art,
            controller = controller
        )
    }

    fun openNotificationAccessSettings(context: Context) {
        val intents = listOf(
            Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(android.net.Uri.parse("package:${context.packageName}"))
        )
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }

    fun openSystemSoundSettings(context: Context) {
        val intents = listOf(
            Intent(Settings.ACTION_SOUND_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
    }
}
