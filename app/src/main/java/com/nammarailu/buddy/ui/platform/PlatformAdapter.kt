package com.nammarailu.buddy.ui.platform

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammarailu.buddy.data.model.CrowdLevel
import com.nammarailu.buddy.data.model.CrowdReport
import com.nammarailu.buddy.data.model.PlatformInfo
import com.nammarailu.buddy.data.model.PlatformPing
import com.nammarailu.buddy.databinding.ItemPlatformInfoBinding

/**
 * One row on the Platform Board:
 *  - static info from /platform_info
 *  - optional live aggregates from /crowd_reports and /platform_pings
 *  - per-device "I already submitted" flags from SubmissionPrefs (suppress spam).
 */
data class PlatformCard(
    val info: PlatformInfo,
    val crowd: CrowdReport?,
    val ping: PlatformPing?,
    val alreadyPinged: Boolean = false,
    val myCrowdLevel: CrowdLevel? = null
)

class PlatformAdapter(
    private val onReport: (trainNumber: String, level: CrowdLevel) -> Unit,
    private val onConfirmPlatform: (trainNumber: String, platformNumber: Int) -> Unit
) : ListAdapter<PlatformCard, PlatformAdapter.VH>(DIFF) {

    companion object {
        private val GREEN = Color.parseColor("#2E7D32")
        private val YELLOW = Color.parseColor("#F9A825")
        private val RED = Color.parseColor("#C62828")

        val DIFF = object : DiffUtil.ItemCallback<PlatformCard>() {
            override fun areItemsTheSame(a: PlatformCard, b: PlatformCard) =
                a.info.trainNumber == b.info.trainNumber
            override fun areContentsTheSame(a: PlatformCard, b: PlatformCard) = a == b
        }

        /** Map a density score (0..1) to (emoji label, color). */
        internal fun scoreToBand(score: Double): Pair<String, Int> = when {
            score < 0.35 -> "🟢 Light" to GREEN
            score < 0.65 -> "🟡 Moderate" to YELLOW
            else -> "🔴 Heavy" to RED
        }

        /** Static fallback rendering from PlatformInfo.crowd_level. */
        internal fun staticBand(raw: String): Pair<String, Int> = when (raw.uppercase()) {
            "LIGHT" -> "🟢 Light" to GREEN
            "MODERATE" -> "🟡 Moderate" to YELLOW
            "HEAVY" -> "🔴 Heavy" to RED
            else -> "⚪ Unknown" to Color.GRAY
        }

        /** Human-friendly relative time, e.g. "just now", "5m ago", "2h ago", "3d ago". */
        internal fun humanizeAgo(epochMillis: Long): String {
            val deltaSec = (System.currentTimeMillis() - epochMillis) / 1000
            return when {
                deltaSec < 0 -> "just now"
                deltaSec < 60 -> "just now"
                deltaSec < 3600 -> "${deltaSec / 60}m ago"
                deltaSec < 86_400 -> "${deltaSec / 3600}h ago"
                else -> "${deltaSec / 86_400}d ago"
            }
        }
    }

    class VH(val b: ItemPlatformInfoBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemPlatformInfoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(h: VH, position: Int) {
        val card = getItem(position)
        val p = card.info
        h.b.tvTrain.text = "🚂 ${p.trainName} (${p.trainNumber})"
        h.b.tvRoute.text = "${p.source} → ${p.destination}"
        h.b.tvTimes.text = "⏰ Sched ${p.scheduledArrival} • Expected ${p.expectedArrival}"

        // Live ping data overrides the static platform line when available.
        val displayPlatform = card.ping?.takeIf { it.pingCount > 0 }?.platformNumber ?: p.platformNumber
        val displayConfirmations = card.ping?.pingCount?.takeIf { it > 0 } ?: p.platformConfirmations
        h.b.tvPlatform.text = "🚉 Platform $displayPlatform  ($displayConfirmations confirmations)"

        if (card.ping != null && card.ping.pingCount > 0 && card.ping.lastPinged > 0L) {
            h.b.tvPingMeta.visibility = View.VISIBLE
            h.b.tvPingMeta.text = "Last confirmed ${humanizeAgo(card.ping.lastPinged)}"
        } else {
            h.b.tvPingMeta.visibility = View.GONE
        }
        if (card.alreadyPinged) {
            h.b.btnConfirmPlatform.isEnabled = false
            h.b.btnConfirmPlatform.text = "✔ Platform Confirmed"
            h.b.btnConfirmPlatform.setOnClickListener(null)
        } else {
            h.b.btnConfirmPlatform.isEnabled = true
            h.b.btnConfirmPlatform.text = "✅ Confirm Platform"
            h.b.btnConfirmPlatform.setOnClickListener {
                onConfirmPlatform(p.trainNumber, displayPlatform)
            }
        }

        h.b.tvCoaches.text = buildString {
            append("📍 Coach positions:\n")
            append("  • General: ${p.generalCoachPosition}\n")
            append("  • Ladies: ${p.ladiesCoachPosition}\n")
            append("  • Handicapped: ${p.handicappedCoachPosition}\n")
            append("  • Luggage: ${p.luggagePosition}")
        }

        // Aggregated crowd from /crowd_reports overrides the static field when available.
        val (label, color) = if (card.crowd != null && card.crowd.reportCount > 0) {
            scoreToBand(card.crowd.densityScore)
        } else {
            staticBand(p.crowdLevel)
        }
        h.b.tvCrowd.text = "👥 Crowd: $label"
        h.b.tvCrowd.setTextColor(color)

        if (card.crowd != null && card.crowd.reportCount > 0) {
            h.b.tvCrowdMeta.visibility = View.VISIBLE
            h.b.tvCrowdMeta.text = "Based on ${card.crowd.reportCount} live report(s) " +
                "• score ${"%.2f".format(card.crowd.densityScore)}"
        } else {
            h.b.tvCrowdMeta.visibility = View.GONE
        }

        val myLevel = card.myCrowdLevel
        if (myLevel != null) {
            h.b.btnReportLight.isEnabled = false
            h.b.btnReportModerate.isEnabled = false
            h.b.btnReportHeavy.isEnabled = false
            h.b.btnReportLight.setOnClickListener(null)
            h.b.btnReportModerate.setOnClickListener(null)
            h.b.btnReportHeavy.setOnClickListener(null)
            val myLabel = when (myLevel) {
                CrowdLevel.LIGHT -> "🟢 Light"
                CrowdLevel.MODERATE -> "🟡 Moderate"
                CrowdLevel.HEAVY -> "🔴 Heavy"
            }
            val existing = if (h.b.tvCrowdMeta.visibility == View.VISIBLE) h.b.tvCrowdMeta.text else ""
            h.b.tvCrowdMeta.visibility = View.VISIBLE
            h.b.tvCrowdMeta.text = if (existing.isNullOrBlank())
                "Your report: $myLabel"
            else
                "$existing\nYour report: $myLabel"
        } else {
            h.b.btnReportLight.isEnabled = true
            h.b.btnReportModerate.isEnabled = true
            h.b.btnReportHeavy.isEnabled = true
            h.b.btnReportLight.setOnClickListener { onReport(p.trainNumber, CrowdLevel.LIGHT) }
            h.b.btnReportModerate.setOnClickListener { onReport(p.trainNumber, CrowdLevel.MODERATE) }
            h.b.btnReportHeavy.setOnClickListener { onReport(p.trainNumber, CrowdLevel.HEAVY) }
        }
    }
}
