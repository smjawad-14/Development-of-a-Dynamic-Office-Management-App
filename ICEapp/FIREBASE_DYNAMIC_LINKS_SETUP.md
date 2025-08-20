# Firebase Dynamic Links Setup

এই guide এ Firebase Dynamic Links setup করার জন্য step-by-step instructions দেওয়া হয়েছে।

## 1. Firebase Console এ Dynamic Links Setup

### Step 1: Firebase Project এ যান
1. [Firebase Console](https://console.firebase.google.com/) এ যান
2. আপনার project select করুন
3. Left sidebar এ "Engage" section এ "Dynamic Links" এ click করুন

### Step 2: Dynamic Links Domain Setup
1. "Get Started" button এ click করুন
2. একটি domain name দিন (যেমন: `icedepartment.page.link`)
3. "Continue" এ click করুন
4. Domain verification complete করুন

## 2. Android App Configuration

### Step 1: google-services.json Update
Firebase Console থেকে latest `google-services.json` file download করুন এবং `app/` folder এ replace করুন।

### Step 2: AndroidManifest.xml Configuration
আমরা ইতিমধ্যে AndroidManifest.xml এ dynamic links handling add করেছি:

```xml
<intent-filter android:autoVerify="true">
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="https" android:host="icedepartment.page.link" />
</intent-filter>
```

### Step 3: Build.gradle Dependencies
আমরা ইতিমধ্যে Firebase Dynamic Links dependency add করেছি:

```kotlin
implementation("com.google.firebase:firebase-dynamic-links-ktx:21.2.0")
```

## 3. Code Implementation

### DynamicLinkHelper Class
আমরা `DynamicLinkHelper` class create করেছি যা dynamic links create করে:

```kotlin
suspend fun createNoticeLink(noticeId: String, noticeTitle: String): String {
    val dynamicLink = FirebaseDynamicLinks.getInstance().createDynamicLink()
        .setLink(android.net.Uri.parse("https://icedepartment.com/notice/$noticeId"))
        .setDomainUriPrefix("https://icedepartment.page.link")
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
        .buildDynamicLink()
    
    return dynamicLink.uri.toString()
}
```

### MainActivity এ Deep Link Handling
আমরা MainActivity তে dynamic links handle করার code add করেছি:

```kotlin
private fun handleDynamicLinks() {
    FirebaseDynamicLinks.getInstance().getDynamicLink(intent)
        .addOnSuccessListener { pendingDynamicLinkData ->
            pendingDynamicLinkData?.link?.let { link ->
                val noticeId = link.lastPathSegment
                // Handle the notice ID here
            }
        }
}
```

## 4. How It Works

### Link Creation
1. User share button এ click করলে
2. `DynamicLinkHelper.createNoticeLink()` call হয়
3. Firebase Dynamic Link create হয়
4. Link share হয় এবং clipboard এ copy হয়

### Link Handling
1. User dynamic link এ click করলে
2. যদি app installed থাকে → সরাসরি app open হবে
3. যদি app installed না থাকে → Play Store এ নিয়ে যাবে
4. App install করার পর automatically open হবে

### Deep Linking
Dynamic link এ click করলে app এর specific notice page এ navigate করা যায়।

## 5. Testing

### Test Dynamic Links
1. App build করুন
2. Share button এ click করুন
3. Created link test করুন
4. Different devices এ test করুন

### Firebase Console Testing
Firebase Console এ "Dynamic Links" section এ test links create করতে পারেন।

## 6. Troubleshooting

### Common Issues
1. **Link not working**: Domain verification check করুন
2. **App not opening**: Package name check করুন
3. **Deep link not working**: Intent filter check করুন

### Debug Logs
Logcat এ "DynamicLink" tag দিয়ে logs দেখতে পারেন।

## 7. Production Setup

### Domain Verification
Production এ যাওয়ার আগে domain verification complete করুন।

### Analytics
Firebase Console এ Dynamic Links analytics enable করুন।

### Security
Dynamic links এ security rules add করুন।

## 8. Features

✅ **Dynamic Link Creation**: Notice এর জন্য unique dynamic links
✅ **Deep Linking**: App এ specific notice page এ navigate
✅ **Fallback**: App না থাকলে Play Store এ redirect
✅ **Social Sharing**: Notice content সহ link share
✅ **Clipboard Copy**: Link automatically copy হয়
✅ **Error Handling**: Fallback mechanism

এই setup এর মাধ্যমে users notice share করতে পারবে এবং dynamic links এর মাধ্যমে app experience enhance হবে। 