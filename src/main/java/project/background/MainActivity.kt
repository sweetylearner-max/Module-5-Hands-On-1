package project.background

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.work.WorkInfo
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private lateinit var tvLastSync: TextView
    private lateinit var btnStartPeriodic: Button
    private lateinit var btnStartOneTime: Button
    private lateinit var btnCancel: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupClickListeners()
        observeWorkStatus()
    }

    private fun initializeViews() {
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
        tvLastSync = findViewById(R.id.tvLastSync)
        btnStartPeriodic = findViewById(R.id.btnStartPeriodic)
        btnStartOneTime = findViewById(R.id.btnStartOneTime)
        btnCancel = findViewById(R.id.btnCancel)

        progressBar.max = 100
    }

    private fun setupClickListeners() {
        btnStartPeriodic.setOnClickListener {
            WorkManagerHelper.schedulePeriodicDataUpdate(this)
            Toast.makeText(this, "Periodic updates scheduled (every 15 minutes)", Toast.LENGTH_LONG).show()
        }

        btnStartOneTime.setOnClickListener {
            WorkManagerHelper.scheduleOneTimeDataUpdate(this)
            Toast.makeText(this, "One-time update started", Toast.LENGTH_SHORT).show()
        }

        btnCancel.setOnClickListener {
            WorkManagerHelper.cancelAllWork(this)
            tvStatus.text = "Updates cancelled"
            progressBar.progress = 0
            Toast.makeText(this, "All updates cancelled", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeWorkStatus() {
        WorkManagerHelper.observeWorkStatus(this).observe(this, Observer { workInfos ->
            if (workInfos.isNullOrEmpty()) {
                tvStatus.text = "No active work"
                return@Observer
            }

            val workInfo = workInfos[0]

            when (workInfo.state) {
                WorkInfo.State.ENQUEUED -> {
                    tvStatus.text = "Work enqueued - waiting to start"
                }
                WorkInfo.State.RUNNING -> {
                    tvStatus.text = "Updating data..."
                    val progress = workInfo.progress.getInt(DataUpdateWorker.PROGRESS, 0)
                    progressBar.progress = progress
                }
                WorkInfo.State.SUCCEEDED -> {
                    val itemsUpdated = workInfo.outputData.getInt("items_updated", 0)
                    val syncTime = workInfo.outputData.getLong("sync_time", System.currentTimeMillis())

                    tvStatus.text = "Update completed! Items updated: $itemsUpdated"
                    updateLastSyncTime(syncTime)
                    progressBar.progress = 100

                    Toast.makeText(this, "Data updated successfully", Toast.LENGTH_SHORT).show()
                }
                WorkInfo.State.FAILED -> {
                    val error = workInfo.outputData.getString("error") ?: "Unknown error"
                    tvStatus.text = "Update failed: $error"
                    progressBar.progress = 0

                    Toast.makeText(this, "Update failed: $error", Toast.LENGTH_SHORT).show()
                }
                WorkInfo.State.CANCELLED -> {
                    tvStatus.text = "Update cancelled"
                    progressBar.progress = 0
                }
                else -> {
                    tvStatus.text = "Status: ${workInfo.state.name}"
                }
            }
        })
    }

    private fun updateLastSyncTime(timestamp: Long) {
        val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.getDefault())
        val date = Date(timestamp)
        tvLastSync.text = "Last sync: ${dateFormat.format(date)}"
    }
}