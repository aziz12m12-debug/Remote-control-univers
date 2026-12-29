package com.example.tvremote

import android.content.Context
import android.hardware.ConsumerIrManager

class IrRemoteController(context: Context) {

    private val consumerIrManager: ConsumerIrManager? =
        context.getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager

    fun isSupported(): Boolean {
        return consumerIrManager?.hasIrEmitter() == true
    }

    fun sendRaw(carrierFrequency: Int, pattern: IntArray): Boolean {
        val manager = consumerIrManager ?: return false
        if (!manager.hasIrEmitter()) return false
        return try {
            manager.transmit(carrierFrequency, pattern)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun sendSamplePower(): Boolean {
        // نمط نبضي تجريبي بتردد 38kHz لاختبار مرسل الأشعة تحت الحمراء
        val samplePattern = intArrayOf(
            9000, 4500,
            560, 560, 560, 1690, 560, 560, 560, 1690,
            560, 560, 560, 1690, 560, 560, 560, 560,
            560, 1690, 560, 560, 560, 1690, 560, 560,
            560, 560, 560, 560, 560, 1690, 560, 560
        )
        return sendRaw(38000, samplePattern)
    }
}
