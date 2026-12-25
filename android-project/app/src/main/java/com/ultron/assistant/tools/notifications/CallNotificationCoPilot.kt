package com.ultron.assistant.tools.notifications

class CallNotificationCoPilot {
    fun summarizeRecentMessages(limit: Int = 5): String {
        val list = UltronNotificationListenerService.recent.value.take(limit)
        if (list.isEmpty()) return "No unread notifications captured yet."
        return list.joinToString(" | ") { "${it.title}: ${it.body.take(80)}" }
    }

    fun getDeliveryOrderUpdates(): String {
        val deliveryPkgs = listOf("zomato", "swiggy", "amazon", "flipkart", "blinkit", "zepto")
        val hits = UltronNotificationListenerService.recent.value.filter { n ->
            deliveryPkgs.any { n.packageName.lowercase().contains(it) || n.title.lowercase().contains(it) }
        }
        return if (hits.isEmpty()) "No live food or package delivery alerts right now."
        else hits.take(3).joinToString(" | ") { "${it.title}: ${it.body}" }
    }

    fun parseBillDueDates(): List<String> {
        val billRegex = Regex("""(due|bill|recharge|electricity|emi|last date)""", RegexOption.IGNORE_CASE)
        return UltronNotificationListenerService.recent.value
            .filter { billRegex.containsMatchIn("${it.title} ${it.body}") }
            .map { "${it.title}: ${it.body}" }
    }
}
