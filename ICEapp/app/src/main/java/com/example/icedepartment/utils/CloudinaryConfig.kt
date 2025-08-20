package com.example.icedepartment.utils

import android.content.Context
import android.net.Uri
import com.cloudinary.Cloudinary
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import java.io.ByteArrayOutputStream

object CloudinaryConfig {
    
    // আপনার Cloudinary credentials এখানে রাখুন
    // Cloudinary Dashboard থেকে এই values নিন
    private const val CLOUD_NAME = "doyi5xdka" // আপনার cloud name
    private const val API_KEY = "978696625913548" // আপনার API key
    private const val API_SECRET = "F1wtcUZ8jnnpIze93Nc3PZ2poGc" // আপনার API secret
    
    private var cloudinary: Cloudinary? = null
    
    fun init(context: Context) {
        if (cloudinary == null) {
            val config = HashMap<String, String>()
            config["cloud_name"] = CLOUD_NAME
            config["api_key"] = API_KEY
            config["api_secret"] = API_SECRET
            
            MediaManager.init(context, config)
            cloudinary = Cloudinary(config)
        }
    }
    
    suspend fun uploadImage(imageUri: Uri, folder: String = "notices"): String {
        return suspendCancellableCoroutine { continuation ->
            val requestId = MediaManager.get()
                .upload(imageUri)
                .option("public_id", "${folder}_${System.currentTimeMillis()}")
                .option("folder", folder)
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String?) {
                        // Upload started
                    }
                    
                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {
                        // Upload progress
                    }
                    
                    override fun onSuccess(requestId: String?, resultData: MutableMap<Any?, Any?>?) {
                        val secureUrl = resultData?.get("secure_url") as? String
                        if (secureUrl != null) {
                            continuation.resume(secureUrl)
                        } else {
                            continuation.resumeWithException(Exception("Upload failed: No URL returned"))
                        }
                    }
                    
                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        continuation.resumeWithException(Exception("Upload failed: ${error?.description}"))
                    }
                    
                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                        continuation.resumeWithException(Exception("Upload rescheduled: ${error?.description}"))
                    }
                })
                .dispatch()
        }
    }
    
    fun getCloudinary(): Cloudinary? {
        return cloudinary
    }

    suspend fun compressImage(context: Context, imageUri: Uri, maxSizeBytes: Int = 10 * 1024 * 1024): ByteArray {
        val inputStream = context.contentResolver.openInputStream(imageUri)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        var quality = 100
        var byteArray: ByteArray
        do {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            byteArray = stream.toByteArray()
            quality -= 5
        } while (byteArray.size > maxSizeBytes && quality > 10)
        return byteArray
    }

    suspend fun uploadCompressedImage(context: Context, imageUri: Uri, folder: String = "notices"): String {
        val compressed = compressImage(context, imageUri)
        return suspendCancellableCoroutine { continuation ->
            val requestId = MediaManager.get()
                .upload(compressed)
                .option("resource_type", "image")
                .option("public_id", "${folder}_${System.currentTimeMillis()}")
                .option("folder", folder)
                .callback(object : UploadCallback {
                    override fun onStart(requestId: String?) {}
                    override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                    override fun onSuccess(requestId: String?, resultData: MutableMap<Any?, Any?>?) {
                        val secureUrl = resultData?.get("secure_url") as? String
                        if (secureUrl != null) {
                            continuation.resume(secureUrl)
                        } else {
                            continuation.resumeWithException(Exception("Upload failed: No URL returned"))
                        }
                    }
                    override fun onError(requestId: String?, error: ErrorInfo?) {
                        continuation.resumeWithException(Exception("Upload failed: ${error?.description}"))
                    }
                    override fun onReschedule(requestId: String?, error: ErrorInfo?) {
                        continuation.resumeWithException(Exception("Upload rescheduled: ${error?.description}"))
                    }
                })
                .dispatch()
        }
    }

    suspend fun deleteFromCloudinary(publicId: String, resourceType: String = "image"): Boolean {
        return try {
            val result = cloudinary?.uploader()?.destroy(publicId, mapOf("resource_type" to resourceType))
            result?.get("result") == "ok"
        } catch (e: Exception) {
            false
        }
    }
} 