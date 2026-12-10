package com.example.spot.core

import android.content.Context
import android.hardware.*
import android.os.SystemClock
import kotlin.math.sqrt

class ShakeDetector(
    context: Context,
    private val onShake: () -> Unit
) : SensorEventListener {

    private val manager = context.getSystemService(
        Context.SENSOR_SERVICE
    ) as SensorManager

    private val accelerometer =
        manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastShake = 0L

    fun start() {
        accelerometer?.let {
            manager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    fun stop() {
        manager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Calculam intensitatea acceleratiei
        val acceleration = sqrt(x*x + y*y + z*z)

        val now = SystemClock.elapsedRealtime()

        if (acceleration > 22f && now - lastShake > 1500) {

            lastShake = now

            onShake()
        }
    }

    override fun onAccuracyChanged(
        sensor: Sensor?,
        accuracy: Int
    ) {}
}
