package com.example.tvremote

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var irController: IrRemoteController
    private val wifiController = WifiRemoteController()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        irController = IrRemoteController(this)

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val etTvIp = findViewById<EditText>(R.id.etTvIp)
        val btnIrPower = findViewById<Button>(R.id.btnIrPower)
        val btnWifiPower = findViewById<Button>(R.id.btnWifiPower)

        tvStatus.text = if (irController.isSupported()) {
            getString(R.string.status_ready_ir_wifi)
        } else {
            getString(R.string.status_ready_wifi_only)
        }

        btnIrPower.setOnClickListener {
            val sent = irController.sendSamplePower()
            tvStatus.text = if (sent) {
                getString(R.string.ir_sent_success)
            } else {
                getString(R.string.ir_sent_failed)
            }
        }

        btnWifiPower.setOnClickListener {
            val ip = etTvIp.text.toString().trim()
            if (ip.isEmpty()) {
                tvStatus.text = getString(R.string.enter_tv_ip)
                return@setOnClickListener
            }

            tvStatus.text = getString(R.string.wifi_sending)
            lifecycleScope.launch {
                val result = wifiController.sendHttpCommand(ip, "/api/power")
                tvStatus.text = result.fold(
                    onSuccess = { getString(R.string.wifi_success, it) },
                    onFailure = { getString(R.string.wifi_failed, it.message ?: "") }
                )
            }
        }
    }
}
