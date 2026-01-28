package com.example.myapplication3

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TimerUpdateReceiver(
    private val onTick: (Int) -> Unit
) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TimerService.ACTION_UPDATE) {
            val secs = intent.getIntExtra(TimerService.EXTRA_SECONDS, 0)
            onTick(secs)
        }
    }
}