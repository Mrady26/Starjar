package com.example.starjar.data

data class GoalProgress(val goal: Goal, val current: Int) {
    val shown: Int get() = current.coerceAtMost(goal.targetCount)
    val fraction: Float get() = if (goal.targetCount <= 0) 1f else shown.toFloat() / goal.targetCount
}

/** Progress for each goal, given every approved completion. */
fun goalProgress(goals: List<Goal>, approved: List<ActionCompletion>): List<GoalProgress> =
    goals.map { g ->
        val current =
            if (g.actionId == null) g.manualProgress
            else approved.count { it.actionId == g.actionId && it.day >= g.startDay }
        GoalProgress(g, current)
    }
