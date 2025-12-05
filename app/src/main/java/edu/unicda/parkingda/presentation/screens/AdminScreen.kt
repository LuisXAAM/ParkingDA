package edu.unicda.parkingda.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import edu.unicda.parkingda.domain.entity.EspacioParqueo
import edu.unicda.parkingda.domain.entity.EstadoParqueo
import edu.unicda.parkingda.presentation.components.MapaParqueo
import edu.unicda.parkingda.presentation.viewmodel.ParqueoViewModel
import edu.unicda.parkingda.domain.entity.TipoUsuario
import edu.unicda.parkingda.domain.entity.Usuario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: ParqueoViewModel,
    usuarioActual: Usuario? = null
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Panel Administrativo",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            var espacioSeleccionado by remember { mutableStateOf<EspacioParqueo?>(null) }
            var filtro by remember { mutableStateOf<EstadoParqueo?>(null) }
            
            // Obtener configuración de pantalla para hacer responsive
            val configuration = LocalConfiguration.current
            val screenHeight = configuration.screenHeightDp.dp
            val isSmallScreen = screenHeight < 600.dp
            val horizontalPadding = if (isSmallScreen) 12.dp else 20.dp
            val verticalPadding = if (isSmallScreen) 12.dp else 16.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            ) {

                if (!isSmallScreen) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val libreCount = viewModel.espacios.count { it.estado == EstadoParqueo.LIBRE }
                        val ocupadoCount = viewModel.espacios.count { it.estado == EstadoParqueo.OCUPADO }
                        val reservadoCount = viewModel.espacios.count { it.estado == EstadoParqueo.RESERVADO }
                        
                        StatCard("Libres", libreCount, Color(0xFF4CAF50), Icons.Default.CheckCircle, Modifier.weight(1f),)
                        StatCard("Ocupados", ocupadoCount, Color(0xFFF44336), Icons.Default.Close, Modifier.weight(1f))
                        StatCard("Reservados", reservadoCount, Color(0xFFFFC107), Icons.Default.Lock, Modifier.weight(1f))
                    }
                }
                
                // Sección de filtros mejorada
                Text(
                    "Filtrar espacios",
                    style = if (isSmallScreen) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = if (isSmallScreen) 8.dp else 12.dp)
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(if (isSmallScreen) 8.dp else 12.dp,alignment = Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = filtro == null,
                            onClick = { filtro = null },
                            label = { Text("Todos") },
                            leadingIcon = if (filtro == null) {
                                { Icon(Icons.Default.Check, contentDescription = null) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                    items(EstadoParqueo.values().toList()) { estado ->
                        val iconAndColor: Pair<ImageVector, Color> = when (estado) {
                            EstadoParqueo.LIBRE -> Icons.Default.CheckCircle to Color(0xFF4CAF50)
                            EstadoParqueo.OCUPADO -> Icons.Default.Close to Color(0xFFF44336)
                            EstadoParqueo.RESERVADO -> Icons.Default.Lock to Color(0xFFFFC107)
                        }
                        val icon = iconAndColor.first
                        val color = iconAndColor.second
                        FilterChip(
                            selected = filtro == estado,
                            onClick = { filtro = if (filtro == estado) null else estado },
                            label = { Text(estado.name) },
                            leadingIcon = if (filtro == estado) {
                                { Icon(icon, contentDescription = null, tint = Color.White) }
                            } else {
                                { Icon(icon, contentDescription = null, tint = color) }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = color,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(Modifier.height(if (isSmallScreen) 16.dp else 24.dp))
                Divider(
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Spacer(Modifier.height(if (isSmallScreen) 12.dp else 16.dp))

                // Mapa de parqueo
                Text(
                    "Mapa de parqueo",
                    style = if (isSmallScreen) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = if (isSmallScreen) 8.dp else 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    val espaciosFiltrados = if (filtro == null) viewModel.espacios else viewModel.espacios.filter { it.estado == filtro }
                    MapaParqueo(
                        espacios = espaciosFiltrados,
                        onEspacioClick = { espacioSeleccionado = it },
                        mostrarImagen = true
                    )
                }

                Spacer(Modifier.height(if (isSmallScreen) 12.dp else 16.dp))

                // Tarjeta de espacio seleccionado con animación
                AnimatedVisibility(
                    visible = espacioSeleccionado != null,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    espacioSeleccionado?.let { espacio ->
                        val estadoIcon = when (espacio.estado) {
                            EstadoParqueo.LIBRE -> Icons.Default.CheckCircle
                            EstadoParqueo.OCUPADO -> Icons.Default.Close
                            EstadoParqueo.RESERVADO -> Icons.Default.Lock
                        }
                        val estadoColor = when (espacio.estado) {
                            EstadoParqueo.LIBRE -> Color(0xFF4CAF50)
                            EstadoParqueo.OCUPADO -> Color(0xFFF44336)
                            EstadoParqueo.RESERVADO -> Color(0xFFFFC107)
                        }
                        
                        // Verificar si el usuario ya tiene otro espacio reservado (solo para administradores)
                        val espacioReservadoExistente = if (usuarioActual?.tipoUsuario == TipoUsuario.ADMINISTRADOR) {
                            viewModel.obtenerEspacioReservadoPorUsuario(usuarioActual)
                        } else {
                            null
                        }
                        val yaTieneReservado = espacioReservadoExistente != null && espacioReservadoExistente.id != espacio.id

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = if (isSmallScreen) 4.dp else 8.dp),
                            shape = RoundedCornerShape(if (isSmallScreen) 16.dp else 20.dp),
                            elevation = CardDefaults.cardElevation(if (isSmallScreen) 4.dp else 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(if (isSmallScreen) 12.dp else 20.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = if (isSmallScreen) 8.dp else 12.dp)
                                ) {
                                    Icon(
                                        estadoIcon,
                                        contentDescription = null,
                                        tint = estadoColor,
                                        modifier = Modifier.size(if (isSmallScreen) 24.dp else 28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(if (isSmallScreen) 8.dp else 12.dp))
                                    Text(
                                        "Espacio #${espacio.id}",
                                        style = if (isSmallScreen) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(if (isSmallScreen) 8.dp else 12.dp),
                                    color = estadoColor.copy(alpha = 0.1f),
                                    modifier = Modifier.padding(bottom = if (isSmallScreen) 12.dp else 16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(if (isSmallScreen) 8.dp else 12.dp)
                                    ) {
                                        Text(
                                            "Estado: ${espacio.estado.name}",
                                            style = if (isSmallScreen) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            color = estadoColor
                                        )
                                        // Mostrar quién reservó si está reservado
                                        if (espacio.estado == EstadoParqueo.RESERVADO && !espacio.reservadoPor.isNullOrEmpty()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                "Reservado por: ${espacio.reservadoPor}",
                                                style = if (isSmallScreen) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                                                color = estadoColor.copy(alpha = 0.8f),
                                                fontWeight = FontWeight.Normal
                                            )
                                        }
                                    }
                                }

                                Text(
                                    "Cambiar estado:",
                                    style = if (isSmallScreen) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(bottom = if (isSmallScreen) 8.dp else 12.dp)
                                )

                                // Botones adaptativos: en pantallas pequeñas, usar Column, en grandes usar Row
                                if (isSmallScreen) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel.cambiarEstado(espacio.id, EstadoParqueo.OCUPADO, usuarioActual)
                                                espacioSeleccionado = viewModel.espacios.firstOrNull { it.id == espacio.id }
                                            },
                                            enabled = espacio.estado != EstadoParqueo.OCUPADO,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFF44336)
                                            )
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Ocupar")
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.cambiarEstado(espacio.id, EstadoParqueo.LIBRE, usuarioActual)
                                                espacioSeleccionado = viewModel.espacios.firstOrNull { it.id == espacio.id }
                                            },
                                            enabled = espacio.estado != EstadoParqueo.LIBRE,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF4CAF50)
                                            )
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Liberar")
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.cambiarEstado(espacio.id, EstadoParqueo.RESERVADO, usuarioActual)
                                                espacioSeleccionado = viewModel.espacios.firstOrNull { it.id == espacio.id }
                                            },
                                            enabled = espacio.estado != EstadoParqueo.RESERVADO && !yaTieneReservado,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFFFC107)
                                            )
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Reservar")
                                        }
                                        
                                        // Mostrar mensaje si ya tiene un espacio reservado
                                        if (yaTieneReservado) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFFF9800).copy(alpha = 0.1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        Icons.Default.Info,
                                                        contentDescription = null,
                                                        tint = Color(0xFFFF9800),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        "Ya tienes el espacio #${espacioReservadoExistente?.id} reservado",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = Color(0xFFFF9800),
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel.cambiarEstado(espacio.id, EstadoParqueo.OCUPADO, usuarioActual)
                                                espacioSeleccionado = viewModel.espacios.firstOrNull { it.id == espacio.id }
                                            },
                                            enabled = espacio.estado != EstadoParqueo.OCUPADO,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFF44336)
                                            )
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Ocupar")
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.cambiarEstado(espacio.id, EstadoParqueo.LIBRE, usuarioActual)
                                                espacioSeleccionado = viewModel.espacios.firstOrNull { it.id == espacio.id }
                                            },
                                            enabled = espacio.estado != EstadoParqueo.LIBRE,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF4CAF50)
                                            )
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Liberar")
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.cambiarEstado(espacio.id, EstadoParqueo.RESERVADO, usuarioActual)
                                                espacioSeleccionado = viewModel.espacios.firstOrNull { it.id == espacio.id }
                                            },
                                            enabled = espacio.estado != EstadoParqueo.RESERVADO && !yaTieneReservado,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFFFC107)
                                            )
                                        ) {
                                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Reservar")
                                        }
                                    }
                                    
                                    // Mostrar mensaje si ya tiene un espacio reservado (solo en pantallas grandes)
                                    if (yaTieneReservado) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFFF9800).copy(alpha = 0.1f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Info,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFF9800),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    "Ya tienes el espacio #${espacioReservadoExistente?.id} reservado. Solo puedes reservar un espacio a la vez.",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color(0xFFFF9800),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(
    label: String,
    count: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp),

            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color ,
                textAlign = TextAlign.Center
            )
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}


