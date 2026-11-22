package com.example.starjar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.starjar.R
import com.example.starjar.data.Goal
import com.example.starjar.data.GoalProgress
import com.example.starjar.data.GoalStatus

private val GoalGreen = Color(0xFF2E9E4F)

@Composable
fun Goal.localTitle(): String {
    val isArabic = LocalConfiguration.current.locales[0].language == "ar"
    return if (isArabic && titleAr.isNotBlank()) titleAr else titleEn.ifBlank { titleAr }
}

/** Shared by the child's "My Day" screen and the parent's Goals screen. */
@Composable
fun GoalCard(
    item: GoalProgress,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val goal = item.goal
    val done = goal.status == GoalStatus.COMPLETED
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (done) Color(0xFFE3F5DC) else Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ActionPicture(goal.iconKey, boxSize = 64.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(goal.localTitle(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Palette.Ink)
            if (done) {
                Text(stringResource(R.string.goal_reached), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoalGreen)
            } else {
                LinearProgressIndicator(
                    progress = { item.fraction },
                    modifier = Modifier.fillMaxWidth().height(14.dp).clip(RoundedCornerShape(7.dp)),
                    color = Palette.Gold,
                    trackColor = Palette.Track
                )
                Text(
                    stringResource(R.string.goal_progress, item.shown, goal.targetCount),
                    fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Palette.InkSoft
                )
            }
            PriceRow(goal.rewardStars)
        }
        if (done) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = stringResource(R.string.goal_reached),
                tint = GoalGreen,
                modifier = Modifier.size(44.dp)
            )
        } else {
            trailing?.invoke()
        }
    }
}
