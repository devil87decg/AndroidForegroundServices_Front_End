package edu.nus.xxandroidwalkthrough20261214.upload

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.IBinder
import android.provider.OpenableColumns
import androidx.core.app.NotificationCompat
import edu.nus.xxandroidwalkthrough20261214.data.model.Photo
import edu.nus.xxandroidwalkthrough20261214.data.network.RetrofitClient
import edu.nus.xxandroidwalkthrough20261214.data.network.apiCall
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.BufferedSink
import okio.source

class UploadService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            job?.cancel()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val userId = intent?.getLongExtra(EXTRA_USER_ID, -1L) ?: -1L
        val clip = intent?.clipData
        val uris = (0 until (clip?.itemCount ?: 0)).mapNotNull { clip?.getItemAt(it)?.uri }

        // Android requires startForeground() within ~5s of startForegroundService(),
        // even if we are about to bail out, so always call it first.
        createChannel()
        startForeground(
            NOTIF_ID,
            progressNotification("Preparing upload...", 0, uris.size.coerceAtLeast(1)),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )

        if ((userId < 0) || uris.isEmpty()) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        job?.cancel()
        job = scope.launch {
            var failed = 0
            var lastError: String? = null
            uris.forEachIndexed { i, uri ->
                notify(progressNotification("Uploading photo ${i + 1} of ${uris.size}", i, uris.size))
                uploadOne(userId, uri).onFailure { failed++; lastError = it.message }
            }
            val ok = uris.size - failed
            val text = if (failed == 0) "$ok photo(s) uploaded"
            else "$ok uploaded, $failed failed: ${lastError ?: "unknown error"}"
            // keep a result notification after the service stops
            stopForeground(STOP_FOREGROUND_DETACH)
            notify(doneNotification(text))
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private suspend fun uploadOne(userId: Long, uri: Uri): Result<List<Photo>> = apiCall {
        val resolver = contentResolver
        val mediaType = resolver.getType(uri)?.toMediaTypeOrNull()
        val body = object : RequestBody() {
            override fun contentType() = mediaType
            override fun writeTo(sink: BufferedSink) {
                resolver.openInputStream(uri)!!.source().use { sink.writeAll(it) }
            }
        }
        val part = MultipartBody.Part.createFormData("files", displayName(uri), body)
        RetrofitClient.photoApi.uploadPhotos(userId, listOf(part))
    }

    private fun displayName(uri: Uri): String =
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null } ?: "photo.jpg"

    private fun progressNotification(text: String, done: Int, total: Int): Notification {
        val cancel = PendingIntent.getService(
            this, 0,
            Intent(this, UploadService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setContentTitle("Uploading photos")
            .setContentText(text)
            .setProgress(total, done, false)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .addAction(0, "Cancel", cancel)
            .build()
    }

    private fun doneNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_upload_done)
            .setContentTitle("Upload finished")
            .setContentText(text)
            .setAutoCancel(true)
            .build()

    private fun notify(n: Notification) =
        getSystemService(NotificationManager::class.java).notify(NOTIF_ID, n)

    private fun createChannel() {
        val nm = getSystemService(NotificationManager::class.java)
        if (nm.getNotificationChannel(CHANNEL_ID) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Photo uploads", NotificationManager.IMPORTANCE_LOW),
            )
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_USER_ID = "user_id"
        const val ACTION_CANCEL = "edu.nus.xxandroidwalkthrough20261214.CANCEL_UPLOAD"
        private const val CHANNEL_ID = "photo_uploads"
        private const val NOTIF_ID = 1001
    }
}