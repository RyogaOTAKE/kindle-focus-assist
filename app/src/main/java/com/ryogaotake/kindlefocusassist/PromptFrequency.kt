package com.ryogaotake.kindlefocusassist

enum class PromptFrequency {
    EVERY_TIME,
    ONCE_PER_SESSION,
    INTERVAL_10,
    INTERVAL_30,
    INTERVAL_60;

    companion object {
        fun fromString(value: String?): PromptFrequency {
            return values().firstOrNull { it.name == value } ?: EVERY_TIME
        }
    }

    fun intervalMillis(): Long? {
        return when (this) {
            EVERY_TIME -> null
            ONCE_PER_SESSION -> null
            INTERVAL_10 -> 10 * 60 * 1000L
            INTERVAL_30 -> 30 * 60 * 1000L
            INTERVAL_60 -> 60 * 60 * 1000L
        }
    }
}
