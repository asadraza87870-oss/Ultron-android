package com.ultron.assistant.live

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.util.concurrent.TimeUnit

interface GeminiLiveListener {
    fun onSetupComplete(latencyMs: Long)
    fun onAudioPcm24k(base64Pcm: String)
    fun onOutputTranscript(text: String)
    fun onInputTranscript(text: String)
    fun onInterrupted()
    fun onTurnComplete()
    fun onToolCalls(calls: List<ToolCallRequest>)
    fun onGoAway()
    fun onError(code: Int, message: String)
    fun onClosed(code: Int, reason: String)
}

data class ToolCallRequest(
    val id: String,
    val name: String,
    val args: JsonObject
)

class GeminiLiveClient(
    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()
) {
    private var webSocket: WebSocket? = null
    private var connectStartMs: Long = 0L

    fun connect(
        apiKey: String,
        modelId: String,
        voiceName: String,
        systemInstruction: String,
        functionDeclarations: JsonArray,
        listener: GeminiLiveListener
    ) {
        disconnect()
        connectStartMs = System.currentTimeMillis()
        val request = Request.Builder()
            .url("${GeminiLiveModels.WS_BASE_URL}?key=$apiKey")
            .build()

        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                val payload = GeminiLiveModels.buildSetupPayload(
                    modelId = modelId,
                    voiceName = voiceName,
                    systemInstruction = systemInstruction,
                    functionDeclarations = functionDeclarations
                )
                ws.send(payload)
            }

            // CRITICAL: Handle BOTH text and binary UTF-8 frames
            override fun onMessage(ws: WebSocket, text: String) {
                parseFrame(text, listener)
            }

            override fun onMessage(ws: WebSocket, bytes: ByteString) {
                parseFrame(bytes.utf8(), listener)
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                val httpCode = response?.code ?: -1
                val msg = when (httpCode) {
                    401 -> "error 401: invalid api key"
                    403 -> "error 403: api key denied"
                    else -> t.message ?: "websocket failure"
                }
                listener.onError(httpCode, msg)
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                ws.close(code, reason)
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                if (code == 1007 || code == 1008 || code == 4001) {
                    listener.onError(code, "error $code: ${reason.ifBlank { "invalid setup payload" }}")
                }
                listener.onClosed(code, reason)
            }
        })
    }

    fun sendAudioChunk(base64Pcm: String): Boolean {
        return webSocket?.send(GeminiLiveModels.buildAudioChunk(base64Pcm)) ?: false
    }

    fun sendImageFrame(base64Jpeg: String): Boolean {
        return webSocket?.send(GeminiLiveModels.buildImageFrame(base64Jpeg)) ?: false
    }

    fun sendTextTurn(text: String): Boolean {
        return webSocket?.send(GeminiLiveModels.buildTextTurn(text)) ?: false
    }

    fun sendToolResponse(callId: String, name: String, result: JsonObject): Boolean {
        return webSocket?.send(GeminiLiveModels.buildToolResponse(callId, name, result)) ?: false
    }

    fun disconnect() {
        runCatching { webSocket?.close(1000, "client_done") }
        webSocket = null
    }

    private fun parseFrame(raw: String, listener: GeminiLiveListener) {
        val json = runCatching { JsonParser.parseString(raw).asJsonObject }.getOrNull() ?: return

        if (json.has("setupComplete")) {
            val latency = (System.currentTimeMillis() - connectStartMs).coerceAtLeast(1L)
            listener.onSetupComplete(latency)
            return
        }

        if (json.has("goAway")) {
            listener.onGoAway()
            return
        }

        json.getAsJsonObject("toolCall")?.getAsJsonArray("functionCalls")?.let { arr ->
            val calls = arr.mapNotNull { el ->
                val obj = el.asJsonObject
                val name = obj.get("name")?.asString ?: return@mapNotNull null
                val id = obj.get("id")?.asString ?: name
                val args = obj.getAsJsonObject("args") ?: JsonObject()
                ToolCallRequest(id = id, name = name, args = args)
            }
            if (calls.isNotEmpty()) listener.onToolCalls(calls)
        }

        val serverContent = json.getAsJsonObject("serverContent") ?: return
        if (serverContent.get("interrupted")?.asBoolean == true) {
            listener.onInterrupted()
        }

        serverContent.getAsJsonObject("inputTranscription")
            ?.get("text")?.asString
            ?.takeIf { it.isNotBlank() }
            ?.let { listener.onInputTranscript(it) }

        serverContent.getAsJsonObject("outputTranscription")
            ?.get("text")?.asString
            ?.takeIf { it.isNotBlank() }
            ?.let { listener.onOutputTranscript(it) }

        serverContent.getAsJsonObject("modelTurn")
            ?.getAsJsonArray("parts")
            ?.forEach { partEl ->
                val part = partEl.asJsonObject
                val inlineData = part.getAsJsonObject("inlineData")
                val mime = inlineData?.get("mimeType")?.asString ?: ""
                if (mime.startsWith("audio/pcm")) {
                    inlineData?.get("data")?.asString?.let { listener.onAudioPcm24k(it) }
                }
            }

        if (serverContent.get("turnComplete")?.asBoolean == true) {
            listener.onTurnComplete()
        }
    }
}
