package com.yolo.evproject.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri

@Composable
fun EmergencyScreen(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = {
            Text("Appel d'urgence")
        },
        text = {
            Text("Voulez-vous lancer un appel d'urgence au 1111 ?")
        },
        confirmButton = {
            TextButton(onClick = {
                val intent = Intent(Intent.ACTION_CALL).apply {
                    data = "tel:1111".toUri()
                }
                try {
                    context.startActivity(intent)
                } catch (e: SecurityException) {
                    Toast.makeText(context, "Permission CALL_PHONE manquante", Toast.LENGTH_LONG).show()
                }
                onDismiss()
            }) {
                Text("Confirmer")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Annuler")
            }
        }
    )
}
