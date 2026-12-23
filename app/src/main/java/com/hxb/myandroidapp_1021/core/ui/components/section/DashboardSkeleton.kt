package com.hxb.myandroidapp_1021.core.ui.components.section

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@Composable
fun DashboardSkeleton() {
    val infiniteTransition = rememberInfiniteTransition(label = "dashboardSkeleton")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dashboardSkeletonAlpha"
    )
    val blockColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = pulseAlpha)
    val itemShape = RoundedCornerShape(4.dp)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(6) {
            DashboardSection { columns ->
                Box(Modifier.size(88.dp, 16.dp).background(blockColor, itemShape))
                Row(Modifier.fillMaxWidth()) {
                    repeat(columns) {
                        Column(
                            modifier = Modifier.weight(1f).heightIn(min = 84.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(Modifier.size(28.dp).background(blockColor, itemShape))
                            Spacer(Modifier.height(8.dp))
                            Box(Modifier.size(56.dp, 14.dp).background(blockColor, itemShape))
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardSkeletonPreview() {
    ToolSystemPdaProjectTheme {
        DashboardSkeleton()
    }
}
