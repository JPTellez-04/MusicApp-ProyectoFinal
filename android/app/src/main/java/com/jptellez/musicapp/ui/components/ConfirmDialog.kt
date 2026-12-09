package com.jptellez.musicapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.jptellez.musicapp.ui.theme.MusicAppTheme

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "Confirmar",
    dismissText: String = "Cancelar",
    isDestructive: Boolean = false
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) {
                Text(text = confirmText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = dismissText)
            }
        }
    )
}

@Preview(showBackground = true, showSystemUi = true, name = "ConfirmDialog - Cerrar sesión" )
@Composable
private fun ConfirmDialogPreview() {
    MusicAppTheme {
        Box(modifier = Modifier.fillMaxSize())
        ConfirmDialog(
            title = "Cerrar sesión",
            message = "¿Seguro que quieres salir de tu cuenta?",
            confirmText = "Salir",
            isDestructive = true,
            onConfirm = {},
            onDismiss = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "ConfirmDialog - Cerrar sesión" )
@Composable
private fun ConfirmDialogDarkPreview() {
    MusicAppTheme(darkTheme = true) {
        Box(modifier = Modifier.fillMaxSize())
        ConfirmDialog(
            title = "Cerrar sesión",
            message = "¿Seguro que quieres salir de tu cuenta?",
            confirmText = "Salir",
            isDestructive = true,
            onConfirm = {},
            onDismiss = {}
        )
    }
}