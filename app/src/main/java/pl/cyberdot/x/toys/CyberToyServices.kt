package pl.cyberdot.x.toys

import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import android.os.SystemClock
import com.nothing.ketchum.Glyph
import com.nothing.ketchum.GlyphMatrixManager
import com.nothing.ketchum.GlyphToy
import java.util.Calendar

abstract class BaseCyberToyService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private var matrix: GlyphMatrixManager? = null
    private val messenger = Messenger(object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            if (msg.what == GlyphToy.MSG_GLYPH_TOY &&
                msg.data.getString("data") == GlyphToy.EVENT_CHANGE) onLongPress()
        }
    })
    private val callback = object : GlyphMatrixManager.Callback {
        override fun onServiceConnected(name: ComponentName?) {
            matrix?.register(Glyph.DEVICE_23112)
            handler.removeCallbacksAndMessages(null)
            handler.post(object : Runnable {
                override fun run() {
                    val m = matrix ?: return
                    m.setMatrixFrame(frame())
                    handler.postDelayed(this, refreshMillis())
                }
            })
        }
        override fun onServiceDisconnected(name: ComponentName?) {}
    }
    override fun onBind(intent: Intent?): IBinder {
        matrix = GlyphMatrixManager.getInstance(applicationContext)
        matrix?.init(callback)
        return messenger.binder
    }
    override fun onUnbind(intent: Intent?): Boolean {
        handler.removeCallbacksAndMessages(null)
        matrix?.turnOff()
        matrix?.unInit()
        matrix = null
        return false
    }
    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        matrix?.turnOff()
        matrix?.unInit()
        matrix = null
        super.onDestroy()
    }
    protected open fun refreshMillis() = 1000L
    protected open fun onLongPress() {}
    protected abstract fun frame(): IntArray
    protected fun draw(symbol: Int, value: Int): IntArray {
        val out = IntArray(625)
        fun p(x: Int, y: Int) { if (x in 0..24 && y in 0..24) out[y * 25 + x] = 2047 }
        for (i in 3..21) { p(i, 2); p(i, 22); p(2, i); p(22, i) }
        val patterns = listOf(
            listOf("00100","01110","11111","01110","00100"),
            listOf("11111","10001","10101","10001","11111"),
            listOf("01110","10001","10001","10001","01110"),
            listOf("11111","00100","00100","00100","00100"),
            listOf("11111","10000","11110","00001","11110"),
            listOf("11111","10000","11110","10000","11111")
        )
        val pattern = patterns[Math.floorMod(symbol, patterns.size)]
        for (y in pattern.indices) for (x in pattern[y].indices)
            if (pattern[y][x] == '1') p(5 + x * 2, 5 + y * 2)
        val v = value.coerceIn(0, 99)
        for (bit in 0 until 7) if ((v shr bit) and 1 == 1) p(6 + bit * 2, 19)
        return out
    }
}
class CyberMusicService : BaseCyberToyService() {
    override fun frame(): IntArray {
        val active = (getSystemService(AUDIO_SERVICE) as AudioManager).isMusicActive
        return draw(0, if (active) 88 else 0)
    }
}
class CyberAgendaService : BaseCyberToyService() {
    override fun frame(): IntArray {
        val now = Calendar.getInstance()
        return draw(1, now.get(Calendar.DAY_OF_MONTH))
    }
}
class CyberBatteryService : BaseCyberToyService() {
    override fun frame(): IntArray {
        val b = getSystemService(BATTERY_SERVICE) as BatteryManager
        return draw(2, b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY))
    }
}
class CyberSystemService : BaseCyberToyService() {
    override fun frame(): IntArray {
        val c = Calendar.getInstance()
        return draw(3, c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE))
    }
}
class CyberTimerService : BaseCyberToyService() {
    private var endAt = 0L
    private var remaining = 300000L
    private var running = false
    override fun onLongPress() {
        if (running) {
            remaining = (endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            running = false
        } else {
            endAt = SystemClock.elapsedRealtime() + remaining
            running = true
        }
    }
    override fun frame(): IntArray {
        if (running) remaining = (endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0)
        if (remaining == 0L) running = false
        return draw(4, ((remaining / 60000) % 100).toInt())
    }
}
class CyberNotesService : BaseCyberToyService() {
    override fun frame(): IntArray {
        val note = getSharedPreferences("cyberdotx", Context.MODE_PRIVATE).getString("note", "NOTES") ?: "NOTES"
        return draw(5, note.length)
    }
}