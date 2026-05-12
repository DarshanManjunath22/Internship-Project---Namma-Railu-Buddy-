package com.nammarailu.buddy.ui.alarm

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nammarailu.buddy.databinding.ActivityActiveAlarmBinding
import com.nammarailu.buddy.service.AlarmForegroundService
import com.nammarailu.buddy.service.GeofenceHelper
import com.nammarailu.buddy.util.Constants

class ActiveAlarmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActiveAlarmBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActiveAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val train = intent.getStringExtra(Constants.EXTRA_TRAIN_NUMBER).orEmpty()
        val dest = intent.getStringExtra(Constants.EXTRA_DESTINATION_CODE).orEmpty()

        binding.tvTitle.text = "🚨 You are arriving!"
        binding.tvDetails.text = "Train: $train\nStation: $dest\n\nGet ready to deboard."

        binding.btnStop.setOnClickListener {
            AlarmForegroundService.stop(this)
            GeofenceHelper(this).clear()
            finish()
        }
    }
}
