package edu.unicda.parkingda

import android.annotation.SuppressLint
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.tooling.preview.Preview
import edu.unicda.parkingda.ui.theme.ParkingDATheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    mostrarImagen: Boolean = true,
    viewModel: ParqueoViewModel
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Administrativo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F6FA))
        ) {
            var espacioSeleccionado by remember { mutableStateOf<EspacioParqueo?>(null) }
            var filtro by remember { mutableStateOf<EstadoParqueo?>(null) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    "Filtrar espacios",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    EstadoParqueo.values().forEach { estado ->
                        OutlinedButton(
                            onClick = { filtro = if (filtro == estado) null else estado },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (filtro == estado) Color(0xFF3D78C5) else Color.White,
                                contentColor = if (filtro == estado) Color.White else Color(0xFF3D78C5)
                            ),
                            border = ButtonDefaults.outlinedButtonBorder
                        ) {
                            Text(estado.name)
                        }
                    }
                    OutlinedButton(
                        onClick = { filtro = null },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (filtro == null) Color(0xFF3D78C5) else Color.White,
                            contentColor = if (filtro == null) Color.White else Color(0xFF3D78C5)
                        ),
                        border = ButtonDefaults.outlinedButtonBorder
                    ) {
                        Text("Todos")
                    }
                }
                Spacer(Modifier.height(16.dp))
                Divider()
                Spacer(Modifier.height(8.dp))
                Text(
                    "Mapa de parqueo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                val espaciosFiltrados = if (filtro == null) viewModel.espacios else viewModel.espacios.filter { it.estado == filtro }
                MapaParqueo(
                    espacios = espaciosFiltrados,
                    onEspacioClick = { espacioSeleccionado = it },
                    mostrarImagen = mostrarImagen
                )
                Spacer(Modifier.height(16.dp))
                espacioSeleccionado?.let { espacio ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                "Espacio #${espacio.id}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Estado: ${espacio.estado}",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.cambiarEstado(espacio.id, EstadoParqueo.OCUPADO)
                                        espacioSeleccionado = viewModel.espacios.first { it.id == espacio.id }
                                    },
                                    enabled = espacio.estado != EstadoParqueo.OCUPADO
                                ) {
                                    Text("Ocupar")
                                }
                                Button(
                                    onClick = {
                                        viewModel.cambiarEstado(espacio.id, EstadoParqueo.LIBRE)
                                        espacioSeleccionado = viewModel.espacios.first { it.id == espacio.id }
                                    },
                                    enabled = espacio.estado != EstadoParqueo.LIBRE
                                ) {
                                    Text("Liberar")
                                }
                                Button(
                                    onClick = {
                                        viewModel.cambiarEstado(espacio.id, EstadoParqueo.RESERVADO)
                                        espacioSeleccionado = viewModel.espacios.first { it.id == espacio.id }
                                    },
                                    enabled = espacio.estado != EstadoParqueo.RESERVADO
                                ) {
                                    Text("Reservar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true, name = "Admin Screen Preview")
@Composable
fun AdminScreenPreview() {
    val fakeViewModel = ParqueoViewModel()
    ParkingDATheme {
        AdminScreen(
            onBack = {},
            mostrarImagen = false,
            viewModel = fakeViewModel
        )
    }
}