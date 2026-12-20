package com.ajit.dynamicisland.core

import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.ajit.dynamicisland.R
import kotlin.math.roundToInt

/**
 * Vitreo Island custom feature: iOS-style volume bar in the Dynamic Island.
 * Shows a compact pill (icon + bar + %) when the volume changes. Tapping it opens an
 * interactive slider card with a mute toggle. Works fully offline.
 */
object VolumeIsland {
    const val ID = "sys:volume"
    const val DEMO_ID = "demo:volume"
    private val handler = Handler(Looper.getMainLooper())
    private val lastNonZero = HashMap<Int, Int>()

    /** Set right before our own setStreamVolume so the monitor ignores the echo. */
    @Volatile private var selfChangeAt = 0L

    fun isSelfChange(): Boolean = selfChangeAt != 0L && SystemClock.uptimeMillis() - selfChangeAt < 650L
    fun markSelfChange() { selfChangeAt = SystemClock.uptimeMillis() }

    fun streamLabel(stream: Int): String = when (stream) {
        AudioManager.STREAM_MUSIC -> "Media"
        AudioManager.STREAM_RING -> "Ringtone"
        AudioManager.STREAM_NOTIFICATION -> "Notifications"
        AudioManager.STREAM_ALARM -> "Alarm"
        AudioManager.STREAM_VOICE_CALL -> "Call"
        AudioManager.STREAM_SYSTEM -> "System"
        else -> "Volume"
    }

    fun show(
        context: Context,
        stream: Int = AudioManager.STREAM_MUSIC,
        id: String = ID,
        autoHide: Boolean = true,
        levelOverride: Int = -1,
    ) {
        val ctx = context.applicationContext
        if (!Prefs(ctx).fVolume) return
        val am = ctx.getSystemService(AudioManager::class.java) ?: return
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        val level = (if (levelOverride >= 0) levelOverride else am.getStreamVolume(stream)).coerceIn(0, max)
        if (level > 0) lastNonZero[stream] = level
        val pct = (level * 100f / max).roundToInt()
        val accent = if (level == 0) Colors.GRAY else Colors.BLUE
        IslandRepository.upsert(
            IslandActivity(
                id = id, kind = Kind.VOLUME, packageName = ctx.packageName,
                title = "Volume", text = "${streamLabel(stream)} · $pct%", compactText = "$pct%",
                icon = ContextCompat.getDrawable(ctx, if (level == 0) R.drawable.ic_bell_off else R.drawable.ic_volume),
                tintIcon = true, accent = accent, progress = level.toFloat() / max,
                streamType = stream,
                actions = listOf(IslandAction(if (level == 0) "Unmute" else "Mute", onClick = { toggleMute(ctx, stream, id) })),
                contentHash = stream * 1000 + pct + 7,
            )
        )
        if (autoHide) hideLater(id, 3200)
    }

    /** Remove the card after [ms] only when the user hasn't opened it. */
    fun hideLater(id: String, ms: Long) {
        handler.removeCallbacksAndMessages(id)
        handler.postAtTime({ if (IslandRepository.expandedId != id) IslandRepository.remove(id) }, id, SystemClock.uptimeMillis() + ms)
    }

    fun cancelHide(id: String) { handler.removeCallbacksAndMessages(id) }

    /** Called while dragging the expanded slider. The system volume changes live. */
    fun setLevel(context: Context, stream: Int, fraction: Float) {
        val ctx = context.applicationContext
        val am = ctx.getSystemService(AudioManager::class.java) ?: return
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        val level = (fraction.coerceIn(0f, 1f) * max).roundToInt().coerceIn(0, max)
        markSelfChange()
        try { am.setStreamVolume(stream, level, 0) } catch (_: Exception) {}
        if (level > 0) lastNonZero[stream] = level
    }

    fun toggleMute(context: Context, stream: Int, id: String = ID) {
        val ctx = context.applicationContext
        val am = ctx.getSystemService(AudioManager::class.java) ?: return
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        val cur = am.getStreamVolume(stream)
        val target = if (cur > 0) {
            lastNonZero[stream] = cur
            0
        } else lastNonZero[stream] ?: (max / 3).coerceAtLeast(1)
        markSelfChange()
        try { am.setStreamVolume(stream, target.coerceIn(0, max), 0) } catch (_: Exception) {}
        show(ctx, stream, id = id, autoHide = IslandRepository.expandedId != id)
        IslandRepository.expandedId?.let { if (it == id) hideLater(id, 20_000) }
    }
}

