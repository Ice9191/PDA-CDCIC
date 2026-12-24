package com.hxb.myandroidapp_1021.core.ui.components.button

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hxb.myandroidapp_1021.core.ui.theme.ToolSystemPdaProjectTheme

@SuppressLint("ModifierParameter")
@Composable
fun BottomButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 16.dp,
    outlined: Boolean = false
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surface) {
        Button(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = horizontalPadding, vertical = 12.dp)
                .height(44.dp),
            shape = RoundedCornerShape(4.dp),
            border = if (outlined) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
            colors = if (outlined) {
                ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            }
        ) {
            Text(text)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BottomButtonPreview() {
    ToolSystemPdaProjectTheme {
        BottomButton(text = "确认提交", onClick = {})
    }
}
