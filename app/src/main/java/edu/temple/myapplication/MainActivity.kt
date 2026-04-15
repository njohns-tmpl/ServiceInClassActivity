package edu.temple.myapplication

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        private const val DEFAULT_COUNTDOWN = 100
        private const val PREFS_NAME = "countdown_prefs"
        private const val KEY_PAUSED_VALUE = "paused_value"
    }

    lateinit var timerTextView: TextView
    lateinit var timeBinder: TimerService.TimerBinder
    var isConnected = false
    private var menu: Menu? = null
    private lateinit var serviceConnection: ServiceConnection
    private lateinit var prefs: SharedPreferences

    val timerHandler = Handler(Looper.getMainLooper()) {
        timerTextView.text = it.what.toString()
        true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        timerTextView = findViewById(R.id.textView)

        serviceConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                timeBinder = service as TimerService.TimerBinder
                timeBinder.setHandler(timerHandler)
                isConnected = true
                timerTextView.text = getSavedPausedValue().toString()
                updateMenuTitles()
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                isConnected = false
            }
        }

        bindService(
            Intent(this, TimerService::class.java),
            serviceConnection,
            BIND_AUTO_CREATE
        )

        timerTextView.text = getSavedPausedValue().toString()
    }

    override fun onDestroy() {
        super.onDestroy()

        if (isConnected) {
            if (!timeBinder.paused) {
                clearSavedPausedValue()
            }

            unbindService(serviceConnection)
            isConnected = false
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        this.menu = menu
        menuInflater.inflate(R.menu.main, menu)
        updateMenuTitles()
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.actionStartButton -> {
                if (!isConnected) return super.onOptionsItemSelected(item)

                if (timeBinder.paused) {
                    timeBinder.start(timerTextView.text.toString().toInt())
                    menu?.findItem(R.id.actionStartButton)?.title = "Pause"
                } else {
                    if (menu?.findItem(R.id.actionStartButton)?.title == "Pause") {
                        timeBinder.pause()
                        savePausedValue(timerTextView.text.toString().toInt())
                        menu?.findItem(R.id.actionStartButton)?.title = "Resume"
                        menu?.findItem(R.id.actionStopButton)?.title = "Reset"
                    } else {
                        val startValue = getSavedPausedValue()
                        timeBinder.start(startValue)
                        menu?.findItem(R.id.actionStartButton)?.title = "Pause"
                        menu?.findItem(R.id.actionStopButton)?.title = "Stop"
                    }
                }
            }

            R.id.actionStopButton -> {
                if (!isConnected) return super.onOptionsItemSelected(item)

                timeBinder.stop()
                clearSavedPausedValue()
                menu?.findItem(R.id.actionStartButton)?.title = "Start"
                menu?.findItem(R.id.actionStopButton)?.title = "Stop"
                timerTextView.text = DEFAULT_COUNTDOWN.toString()
            }
        }

        return super.onOptionsItemSelected(item)
    }

    private fun savePausedValue(value: Int) {
        prefs.edit().putInt(KEY_PAUSED_VALUE, value).apply()
    }

    private fun clearSavedPausedValue() {
        prefs.edit().remove(KEY_PAUSED_VALUE).apply()
    }

    private fun getSavedPausedValue(): Int {
        return prefs.getInt(KEY_PAUSED_VALUE, DEFAULT_COUNTDOWN)
    }

    private fun hasSavedPausedValue(): Boolean {
        return prefs.contains(KEY_PAUSED_VALUE)
    }

    private fun updateMenuTitles() {
        val startItem = menu?.findItem(R.id.actionStartButton)
        val stopItem = menu?.findItem(R.id.actionStopButton)

        if (!isConnected) {
            startItem?.title = if (hasSavedPausedValue()) "Resume" else "Start"
            stopItem?.title = "Stop"
            return
        }

        when {
            timeBinder.paused -> {
                startItem?.title = "Resume"
                stopItem?.title = "Reset"
            }
            hasSavedPausedValue() -> {
                startItem?.title = "Resume"
                stopItem?.title = "Reset"
            }
            else -> {
                startItem?.title = "Start"
                stopItem?.title = "Stop"
            }
        }
    }
}