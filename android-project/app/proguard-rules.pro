# Keep Gemini Live models & Gson reflection fields
-keep class com.ultron.assistant.live.** { *; }
-keep class com.ultron.assistant.data.** { *; }
-keepattributes Signature, *Annotation*
-dontwarn okhttp3.**
-dontwarn okio.**
