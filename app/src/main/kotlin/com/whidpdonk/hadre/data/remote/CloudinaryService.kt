package com.whidpdonk.hadre.data.remote

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.whidpdonk.hadre.BuildConfig
import com.whidpdonk.hadre.data.model.MediaType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class UploadResult(
    val url: String,
    val thumbnailUrl: String = "",  // for video
    val mediaType: MediaType,
    val publicId: String,
    val durationSeconds: Int = 0
)

@Singleton
class CloudinaryService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        fun initialize(context: Context) {
            val config = mapOf(
                "cloud_name" to BuildConfig.CLOUDINARY_CLOUD_NAME,
                "api_key"    to BuildConfig.CLOUDINARY_API_KEY,
                "api_secret" to BuildConfig.CLOUDINARY_API_SECRET,
                "secure"     to true
            )
            try {
                MediaManager.init(context, config)
            } catch (_: Exception) { /* Already initialized */ }
        }
    }

    suspend fun uploadImage(
        uri: Uri,
        folder: String = "hadre/images"
    ): UploadResult = suspendCancellableCoroutine { cont ->
        val requestId = MediaManager.get()
            .upload(uri)
            .option("folder", folder)
            .option("resource_type", "image")
            .option("quality", "auto:good")
            .option("fetch_format", "auto")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url       = resultData["secure_url"] as? String ?: ""
                    val publicId  = resultData["public_id"] as? String ?: ""
                    cont.resume(UploadResult(url, "", MediaType.IMAGE, publicId))
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    cont.resumeWithException(Exception(error.description))
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {
                    cont.resumeWithException(Exception("Upload rescheduled: ${error.description}"))
                }
            }).dispatch()

        cont.invokeOnCancellation {
            try { MediaManager.get().cancelRequest(requestId) } catch (_: Exception) {}
        }
    }

    suspend fun uploadVideo(
        uri: Uri,
        folder: String = "hadre/videos"
    ): UploadResult = suspendCancellableCoroutine { cont ->
        MediaManager.get()
            .upload(uri)
            .option("folder", folder)
            .option("resource_type", "video")
            .option("quality", "auto")
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val url      = resultData["secure_url"] as? String ?: ""
                    val publicId = resultData["public_id"] as? String ?: ""
                    val duration = (resultData["duration"] as? Double)?.toInt() ?: 0
                    // Generate thumbnail via Cloudinary URL transformation
                    val thumbnail = url
                        .replace("/upload/", "/upload/so_0,w_400,h_300,c_fill/")
                        .replace(".mp4", ".jpg")
                    cont.resume(UploadResult(url, thumbnail, MediaType.VIDEO, publicId, duration))
                }
                override fun onError(requestId: String, error: ErrorInfo) {
                    cont.resumeWithException(Exception(error.description))
                }
                override fun onReschedule(requestId: String, error: ErrorInfo) {
                    cont.resumeWithException(Exception("Upload rescheduled: ${error.description}"))
                }
            }).dispatch()
    }

    /** Upload an avatar image – applies circle crop + 400px resize */
    suspend fun uploadAvatar(uri: Uri, uid: String): UploadResult {
        return suspendCancellableCoroutine { cont ->
            MediaManager.get()
                .upload(uri)
                .option("folder", "hadre/avatars")
                .option("public_id", uid)
                .option("overwrite", true)
                .option("resource_type", "image")
                .option("transformation", listOf(
                    mapOf("width" to 400, "height" to 400, "crop" to "fill", "gravity" to "face")
                ))
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String) {}
                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        val url      = resultData["secure_url"] as? String ?: ""
                        val publicId = resultData["public_id"] as? String ?: ""
                        cont.resume(UploadResult(url, "", MediaType.IMAGE, publicId))
                    }
                    override fun onError(requestId: String, error: ErrorInfo) {
                        cont.resumeWithException(Exception(error.description))
                    }
                    override fun onReschedule(requestId: String, error: ErrorInfo) {
                        cont.resumeWithException(Exception(error.description))
                    }
                }).dispatch()
        }
    }
}
