package com.hxb.myandroidapp_1021.core.ui.components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme
import kotlin.math.roundToInt

private val powerLevels = (1..33).toList()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RfidPowerSelector(power: Int, onPowerChange: (Int) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("发射功率", Modifier.weight(1f))
        DropdownSelection(
            options = powerLevels,
            selected = power,
            onSelect = { it?.let(onPowerChange) },
            modifier = Modifier.weight(1f),
            label = { "$it dBm" },
            allLabel = null
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("低", fontSize = 12.sp)
        Slider(
            value = power.toFloat(),
            onValueChange = { onPowerChange(it.roundToInt()) },
            valueRange = powerLevels.first().toFloat()..powerLevels.last().toFloat(),
            steps = powerLevels.size - 2,
            thumb = {},
            track = { state ->
                val colors = SliderDefaults.colors()
                // 按当前功率占最大功率的比例填充，让最低档 1 dBm 也显示一段蓝色
                val fraction = state.value / state.valueRange.endInclusive
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(colors.inactiveTrackColor)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(fraction)
                            .height(16.dp)
                            .background(colors.activeTrackColor)
                    )
                }
            },
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp)
        )
        Text("高", fontSize = 12.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun RfidPowerSelectorPreview() {
    ToolSystemPdaProjectTheme {
        Column {
            RfidPowerSelector(22) {}
        }
    }
}
