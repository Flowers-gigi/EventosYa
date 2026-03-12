package com.example.eventosya.ui.screens.admin

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.eventosya.R
import com.example.eventosya.data.model.Ticket
import com.example.eventosya.ui.screens.wallet.WalletViewModel
import com.example.eventosya.ui.util.QRGenerator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTicketsScreen(
    viewModel: AdminTicketsViewModel = viewModel(),
    walletViewModel: WalletViewModel = viewModel()
) {
    val state = viewModel.uiState
    var selectedTicket by remember { mutableStateOf<Ticket?>(null) }
    var showTicketDetail by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = (LocalContext.current as? Activity)

    LaunchedEffect(activity) {
        if (activity != null) {
            walletViewModel.initWalletClient(activity)
            walletViewModel.checkWalletAvailability()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Mis Tickets") }) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            AnimatedContent(targetState = state, label = "TicketsState") { targetState ->
                when (targetState) {
                    is AdminTicketsUiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is AdminTicketsUiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = targetState.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is AdminTicketsUiState.Success -> {
                        if (targetState.tickets.isEmpty()) {
                            EmptyTicketsState()
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                                items(targetState.tickets) { ticket ->
                                    TicketItem(ticket = ticket) {
                                        selectedTicket = ticket
                                        showTicketDetail = true
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showTicketDetail && selectedTicket != null && activity != null) {
            ModalBottomSheet(
                onDismissRequest = { showTicketDetail = false }
            ) {
                TicketDetailPane(
                    ticket = selectedTicket!!,
                    walletViewModel = walletViewModel,
                    activity = activity
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun EmptyTicketsState() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.ConfirmationNumber,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Aún no has comprado tickets",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.outline
        )
    }
}

@Composable
fun TicketItem(ticket: Ticket, onClick: () -> Unit) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(ticket.purchaseDate.toDate())

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.QrCode,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = ticket.eventTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "Comprado: $dateString", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun TicketDetailPane(
    ticket: Ticket,
    walletViewModel: WalletViewModel,
    activity: Activity
) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(ticket.purchaseDate.toDate())
    val qrBitmap = remember(ticket.qrCodeData) { QRGenerator.generateQRCode(ticket.qrCodeData) }
    val walletState by walletViewModel.uiState.collectAsState()
    
    LaunchedEffect(walletState) {
        if (walletState is com.example.eventosya.ui.screens.wallet.WalletUiState.PassSaved) {
            // TODO: Actualizar ticket en Firestore con el walletObjectId
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Detalle de tu Ticket", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        if (qrBitmap != null) {
            Surface(
                modifier = Modifier.size(200.dp),
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 4.dp
            ) {
                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "QR Validation",
                    modifier = Modifier.padding(8.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                DetailRow("Evento", ticket.eventTitle)
                DetailRow("Comprador", ticket.userName)
                DetailRow("Fecha Compra", dateString)
                DetailRow("ID Ticket", ticket.id.take(8).uppercase())
                DetailRow("Estado", ticket.status)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        val readyState = walletState as? com.example.eventosya.ui.screens.wallet.WalletUiState.Ready
        if (readyState?.isWalletAvailable == true) {
            if (ticket.walletObjectId.isEmpty()) {
                Image(
                    painter = painterResource(id = R.drawable.add_to_google_wallet_button),
                    contentDescription = "Añadir a Google Wallet",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { walletViewModel.savePass(activity, ticket) }
                )
            } else {
                Text("✓ Guardado en Google Wallet", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    }
}
