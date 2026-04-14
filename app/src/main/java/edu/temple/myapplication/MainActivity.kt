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
import android.widget.Button

class MainActivity : AppCompatActivity() {
    lateinit var timerTextView : TextView
    lateinit var timeBinder : TimerService.TimerBinder
    var isConnected = false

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

        findViewById<Button>(R.id.startButton).setOnClickListener {
            if (isConnected && timeBinder.paused) {
                timeBinder.start(timerTextView.text.toString().toInt())
                findViewById<Button>(R.id.startButton).text = "Resume"
            }
            if (isConnected && !timeBinder.paused) {
                if (findViewById<Button>(R.id.startButton).text == "Pause"){
                    timeBinder.pause()
                    findViewById<Button>(R.id.startButton).text = "Resume"
                }
                else {
                    timeBinder.start(timerTextView.text.toString().toInt())
                    findViewById<Button>(R.id.startButton).text = "Pause"
                }
            }
        }

        
        findViewById<Button>(R.id.stopButton).setOnClickListener {
            timeBinder.stop()
            findViewById<Button>(R.id.startButton).text = "Start"
        }
    }
}