/**
 * Vitreo Island custom feature: AirPods-style connection popup for watches, earbuds and speakers.
 */
object DeviceIsland {
    const val ID = "sys:device"
    const val DEMO_ID = "demo:device"
    const val TYPE_BUDS = 0
    const val TYPE_WATCH = 1
    const val TYPE_SPEAKER = 2
    const val TYPE_GENERIC = 3
    private val handler = Handler(Looper.getMainLooper())

    fun iconRes(type: Int): Int = when (type) {
        TYPE_WATCH -> R.drawable.ic_watch
        TYPE_SPEAKER -> R.drawable.ic_speaker
        TYPE_GENERIC -> R.drawable.ic_bluetooth
        else -> R.drawable.ic_earbuds
    }

    fun typeLabel(type: Int): String = when (type) {
        TYPE_WATCH -> "Watch"
        TYPE_SPEAKER -> "Speaker"
        TYPE_GENERIC -> "Bluetooth"
        else -> "Earbuds"
    }

    /** Guess the device family from its name first, then from the Bluetooth class. */
    fun classify(name: String?, bluetoothClass: Int = 0): Int {
        val n = name?.lowercase().orEmpty()
        if (n.contains("watch") || n.contains("워치") || n.contains("gear s") || n.contains("gear sport") ||
            n.contains("galaxy fit") || n.contains("smartband") || n.contains("밴드")) return TYPE_WATCH
        if (n.contains("buds") || n.contains("버즈") || n.contains("airpods") || n.contains("earbud") ||
            n.contains("freebuds") || n.contains("headphone") || n.contains("headset") || n.contains("이어폰") ||
            n.contains("beats") || n.contains("jabra") || n.contains("이어셋") || n.contains("pixel buds")) return TYPE_BUDS
        if (n.contains("speaker") || n.contains("스피커") || n.contains("soundbar") || n.contains("jbl") || n.contains("bose")) return TYPE_SPEAKER
        val major = (bluetoothClass shr 8) and 0x1f
        val minor = (bluetoothClass shr 2) and 0x3f
        return when (major) {
            0x07 -> TYPE_WATCH
            0x04 -> when (minor) {
                0x06 -> TYPE_SPEAKER
                0x01, 0x02, 0x04 -> TYPE_BUDS
                else -> TYPE_GENERIC
            }
            else -> TYPE_GENERIC
        }
    }

    fun show(
        context: Context,
        name: String?,
        type: Int,
        battery: Int,
        id: String = ID,
        demo: Boolean = false,
    ) {
        val ctx = context.applicationContext
        if (!Prefs(ctx).fDevice) return
        val label = name?.takeIf { it.isNotBlank() } ?: "Bluetooth device"
        val hasBattery = battery in 0..100
        val accent = when {
            !hasBattery -> Colors.BLUE
            battery <= 20 -> Colors.RED
            battery <= 40 -> Colors.YELLOW
            else -> Colors.GREEN
        }
        val text = if (hasBattery) "Connected · $battery% battery" else "Connected"
        IslandRepository.upsert(
            IslandActivity(
                id = id, kind = Kind.DEVICE, packageName = ctx.packageName, title = label, text = text,
                compactText = if (hasBattery) "$battery%" else "Connected",
                icon = ContextCompat.getDrawable(ctx, iconRes(type)), tintIcon = true, accent = accent,
                progress = if (hasBattery) battery / 100f else -1f,
                deviceType = type, batteryLevel = battery,
                peek = true, peekMs = 4500L, peekAlways = demo,
                contentHash = label.hashCode() * 31 + battery + (type shl 16),
            )
        )
        handler.removeCallbacksAndMessages(id)
        handler.postAtTime({ if (IslandRepository.expandedId != id) IslandRepository.remove(id) }, id, SystemClock.uptimeMillis() + 7000)
    }
}
