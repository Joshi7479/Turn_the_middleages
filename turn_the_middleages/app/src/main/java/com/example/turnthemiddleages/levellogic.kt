package com.example.turnthemiddleages

import android.graphics.RectF
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.Surface
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import android.os.Build
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.FractionRes
import androidx.lifecycle.lifecycleScope
import android.os.SystemClock
import android.widget.EditText
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import android.view.inputmethod.EditorInfo

class levellogic : ComponentActivity(), SensorEventListener {

    private var gameView: GameView? = null
    private var sensorManager: SensorManager? = null
    private var accSensor: Sensor? = null
    private val gravity = FloatArray(3)
    private var gravityInitialized = false
    private var tiltDirection = 0
    private val tiltOn = 10f
    private lateinit var handler: levelhandler
    private var neededtime = 0
    private var timerJob: Job? = null
    private var elapsedBeforePause = 0L
    private var startTime: Long = 0L
    private var playedLevel = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handler = levelhandler(this) { loadview(1) }
        var currentlevel = handler.loadLevel()
        if (currentlevel <= 0) {
            currentlevel = 1
            handler.saveLevel(currentlevel)
        }
        playedLevel = currentlevel

        if (currentlevel > 16) {
            setContentView(R.layout.everyleveldone)
            val restartbutton = findViewById<Button>(R.id.restart)
            val scoreview = findViewById<TextView>(R.id.score)
            val deathscoreview = findViewById<TextView>(R.id.deathscore)
            val bestscoreview = findViewById<TextView>(R.id.bestscore)
            deathscoreview.setText(
                getString(R.string.deathscrore) + handler.loaddeathnumber().toString()
            )
            scoreview.text = String.format(
                getString(R.string.score) + "%02d:%02d",
                handler.loadTime() / 60,
                handler.loadTime() % 60
            )
            bestscoreview.text = String.format(
                getString(R.string.bestscore) + "%02d:%02d",
                handler.loadbesttime() / 60,
                handler.loadbesttime() % 60
            )

            restartbutton.setOnClickListener {
                handler.saveBestTime()
                handler.resetdeathcounter()
                handler.saveTime(0)
                handler.saveLevel(0)
                recreate()
            }
            return
        }

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accSensor == null) {
            setContentView(R.layout.device_is_not_supported)
            return
        }
        setContentView(R.layout.gameview)
        val levelview = findViewById<TextView>(R.id.levelview)
        val timeview = findViewById<TextView>(R.id.ticker)
        gameView = findViewById(R.id.gameView)

        gameView?.onGoalReached = { handler.leveldone(true) }
        gameView?.onFailed = { loadview(2) }
        gameView?.pause()

        val menubutton = findViewById<TextView>(R.id.menu)

        menubutton.setOnClickListener {
            gameView?.pause()
            stopTimer()
            val topbar = findViewById<FrameLayout>(R.id.topbar)
            val gameviewlayout = findViewById<LinearLayout>(R.id.gameviewlayout)
            val menulayout = findViewById<FrameLayout>(R.id.menulayout)
            topbar.visibility = View.GONE
            gameviewlayout.visibility = View.GONE
            menulayout.visibility = View.VISIBLE
            val resumebutton = findViewById<Button>(R.id.resume)
            val minusonelevel = findViewById<Button>(R.id.golevelback)
            val restartbutton = findViewById<Button>(R.id.restart)
            resumebutton.setOnClickListener {
                gameView?.resume()
                topbar.visibility = View.VISIBLE
                gameviewlayout.visibility = View.VISIBLE
                menulayout.visibility = View.GONE
                startTimer()
            }
            minusonelevel.setOnClickListener {
                currentlevel -= 1
                if (currentlevel < 1) {
                    currentlevel = 1
                }
                handler.saveLevel(currentlevel)
                recreate()
            }
            restartbutton.setOnClickListener {
                handler.saveLevel(currentlevel)
                recreate()
            }
        }

        val currentlevelplatforms = when (currentlevel) {
            1 -> listOf(
                RectF(600f, 1650f, 950f, 1700f),
                RectF(100f, 1200f, 450f, 1250f),
                RectF(1200f, 1500f, 1600f, 1550f),
                RectF(2000f, 1500f, 2200f, 1550f),
                RectF(2500f, 1650f, 2900f, 1700f),
                RectF(3000f, 1700f, 3500f, 1750f)
            )

            2 -> listOf(
                RectF(600f, 1650f, 950f, 1700f),
                RectF(100f, 1200f, 450f, 1250f),
                RectF(1200f, 1300f, 1600f, 1350f),
                RectF(1800f, 1200f, 2200f, 1250f),
                RectF(2500f, 1650f, 2900f, 1700f),
                RectF(3000f, 1700f, 3500f, 1750f)
            )

            3 -> listOf(
                RectF(600f, 1650f, 950f, 1700f),
                RectF(100f, 1200f, 450f, 1250f),
                RectF(1200f, 1500f, 1600f, 1550f),
                RectF(1800f, 1200f, 2200f, 1250f),
                RectF(2500f, 1650f, 2900f, 1700f),
                RectF(3000f, 1700f, 3500f, 1750f)
            )

            4 -> listOf(
                RectF(300f, 1750f, 650f, 1800f),
                RectF(800f, 1400f, 850f, 1450f),
                RectF(1200f, 1100f, 1600f, 1150f),
                RectF(1900f, 1200f, 2500f, 1250f),
                RectF(2500f, 1650f, 2900f, 1700f),
                RectF(3000f, 1500f, 3500f, 1550f)
            )

            5 -> listOf(
                RectF(600f, 1650f, 750f, 1700f),
                RectF(100f, 1200f, 250f, 1250f),
                RectF(1100f, 1500f, 1500f, 1550f),
                RectF(1800f, 1200f, 1900f, 1250f),
                RectF(2300f, 1650f, 2800f, 1700f),
                RectF(3000f, 1300f, 3200f, 1350f)
            )

            6 -> listOf(
                RectF(800f, 850f, 950f, 900f),
                RectF(200f, 700f, 450f, 750f),
                RectF(1200f, 500f, 1600f, 550f),
                RectF(2400f, 1650f, 2700f, 1700f),
                RectF(3000f, 1700f, 3500f, 1750f)
            )

            7 -> listOf(
                RectF(800f, 1150f, 950f, 1200f),
                RectF(200f, 700f, 450f, 750f),
                RectF(1400f, 1100f, 1600f, 1150f),
                RectF(2100f, 1450f, 2700f, 1500f),
                RectF(3000f, 1300f, 3500f, 1350f)
            )

            8 -> listOf(
                RectF(600f, 1650f, 950f, 1700f),
                RectF(100f, 1200f, 450f, 1250f),
                RectF(1200f, 1500f, 1600f, 1550f),
                RectF(1800f, 1200f, 2200f, 1250f),
                RectF(2500f, 1650f, 2900f, 1700f),
                RectF(3000f, 1700f, 3500f, 1750f)
            )

            9 -> listOf(
                RectF(600f, 1650f, 950f, 1700f),
                RectF(300f, 1600f, 450f, 1650f),
                RectF(1100f, 1500f, 1300f, 1550f),
                RectF(1600f, 1200f, 2000f, 1250f),
                RectF(2500f, 1750f, 2700f, 1800f),
                RectF(3000f, 1500f, 3500f, 1550f)
            )

            10 -> listOf(
                RectF(300f, 1750f, 650f, 1800f),
                RectF(800f, 1400f, 850f, 1450f),
                RectF(1200f, 1100f, 1600f, 1150f),
                RectF(1900f, 1200f, 2500f, 1250f),
                RectF(2500f, 1650f, 2900f, 1700f),
                RectF(3000f, 1500f, 3500f, 1550f)
            )

            11 -> listOf(
                RectF(550f, 1750f, 650f, 1800f),
                RectF(100f, 1300f, 200f, 1350f),
                RectF(900f, 1500f, 1100f, 1550f),
                RectF(1400f, 1700f, 1500f, 1750f),
                RectF(1800f, 1700f, 2000f, 1750f),
                RectF(2300f, 1550f, 2450f, 1600f),
                RectF(3000f, 1700f, 3300f, 1750f)
            )

            12 -> listOf(
                RectF(800f, 1850f, 950f, 1900f),
                RectF(200f, 700f, 450f, 750f),
                RectF(1200f, 1800f, 1600f, 1850f),
                RectF(2000f, 1650f, 2300f, 1700f),
                RectF(2000f, 1350f, 2300f, 1400f),
                RectF(2000f, 1050f, 2300f, 1100f),
                RectF(2500f, 1300f, 2700f, 1350f),
                RectF(2900f, 1300f, 2950f, 1350f),
                RectF(3300f, 1300f, 3350f, 1350f),
            )

            13 -> listOf(
                RectF(800f, 1150f, 950f, 1200f),
                RectF(200f, 1300f, 450f, 1350f),
                RectF(1400f, 1100f, 1600f, 1150f),
                RectF(2100f, 1450f, 2700f, 1500f),
                RectF(2900f, 1300f, 2950f, 1350f),
                RectF(3300f, 1300f, 3350f, 1350f),
            )

            14 -> listOf(
                RectF(700f, 650f, 850f, 700f),
                RectF(100f, 200f, 450f, 250f),
                RectF(1200f, 500f, 1400f, 550f),
                RectF(1800f, 1200f, 2200f, 1250f),
                RectF(2500f, 1650f, 2900f, 1700f),
                RectF(3000f, 1700f, 3500f, 1750f)
            )

            15 -> listOf(
                RectF(600f, 1650f, 750f, 1700f),
                RectF(300f, 1600f, 450f, 1650f),
                RectF(1100f, 1500f, 1300f, 1550f),
                RectF(1600f, 1200f, 2000f, 1250f),
                RectF(2500f, 1750f, 2550f, 1800f),
                RectF(3000f, 1800f, 3200f, 1850f)
            )

            else -> listOf(
                RectF(100f, 550f, 250f, 600f),
                RectF(745f, 500f, 795f, 550f),
                RectF(1000f, 900f, 1200f, 950f),
                RectF(1900f, 1550f, 2050f, 1600f),
                RectF(2000f, 1200f, 2250f, 1250f),
                RectF(2800f, 1500f, 3500f, 1550f)
            )
        }
        vibration(this, 50)
        if (currentlevel == 16) {
            gameView?.loadLevel(currentlevelplatforms, true, false, 0f, 0f, 0f)
        } else if (currentlevel == 8) {
            gameView?.loadLevel(currentlevelplatforms, false, true, 1200f, 2000f, 2150f)
        } else if (currentlevel == 12) {
            gameView?.loadLevel(currentlevelplatforms, false, true, 1050f, 2000f, 2300f)
        }else {
            gameView?.loadLevel(currentlevelplatforms, false, false, 0f, 0f ,0f)
        }
        levelview.text = currentlevel.toString()
    }

    override fun onResume() {
        super.onResume()
        val gv = gameView ?: return
        gravityInitialized = false
        tiltDirection = 0
        accSensor?.let { sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        if (findViewById<View>(R.id.menulayout).visibility != View.VISIBLE) {
            gv.resume()
            startTimer()
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
        gameView?.pause()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val gv = gameView ?: return
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        if (!gravityInitialized) {
            event.values.copyInto(gravity, endIndex = 3)
            gravityInitialized = true
            return
        }

        val alpha = 0.8f
        for (i in 0..2) {
            gravity[i] = alpha * gravity[i] + (1 - alpha) * event.values[i]
        }

        val lx = event.values[0] - gravity[0]
        val ly = event.values[1] - gravity[1]
        val lz = event.values[2] - gravity[2]

        val gNorm = kotlin.math.sqrt(
            gravity[0] * gravity[0] + gravity[1] * gravity[1] + gravity[2] * gravity[2]
        )
        if (gNorm < 1f) return

        val up = (lx * gravity[0] + ly * gravity[1] + lz * gravity[2]) / gNorm

        if (up > 4f) {
            vibration(this, 50)
            gv.jump()
        }

        val screenX = when (gv.display?.rotation) {
            Surface.ROTATION_90 -> -gravity[1]
            Surface.ROTATION_180 -> -gravity[0]
            Surface.ROTATION_270 -> gravity[1]
            else -> gravity[0]
        }

        val sinTilt = (-screenX / gNorm).coerceIn(-1f, 1f)
        val tilt = Math.toDegrees(kotlin.math.asin(sinTilt).toDouble()).toFloat()

        if (tilt > tiltOn) {
            gv.moveRight()
        } else if (tilt < -tiltOn) {
            gv.moveLeft()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun loadview(viewnumber: Int) {
        runOnUiThread {
            stopTimer()
            val savedTime = handler.loadTime()
            neededtime += savedTime
            handler.saveTime(neededtime)
            gameView?.pause()
            gameView = null
            when (viewnumber) {
                1 -> {
                    if (playedLevel < 16) {
                        vibration(this, 100)
                        setContentView(R.layout.levelwon)
                        findViewById<TextView>(R.id.levelscore).text = String.format(getString(R.string.score) + "%02d:%02d", neededtime / 60, neededtime % 60)
                        findViewById<Button>(R.id.newlevel).setOnClickListener {
                            neededtime = 0
                            recreate()
                        }
                    } else {
                        recreate()
                    }
                }
                2 -> {
                    vibration(this, 300)
                    handler.adddeath(1)
                    setContentView(R.layout.youloose)
                    findViewById<Button>(R.id.retry).setOnClickListener {
                        if (handler.loadHardcore() == true) {
                            handler.saveLevel(1)
                        }
                        recreate()
                    }
                }
            }
        }
    }
    fun vibration(context: Context, duration: Long) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        val vibrator = vibratorManager.defaultVibrator
        val effect = VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
        vibrator.vibrate(effect)
    }
    private fun startTimer() {
        if (timerJob?.isActive == true) return
        val ticker = findViewById<TextView>(R.id.ticker)
        startTime = SystemClock.elapsedRealtime()
        timerJob = lifecycleScope.launch {
            while (isActive) {
                val millis = elapsedBeforePause + SystemClock.elapsedRealtime() - startTime
                neededtime = (millis / 1000).toInt()
                ticker.text = String.format("%02d:%02d", neededtime / 60, neededtime % 60)
                delay(200L)
            }
        }
    }

    private fun stopTimer() {
        if (timerJob?.isActive == true) {
            elapsedBeforePause += SystemClock.elapsedRealtime() - startTime
            neededtime = (elapsedBeforePause / 1000).toInt()
        }
        timerJob?.cancel()
        timerJob = null
    }
}

