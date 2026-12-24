package com.example.rentnear.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.rentnear.data.locals.property.PropertyRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val propertyRepository: PropertyRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            propertyRepository.refreshAll()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

}


/*
* Responsible for calling syncworker -> syncworker calls for fresh data. when network available.
* */

fun triggerImmediateSync(context: Context) {
    val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    // one time requesdt to syncWorker
    val immediateRequest = OneTimeWorkRequestBuilder<SyncWorker>()
        .setConstraints(constraints)
        .build()

    // schedule the task
    WorkManager.getInstance(context).enqueueUniqueWork(
        "property_immediate_sync",
        ExistingWorkPolicy.REPLACE,
        immediateRequest
    )
}