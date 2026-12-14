package com.inhartxu.dpe.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val boldPart = Regex("\\*\\*(.+?)\\*\\*")
private val bulletLine = Regex("^\\s*[*-]\\s+(.*)$")
private val headingLine = Regex("^\\s*#{1,6}\\s*(.*)$")
private val rule = Regex("^\\s*-{3,}\\s*$")

// Muestra el texto de Gemini con formato sencillo: títulos (#), negritas (**), listas y líneas (---).
// Todo en letra grande y con espacio, para que se lea sin agobio.
@Composable
fun SimpleMarkdown(text: String, modifier: Modifier = Modifier, textColor: Color = Color.Unspecified) {
    val bodyStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 20.sp, lineHeight = 30.sp, color = textColor)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        text.lines().forEach { raw ->
            val line = raw.trimEnd()
            val heading = headingLine.find(line)
            val bullet = bulletLine.find(line)
            when {
                line.isBlank() -> Spacer(Modifier.height(4.dp))
                rule.matches(line) -> HorizontalDivider(Modifier.padding(vertical = 8.dp))
                heading != null -> Text(
                    inlineBold(heading.groupValues[1]),
                    style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp, fontWeight = FontWeight.Bold, color = textColor),
                    modifier = Modifier.padding(top = 8.dp),
                )
                bullet != null -> Row {
                    Text("•  ", style = bodyStyle)
                    Text(inlineBold(bullet.groupValues[1]), style = bodyStyle, modifier = Modifier.weight(1f))
                }
                else -> Text(inlineBold(line), style = bodyStyle)
            }
        }
    }
}

// Convierte **texto** en negrita y quita los asteriscos que queden: nunca se muestran.
private fun inlineBold(raw: String) = buildAnnotatedString {
    var last = 0
    for (m in boldPart.findAll(raw)) {
        append(raw.substring(last, m.range.first).replace("*", ""))
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(m.groupValues[1].replace("*", "")) }
        last = m.range.last + 1
    }
    append(raw.substring(last).replace("*", ""))
}
