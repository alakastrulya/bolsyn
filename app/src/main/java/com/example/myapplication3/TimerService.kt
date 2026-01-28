    package com.example.myapplication3

    import android.app.Service
    import android.content.Intent
    import android.os.IBinder
    import kotlinx.coroutines.*
    import androidx.localbroadcastmanager.content.LocalBroadcastManager

    class TimerService : Service() {

        companion object {
            const val ACTION_UPDATE = "com.example.myapplication3.TIMER_UPDATE"
            const val EXTRA_SECONDS = "seconds"
            var isRunning = false
                private set
        }

        private var job: Job? = null
        private var seconds = 0

        override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
            if (!isRunning) {
                isRunning = true
                seconds = 0
                startCounting()
            }
            return START_STICKY
        }


        private fun startCounting() {
            job = CoroutineScope(Dispatchers.Default).launch {
                while (isActive) {
                    delay(1000L)
                    seconds++
                    LocalBroadcastManager.getInstance(this@TimerService).sendBroadcast(
                        Intent(ACTION_UPDATE).apply { putExtra(EXTRA_SECONDS, seconds) }
                    )
                }
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            isRunning = false
            job?.cancel()
        }

        override fun onBind(intent: Intent?): IBinder? = null
    }