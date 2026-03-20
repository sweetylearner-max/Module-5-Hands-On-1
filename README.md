# Background Task for Data Updates

An Android app that uses **WorkManager** to schedule one-time and periodic background tasks for fetching API data, with real-time progress tracking and constraint handling.

---

## Output Screenshots

<p align="center">
  <img src="https://github.com/user-attachments/assets/ca31ed3a-4c2e-4b72-8961-6718dc2d7e08" width="22%"/>
  <img src="https://github.com/user-attachments/assets/516049b0-7ef4-4964-b7a1-66e8cdd3bca2" width="22%"/>
  <img src="https://github.com/user-attachments/assets/c461b7a7-01e1-4512-a1f1-4bd348a0584a" width="22%"/>
  <img src="https://github.com/user-attachments/assets/bc779d3b-b2da-4245-9ed2-4f9cc5abf64d" width="22%"/>
</p>

---

## Features

- **Periodic Task** — every 15 min via `PeriodicWorkRequest` (network + battery constraints)
- **One-Time Task** — 10s initial delay via `OneTimeWorkRequest` (network constraint)
- **Cancel All** — cancels by tag via `cancelAllWorkByTag()`
- **Horizontal ProgressBar** — updates 0 → 25 → 50 → 75 → 100 via `setProgress()`
- **Work Status** display — Enqueued / Running / Succeeded / Failed / Cancelled
- **Output data** — `items_updated` count and `sync_time` timestamp returned on success
- **Exponential backoff** retry on failure (1 min base)

---

## WorkManager Progress Flow

```
DataUpdateWorker.doWork()
  setProgress(0%)   → "Work enqueued"
  setProgress(25%)  → network request simulation
  setProgress(50%)  → "Updating data..."
  setProgress(75%)  → saving data
  setProgress(100%) → Result.success(outputData)
                        ↳ items_updated = 5
                        ↳ sync_time = currentTimeMillis
```

---

## Project Structure

```
src/main/java/project/background/
├── MainActivity.kt        ← UI, WorkManager observer, button click handlers
├── DataUpdateWorker.kt    ← CoroutineWorker with progress steps
├── WorkManagerHelper.kt   ← schedulePeriodicDataUpdate / scheduleOneTimeDataUpdate
├── ApiService.kt          ← Retrofit API interface
└── DataModel.kt           ← ApiResponse, DataItem, LocalDataItem data classes
```

---

## Requirements

- Android Studio Hedgehog or later
- Min SDK: 24
- Language: Kotlin
- Libraries: WorkManager, Retrofit, Coroutines
- Theme: Material Components Purple (`#6200EE`) + DarkActionBar
