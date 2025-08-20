package com.example.icedepartment.repository

import android.content.Context
import android.net.Uri
import com.example.icedepartment.model.Notice
import com.example.icedepartment.model.Comment
import com.example.icedepartment.utils.CloudinaryConfig
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class NoticeRepository(private val context: Context) {
    private val db = FirebaseFirestore.getInstance()

    suspend fun uploadNotice(title: String, description: String, imageUri: Uri?, fileUri: Uri?): Result<Unit> {
        return try {
            var imageUrl = ""
            var fileUrl = ""
            var imagePublicId = ""
            var filePublicId = ""
            val noticeId = db.collection("notices").document().id

            // Cloudinary দিয়ে image upload (compressed)
            imageUri?.let {
                val publicId = "notices_${System.currentTimeMillis()}"
                imageUrl = CloudinaryConfig.uploadCompressedImage(context, it, "notices")
                imagePublicId = publicId
            }
            
            // Cloudinary দিয়ে file upload (compressed, if file is image type)
            fileUri?.let {
                val publicId = "files_${System.currentTimeMillis()}"
                fileUrl = CloudinaryConfig.uploadCompressedImage(context, it, "files")
                filePublicId = publicId
            }

            val notice = Notice(
                id = noticeId,
                title = title,
                description = description,
                imageUrl = imageUrl,
                fileUrl = fileUrl,
                imagePublicId = imagePublicId,
                filePublicId = filePublicId,
                timestamp = System.currentTimeMillis()
            )
            db.collection("notices").document(noticeId).set(notice).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllNotices(): List<Notice> {
        return try {
            db.collection("notices")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get().await()
                .toObjects(Notice::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun markNoticeAsSeen(noticeId: String, userId: String): Result<Unit> {
        return try {
            val noticeRef = db.collection("notices").document(noticeId)
            val notice = noticeRef.get().await().toObject(Notice::class.java)
            
            if (notice != null && !notice.seenBy.contains(userId)) {
                val updatedSeenBy = notice.seenBy + userId
                noticeRef.update("seenBy", updatedSeenBy).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addComment(noticeId: String, comment: Comment): Result<Unit> {
        return try {
            val noticeRef = db.collection("notices").document(noticeId)
            val notice = noticeRef.get().await().toObject(Notice::class.java)
            
            if (notice != null) {
                val updatedComments = notice.comments + comment
                noticeRef.update("comments", updatedComments).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getNoticeById(noticeId: String): Notice? {
        return try {
            db.collection("notices").document(noticeId).get().await().toObject(Notice::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun deleteNotice(noticeId: String): Result<Unit> {
        return try {
            val noticeRef = db.collection("notices").document(noticeId)
            val notice = noticeRef.get().await().toObject(Notice::class.java)
            // Delete from Cloudinary if publicId exists
            notice?.imagePublicId?.takeIf { it.isNotBlank() }?.let {
                CloudinaryConfig.deleteFromCloudinary(it, "image")
            }
            notice?.filePublicId?.takeIf { it.isNotBlank() }?.let { filePid ->
                val fileUrl = notice.fileUrl.lowercase()
                val isImage = fileUrl.endsWith(".jpg") || fileUrl.endsWith(".jpeg") || fileUrl.endsWith(".png") || fileUrl.endsWith(".gif") || fileUrl.endsWith(".bmp")
                val resourceType = if (isImage) "image" else "raw"
                CloudinaryConfig.deleteFromCloudinary(filePid, resourceType)
            }
            noticeRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun editNotice(noticeId: String, title: String, description: String, imageUrl: String, fileUrl: String): Result<Unit> {
        return try {
            val updates = mapOf(
                "title" to title,
                "description" to description,
                "imageUrl" to imageUrl,
                "fileUrl" to fileUrl
            )
            db.collection("notices").document(noticeId).update(updates).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
} 