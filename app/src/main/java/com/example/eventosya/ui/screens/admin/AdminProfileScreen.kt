package com.example.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProfileScreen(
    onLogout: () -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    highContrast: Boolean,
    onHighContrastChange: (Boolean) -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    var role by remember { mutableStateOf("Cargando...") }

    LaunchedEffect(user?.uid) {
        user?.uid?.let { uid ->
            try {
                val doc = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(uid)
                    .get()
                    .await()
                role = doc.getString("role") ?: "user"
            } catch (e: Exception) {
                role = "Error al cargar"
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mi Perfil") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(text = user?.email ?: "Sin correo", style = MaterialTheme.typography.titleLarge)
            
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Rol: ${role.uppercase()}",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Toggles de Tema
            ListItem(
                headlineContent = { Text("Color Dinámico") },
                supportingContent = { Text("Colores basados en el fondo de pantalla") },
                leadingContent = { Icon(Icons.Default.BrightnessMedium, contentDescription = null) },
                trailingContent = {
                    Switch(checked = dynamicColor, onCheckedChange = onDynamicColorChange)
                }
            )

            ListItem(
                headlineContent = { Text("Alto Contraste") },
                supportingContent = { Text("Mejora la legibilidad visual") },
                leadingContent = { Icon(Icons.Default.Contrast, contentDescription = null) },
                trailingContent = {
                    Switch(checked = highContrast, onCheckedChange = onHighContrastChange)
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Cerrar Sesión")
            }
        }
    }
}
