package com.ultron.assistant.live

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.ultron.assistant.audio.AudioConfig

object GeminiLiveModels {
    const val DEFAULT_MODEL = "models/gemini-3.1-flash-live-preview"
    const val WS_BASE_URL =
        "wss://generativelanguage.googleapis.com/ws/google.ai.generativelanguage.v1beta.GenerativeService.BidiGenerateContent"

    fun buildSetupPayload(
        modelId: String,
        voiceName: String,
        systemInstruction: String,
        functionDeclarations: JsonArray
    ): String {
        val root = JsonObject()
        val setup = JsonObject()
        setup.addProperty("model", modelId.ifBlank { DEFAULT_MODEL })

        val generationConfig = JsonObject()
        generationConfig.add("responseModalities", JsonArray().apply { add("AUDIO") })

        val speechConfig = JsonObject()
        val voiceConfig = JsonObject()
        val prebuilt = JsonObject()
        prebuilt.addProperty("voiceName", voiceName.ifBlank { "Zephyr" })
        voiceConfig.add("prebuiltVoiceConfig", prebuilt)
        speechConfig.add("voiceConfig", voiceConfig)
        generationConfig.add("speechConfig", speechConfig)
        setup.add("generationConfig", generationConfig)

        val sysInst = JsonObject()
        val parts = JsonArray()
        parts.add(JsonObject().apply { addProperty("text", systemInstruction) })
        sysInst.add("parts", parts)
        setup.add("systemInstruction", sysInst)

        val realtimeInputConfig = JsonObject()
        val aad = JsonObject()
        aad.addProperty("disabled", false)
        aad.addProperty("silenceDurationMs", 500)
        realtimeInputConfig.add("automaticActivityDetection", aad)
        setup.add("realtimeInputConfig", realtimeInputConfig)

        setup.add("inputAudioTranscription", JsonObject())

        if (functionDeclarations.size() > 0) {
            val tools = JsonArray()
            tools.add(JsonObject().apply { add("functionDeclarations", functionDeclarations) })
            setup.add("tools", tools)
        }

        root.add("setup", setup)
        return root.toString()
    }

    fun buildAudioChunk(base64Pcm16k: String): String {
        val root = JsonObject()
        val realtimeInput = JsonObject()
        val mediaChunks = JsonArray()
        val chunk = JsonObject().apply {
            addProperty("mimeType", "audio/pcm;rate=${AudioConfig.INPUT_SAMPLE_RATE}")
            addProperty("data", base64Pcm16k)
        }
        mediaChunks.add(chunk)
        realtimeInput.add("mediaChunks", mediaChunks)
        root.add("realtimeInput", realtimeInput)
        return root.toString()
    }

    fun buildImageFrame(base64Jpeg: String): String {
        val root = JsonObject()
        val realtimeInput = JsonObject()
        val mediaChunks = JsonArray()
        val chunk = JsonObject().apply {
            addProperty("mimeType", "image/jpeg")
            addProperty("data", base64Jpeg)
        }
        mediaChunks.add(chunk)
        realtimeInput.add("mediaChunks", mediaChunks)
        root.add("realtimeInput", realtimeInput)
        return root.toString()
    }

    fun buildTextTurn(text: String): String {
        val root = JsonObject()
        val clientContent = JsonObject()
        val turns = JsonArray()
        val turn = JsonObject().apply {
            addProperty("role", "user")
            add("parts", JsonArray().apply {
                add(JsonObject().apply { addProperty("text", text) })
            })
        }
        turns.add(turn)
        clientContent.add("turns", turns)
        clientContent.addProperty("turnComplete", true)
        root.add("clientContent", clientContent)
        return root.toString()
    }

    fun buildToolResponse(callId: String, toolName: String, resultJson: JsonElement): String {
        val root = JsonObject()
        val toolResponse = JsonObject()
        val functionResponses = JsonArray()
        val resp = JsonObject().apply {
            addProperty("id", callId)
            addProperty("name", toolName)
            add("response", JsonObject().apply { add("result", resultJson) })
        }
        functionResponses.add(resp)
        toolResponse.add("functionResponses", functionResponses)
        root.add("toolResponse", toolResponse)
        return root.toString()
    }
}
