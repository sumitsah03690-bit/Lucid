package com.sumitsah03690.lucid

import io.sentry.EventProcessor
import io.sentry.Hint
import io.sentry.Sentry
import io.sentry.SentryEvent
import io.sentry.SentryLevel

/**
 * Sends [LucidReports] to Sentry, for the platform to call once Sentry runs: only then is the SDK there, and
 * only then has the user agreed to reports. They are warnings, told apart by the `lucid.area` tag; the text
 * of every error in the chain goes through [scrubReportText] first.
 */
fun sendLucidReportsToSentry() {
    LucidReports.sink = { error, area ->
        if (Sentry.isEnabled()) {
            Sentry.withScope { scope ->
                scope.level = SentryLevel.WARNING
                scope.setTag("lucid.area", area)
                scope.setTag("lucid.handled", "true")
                scope.addEventProcessor(
                    object : EventProcessor {
                        override fun process(
                            event: SentryEvent,
                            hint: Hint,
                        ): SentryEvent {
                            event.exceptions?.forEach { exception -> exception.value = exception.value?.let(::scrubReportText) }
                            return event
                        }
                    },
                )
                Sentry.captureException(error)
            }
        }
    }
}

/** When Sentry is switched off. */
fun stopLucidReports() {
    LucidReports.sink = null
}
