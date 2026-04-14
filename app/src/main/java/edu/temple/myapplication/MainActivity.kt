package edu.temple.myapplication

import android.content.ComponentName
import android.content.Intent
import android.widget.TextView
import android.content.ServiceConnection
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.IBinder
import android.view.Menu
import android.view.MenuItem

import android.widget.Button

class MainActivity : AppCompatActivity() {
    lateinit var timerTextView : TextView
    lateinit var timeBinder : TimerService.TimerBinder
    var isConnected = false
    private var menu: Menu? = null

    val timerHandler = Handler(Looper.getMainLooper()) {
        timerTextView.text = it.what.toString()
        true
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timerTextView = findViewById(R.id.textView)


        val serviceConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                timeBinder = service as TimerService.TimerBinder
                timeBinder.setHandler(timerHandler)
                isConnected = true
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

        timerTextView.text = 99.toString()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        this.menu = menu
        menuInflater.inflate(R.menu.main, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean{
        when (item.itemId) {
            R.id.actionStartButton -> {
                if (isConnected && timeBinder.paused) {
                    timeBinder.start(timerTextView.text.toString().toInt())
                    menu?.findItem(R.id.actionStartButton)?.title = "Resume"
                }
                if (isConnected && !timeBinder.paused) {
                    if (menu?.findItem(R.id.actionStartButton)?.title == "Pause"){
                        timeBinder.pause()
                        menu?.findItem(R.id.actionStartButton)?.title = "Resume"
                    }
                    else {
                        menu?.findItem(R.id.actionStopButton)?.title = "Reset"
                        timeBinder.start(timerTextView.text.toString().toInt())
                        menu?.findItem(R.id.actionStartButton)?.title = "Pause"
                    }
                }
            }

            R.id.actionStopButton -> {
                timeBinder.stop()
                menu?.findItem(R.id.actionStartButton)?.title = "Start"
                menu?.findItem(R.id.actionStopButton)?.title = "Stop"
                timerTextView.text = 99.toString()
            }
        }
        return super.onOptionsItemSelected(item)
    }
}