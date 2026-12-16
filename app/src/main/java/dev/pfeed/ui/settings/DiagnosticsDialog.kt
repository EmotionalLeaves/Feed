package dev.pfeed.ui.settings

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.pfeed.CrashLog
import dev.pfeed.ui.common.SecureDialog

/**
 * Settings → Help → Diagnostics: the last crash and recent problems, ready to copy or share into a
 * bug report. Nothing in it names what was being viewed.
 */
@Composable
fun DiagnosticsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var report by remember { mutableStateOf(CrashLog.report(context)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        properties = SecureDialog,
        title = { Text("Diagnostics") },
        text = {
            Column {
                Text(
                    "Device, the last crash and recent problems. Sites are named, nothing you watched is.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Column(
                    Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState()),
                ) {
                    Text(report, fontFamily = FontFamily.Monospace, fontSize = 11.sp, lineHeight = 15.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { dev.pfeed.ui.common.copySensitive(context, "Feed diagnostics", report) }) { Text("Copy") }
        },
        dismissButton = {
            Column {
                TextButton(onClick = {
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, report)
                    runCatching { context.startActivity(Intent.createChooser(send, "Share diagnostics").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }) { Text("Share") }
                TextButton(onClick = { CrashLog.clear(context); report = CrashLog.report(context) }) { Text("Clear") }
            }
        },
    )
}
