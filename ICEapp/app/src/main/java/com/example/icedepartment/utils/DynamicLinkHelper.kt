package com.example.icedepartment.utils

import android.content.Context
import android.widget.Toast
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.dynamiclinks.DynamicLink
import kotlinx.coroutines.tasks.await

class DynamicLinkHelper {
    companion object {
        private const val DOMAIN_URI_PREFIX = "https://icedepartment.page.link"

        suspend fun createNoticeLink(noticeId: String, noticeTitle: String): String {
            return try {
                val shortDynamicLink = FirebaseDynamicLinks.getInstance().createDynamicLink()
                    .setLink(android.net.Uri.parse("https://icedepartment.com/notice/$noticeId"))
                    .setDomainUriPrefix(DOMAIN_URI_PREFIX)
                    .setAndroidParameters(
                        DynamicLink.AndroidParameters.Builder("com.example.icedepartment")
                            .setMinimumVersion(1)
                            .build()
                    )
                    .setSocialMetaTagParameters(
                        DynamicLink.SocialMetaTagParameters.Builder()
                            .setTitle(noticeTitle)
                            .setDescription("ICE Department Notice")
                            .build()
                    )
                    .buildShortDynamicLink()
                    .await()
                shortDynamicLink.shortLink?.toString() ?: "https://icedepartment.com/notice/$noticeId"
            } catch (e: Exception) {
                // Fallback to simple link if dynamic link creation fails
                "https://icedepartment.com/notice/$noticeId"
            }
        }

        suspend fun shareNotice(context: Context, noticeId: String, noticeTitle: String, noticeDescription: String) {
            try {
                // Create dynamic link
                val dynamicLink = createNoticeLink(noticeId, noticeTitle)
                // Only copy link to clipboard, do not show share intent
                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("Notice Link", dynamicLink)
                clipboardManager.setPrimaryClip(clip)
                Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                // Fallback to simple link if dynamic link creation fails
                val fallbackLink = "https://icedepartment.com/notice/$noticeId"
                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("Notice Link", fallbackLink)
                clipboardManager.setPrimaryClip(clip)
                Toast.makeText(context, "Link copied to clipboard", Toast.LENGTH_SHORT).show()
            }
        }
    }
} 