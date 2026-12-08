package com.paweljadach.juststeps

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** One-shot read of [Sensor.TYPE_STEP_COUNTER] without keeping a long-lived listener. */
object StepCounterSampler {
    fun readCounterOrNull(context: Context, timeoutMs: Long = 2_500L): Float? {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return null
        val latch = CountDownLatch(1)
        val value = AtomicReference<Float?>(null)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event?.sensor?.type != Sensor.TYPE_STEP_COUNTER) return
                val total = event.values.firstOrNull() ?: return
                if (value.compareAndSet(null, total)) {
                    latch.countDown()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        return try {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            latch.await(timeoutMs, TimeUnit.MILLISECONDS)
            value.get()
        } finally {
            manager.unregisterListener(listener)
        }
    }
}
