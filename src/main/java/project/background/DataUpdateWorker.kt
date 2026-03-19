package project.background

import android.content.Context
import android.util.Log
import androidx.work.*
import kotlinx.coroutines.delay

class DataUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val PROGRESS = "PROGRESS"
        const val WORK_NAME = "data_update_work"
        const val TAG = "DataUpdateWorker"
    }

    override suspend fun doWork(): Result {
        return try {
            // Get last sync time from input data or preferences
            val lastSyncTime = inputData.getLong("last_sync_time", 0L)

            // Simulate progress updates
            setProgress(workDataOf(PROGRESS to 0))
            delay(500) // Simulate initial setup

            setProgress(workDataOf(PROGRESS to 25))
            delay(500) // Simulate network request

            // Make API call (commented out for now)
            // val response = ApiClient.instance.getDataUpdates(lastSyncTime)

            setProgress(workDataOf(PROGRESS to 50))
            delay(500) // Simulate processing

            // Simulate successful response
            val isSuccess = true

            if (isSuccess) {
                // Simulate saving data
                setProgress(workDataOf(PROGRESS to 75))
                delay(500) // Simulate finalizing

                // Update last sync time
                val currentTime = System.currentTimeMillis()

                setProgress(workDataOf(PROGRESS to 100))

                // Return success with output data - fixed the type mismatch
                val outputData = Data.Builder()
                    .putLong("sync_time", currentTime)
                    .putInt("items_updated", 5) // Simulated number of items
                    .build()

                Result.success(outputData)
            } else {
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in background work", e)
            val outputData = Data.Builder()
                .putString("error", e.message ?: "Unknown error")
                .build()
            Result.failure(outputData)
        }
    }

    private suspend fun saveDataToLocal(dataList: List<DataItem>) {
        // Implement local storage logic (SharedPreferences, etc.)
        // For now, just log the data
        dataList.forEach { item ->
            Log.d(TAG, "Saving item: ${item.title}")
        }
        delay(500) // Simulate saving
    }
}