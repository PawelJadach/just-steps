package com.paweljadach.juststeps

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.feature.ExperimentalFeatureAvailabilityApi
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate
import java.time.Period
import java.time.ZoneId

enum class HealthConnectAvailability {
    Available,
    UpdateRequired,
    Unavailable,
}

data class HealthConnectCapability(
    val availability: HealthConnectAvailability,
    val historyReadAvailable: Boolean,
)

class HealthConnectStepsReader(
    private val context: Context,
    private val clientProvider: () -> HealthConnectClient? = {
        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else {
            null
        }
    },
) : DailyStepsProvider {
    @OptIn(ExperimentalFeatureAvailabilityApi::class)
    fun capability(): HealthConnectCapability {
        val status = HealthConnectClient.getSdkStatus(context)
        val availability = when (status) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.Available
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED ->
                HealthConnectAvailability.UpdateRequired
            else -> HealthConnectAvailability.Unavailable
        }
        val client = if (availability == HealthConnectAvailability.Available) clientProvider() else null
        val historyReadAvailable = client?.features?.getFeatureStatus(
            HealthConnectFeatures.FEATURE_READ_HEALTH_DATA_HISTORY,
        ) == HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
        return HealthConnectCapability(
            availability = availability,
            historyReadAvailable = historyReadAvailable,
        )
    }

    fun clientOrNull(): HealthConnectClient? = clientProvider()

    fun requiredPermissions(includeHistory: Boolean): Set<String> = buildSet {
        add(HealthPermission.getReadPermission(StepsRecord::class))
        if (includeHistory) {
            add(HealthPermission.PERMISSION_READ_HEALTH_DATA_HISTORY)
        }
    }

    suspend fun hasReadStepsPermission(): Boolean {
        val client = clientOrNull() ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        return HealthPermission.getReadPermission(StepsRecord::class) in granted
    }

    suspend fun hasHistoryPermission(): Boolean {
        val client = clientOrNull() ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        return HealthPermission.PERMISSION_READ_HEALTH_DATA_HISTORY in granted
    }

    override suspend fun dailyTotals(
        fromInclusive: LocalDate,
        toExclusive: LocalDate,
    ): Map<LocalDate, Int> {
        if (!fromInclusive.isBefore(toExclusive)) return emptyMap()
        val client = clientOrNull() ?: return emptyMap()
        val zone = ZoneId.systemDefault()
        val start = fromInclusive.atStartOfDay(zone).toLocalDateTime()
        val end = toExclusive.atStartOfDay(zone).toLocalDateTime()
        val response = client.aggregateGroupByPeriod(
            AggregateGroupByPeriodRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(start, end),
                timeRangeSlicer = Period.ofDays(1),
            ),
        )
        val out = linkedMapOf<LocalDate, Int>()
        response.forEach { bucket ->
            val day = bucket.startTime.toLocalDate()
            val total = bucket.result[StepsRecord.COUNT_TOTAL] ?: 0L
            out[day] = total.toInt().coerceAtLeast(0)
        }
        return out
    }

    companion object {
        const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"

        fun playStoreIntent(): Intent =
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://details?id=$PROVIDER_PACKAGE"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        fun playStoreWebFallback(): Intent =
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$PROVIDER_PACKAGE"),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
    }
}
