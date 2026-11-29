package com.example.turnthemiddleages

import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

class MainActivity : ComponentActivity(), SensorEventListener {

    private var sensorManager: SensorManager? = null
    private var accSensor: Sensor? = null
    private var gravityInitialized = false
    private lateinit var numberview: TextView
    private val gravity = FloatArray(3)
    private var prof: ImageView? = null
    private var waitingForLift = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val levelhandler = levelhandler(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.firstrun)

        val controller = androidx.core.view.WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE


        var currentlevel = levelhandler.loadLevel()

        if (currentlevel > 0) {
            startActivity(Intent(this, levellogic::class.java))
            finish()
            return
        }

        val startbutton = findViewById<Button>(R.id.start)
        val hardcorecheckbox = findViewById<CheckBox>(R.id.hardcore)

        hardcorecheckbox.setOnClickListener {
            levelhandler.saveHardcore(hardcorecheckbox.isChecked)
        }

        if (currentlevel != 0) {
            startActivity(Intent(this@MainActivity, levellogic::class.java))
        }

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (accSensor == null) {
            setContentView(R.layout.device_is_not_supported)
        }

        startbutton.setOnClickListener {
            setContentView(R.layout.introduction)
            val progressbar = findViewById<ProgressBar>(R.id.connectbar)
            val textfield = findViewById<TextView>(R.id.textfield)
            levelhandler.saveLevel(currentlevel)
            prof = findViewById(R.id.prof)
            lifecycleScope.launch {
                textfield.setText(R.string.introduction)
                delay(2.seconds)
                textfield.setText(R.string.introductiontwo)
                delay(5.seconds)
                progressbar.visibility = View.GONE
                prof?.visibility = View.VISIBLE
                textfield.setText(R.string.tryit)
                gravityInitialized = false
                waitingForLift = true
                currentlevel = 1
            }
        }
    }

    private fun upanddown(view: View, height: Float = 300f, onEnd: (() -> Unit)? = null) {
        view.animate()
            .translationY(-height)
            .setDuration(400)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .translationY(200f)
                    .setDuration(500)
                    .setInterpolator(AccelerateInterpolator())
                    .withEndAction { onEnd?.invoke() }
                    .start()
            }
            .start()
    }

    override fun onResume() {
        super.onResume()
        accSensor?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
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

        if (::numberview.isInitialized) {
            numberview.text = "%.1f".format(up)
        }

        if (waitingForLift && up > 6f) {
            waitingForLift = false
            val px = 100 * resources.displayMetrics.density
            prof?.let {
                upanddown(it, px) {
                    startActivity(Intent(this@MainActivity, levellogic::class.java))
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

}