package com.nammarailu.buddy.data.model

enum class CoachPosition { FRONT, MIDDLE, REAR }

data class CoachLayout(
    val layoutId: String,
    val generalPosition: CoachPosition,
    val ladiesPosition: CoachPosition,
    val handicappedPosition: CoachPosition,
    val luggagePosition: CoachPosition,
    val instructions: Map<String, String>
) {
    companion object {
        val STANDARD_LOCAL = CoachLayout(
            layoutId = "STANDARD_LOCAL",
            generalPosition = CoachPosition.FRONT,
            ladiesPosition = CoachPosition.MIDDLE,
            handicappedPosition = CoachPosition.MIDDLE,
            luggagePosition = CoachPosition.REAR,
            instructions = mapOf(
                "general" to "Walk to the FRONT (Engine Side) of the platform",
                "ladies" to "Wait at the MIDDLE of the platform",
                "handicapped" to "Wait at the MIDDLE of the platform (next to Ladies)",
                "luggage" to "Go to the REAR END of the platform"
            )
        )

        val STANDARD_EXPRESS = CoachLayout(
            layoutId = "STANDARD_EXPRESS",
            generalPosition = CoachPosition.FRONT,
            ladiesPosition = CoachPosition.MIDDLE,
            handicappedPosition = CoachPosition.MIDDLE,
            luggagePosition = CoachPosition.REAR,
            instructions = mapOf(
                "general" to "General coaches are near the FRONT and REAR of the train",
                "ladies" to "Ladies coach is in the MIDDLE of the train",
                "handicapped" to "Handicapped coach is adjacent to Ladies (MIDDLE)",
                "luggage" to "SLR/Luggage van is at the REAR END",
                "reserved" to "Reserved (Sleeper/AC) coaches are between General and Ladies. Check ticket for coach number."
            )
        )

        fun forLayoutId(id: String): CoachLayout = when (id) {
            STANDARD_EXPRESS.layoutId -> STANDARD_EXPRESS
            else -> STANDARD_LOCAL
        }
    }
}
