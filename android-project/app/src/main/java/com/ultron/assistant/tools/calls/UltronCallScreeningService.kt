package com.ultron.assistant.tools.calls

import android.telecom.Call
import android.telecom.CallScreeningService

// Spam call blocker & AI gatekeeper (Feature #19).
class UltronCallScreeningService : CallScreeningService() {
    override fun onScreenCall(callDetails: Call.Details) {
        val isUnknown = callDetails.callerDisplayName.isNullOrBlank() &&
            callDetails.handle?.schemeSpecificPart?.length ?: 0 > 12
        val response = CallResponse.Builder()
            .setDisallowCall(false)
            .setRejectCall(false)
            .setSilenceCall(isUnknown)
            .setSkipCallLog(false)
            .setSkipNotification(false)
            .build()
        respondToCall(callDetails, response)
    }
}
