package com.jptellez.musicapp.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jptellez.musicapp.ui.components.AppScaffold
import com.jptellez.musicapp.ui.components.BottomNavTab
import com.jptellez.musicapp.ui.components.ErrorView
import com.jptellez.musicapp.ui.components.LoadingView
import com.jptellez.musicapp.ui.theme.MusicAppTheme

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onTabSelected: (BottomNavTab) -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLoggedOut()
        }
    }

    ProfileContent(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onRefresh = viewModel::loadProfile,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onSaveClick = viewModel::saveProfile,
        onLogoutConfirm = viewModel::logout,
        modifier = modifier
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onTabSelected: (BottomNavTab) -> Unit,
    onRefresh: () -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onLogoutConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(text = "Cerrar sesión") },
            text = {
                Text(text = "¿Seguro que deseas cerrar sesión en esta cuenta?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutConfirm()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(text = "Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(text = "Cancelar")
                }
            }
        )
    }

    AppScaffold(
        modifier = modifier,
        title = "Perfil",
        selectedTab = BottomNavTab.PROFILE,
        onTabSelected = onTabSelected,
        showBottomBar = true,
        topBarActions = {
            IconButton(
                onClick = onRefresh,
                enabled = !uiState.isLoading && !uiState.isSaving && !uiState.isLoggingOut
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Actualizar perfil"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading && !uiState.hasLoaded -> {
                    LoadingView(modifier = Modifier.fillMaxSize())
                }

                uiState.loadError != null && !uiState.hasLoaded -> {
                    ErrorView(
                        message = uiState.loadError,
                        onRetry = onRefresh,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Encabezado del perfil
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    modifier = Modifier.size(72.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = uiState.initials,
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = uiState.savedName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = uiState.savedEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Formulario de edición
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Editar información",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                OutlinedTextField(
                                    value = uiState.nameInput,
                                    onValueChange = onNameChange,
                                    label = { Text("Nombre") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null
                                        )
                                    },
                                    singleLine = true,
                                    enabled = !uiState.isSaving && !uiState.isLoggingOut,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = uiState.emailInput,
                                    onValueChange = onEmailChange,
                                    label = { Text("Correo electrónico") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Email,
                                            contentDescription = null
                                        )
                                    },
                                    singleLine = true,
                                    enabled = !uiState.isSaving && !uiState.isLoggingOut,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Email,
                                        imeAction = ImeAction.Done
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (uiState.actionError != null) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Text(
                                            text = uiState.actionError,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }

                                if (uiState.successMessage != null) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = uiState.successMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = onSaveClick,
                                    enabled = uiState.hasChanges && !uiState.isSaving && !uiState.isLoggingOut,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (uiState.isSaving) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Guardando...")
                                    } else {
                                        Text(text = "Guardar cambios")
                                    }
                                }
                            }
                        }

                        // Cerrar sesión
                        OutlinedButton(
                            onClick = { showLogoutDialog = true },
                            enabled = !uiState.isSaving && !uiState.isLoggingOut,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uiState.isLoggingOut) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Cerrando sesión...")
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Cerrar sesión")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Profile - Claro")
@Composable
private fun ProfileScreenPreview() {
    MusicAppTheme {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                hasLoaded = true,
                savedName = "Miguel Ángel",
                savedEmail = "miguel@musicapp.com",
                nameInput = "Miguel Ángel",
                emailInput = "miguel@musicapp.com"
            ),
            onTabSelected = {},
            onRefresh = {},
            onNameChange = {},
            onEmailChange = {},
            onSaveClick = {},
            onLogoutConfirm = {}
        )
    }
}

@Preview(showBackground = true, name = "Profile - Oscuro")
@Composable
private fun ProfileScreenDarkPreview() {
    MusicAppTheme(darkTheme = true) {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                hasLoaded = true,
                savedName = "Miguel Ángel",
                savedEmail = "miguel@musicapp.com",
                nameInput = "Miguel Herrera",
                emailInput = "miguel@musicapp.com",
                successMessage = "Perfil actualizado correctamente."
            ),
            onTabSelected = {},
            onRefresh = {},
            onNameChange = {},
            onEmailChange = {},
            onSaveClick = {},
            onLogoutConfirm = {}
        )
    }
}