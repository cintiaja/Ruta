package com.example.logiruta

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LogiRutaApp()
                }
            }
        }
    }
}

enum class Pantalla {
    INICIO,
    CONDUCTOR,
    CLIENTE
}

data class Entrega(
    val guia: String,
    val direccion: String,
    val destinatario: String,
    val estado: String
)

@Composable
fun LogiRutaApp() {
    var pantallaActual by remember { mutableStateOf(Pantalla.INICIO) }

    when (pantallaActual) {
        Pantalla.INICIO -> PantallaAcceso(
            onSeleccionarConductor = { pantallaActual = Pantalla.CONDUCTOR },
            onSeleccionarCliente = { pantallaActual = Pantalla.CLIENTE }
        )
        Pantalla.CONDUCTOR -> PantallaConductor(
            onCerrarSesion = { pantallaActual = Pantalla.INICIO }
        )
        Pantalla.CLIENTE -> PantallaCliente(
            onCerrarSesion = { pantallaActual = Pantalla.INICIO }
        )
    }
}

@Composable
fun PantallaAcceso(
    onSeleccionarConductor: () -> Unit,
    onSeleccionarCliente: () -> Unit
) {
    var usuario by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "LogiRuta México",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Plataforma de Logística de Última Milla",
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = usuario,
            onValueChange = { usuario = it },
            label = { Text("Correo electrónico o ID de empleado") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onSeleccionarConductor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar como LogiRuta Conductor (Uso Interno)")
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onSeleccionarCliente,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar como LogiRuta Cliente (Público)")
        }
    }
}

@Composable
fun PantallaConductor(onCerrarSesion: () -> Unit) {
    var gpsActivo by remember { mutableStateOf(true) }
    var entregas by remember {
        mutableStateOf(
            listOf(
                Entrega("LR-9041", "Av. Plan de Ayala 412, Cuernavaca", "Ana Martínez", "En ruta"),
                Entrega("LR-9042", "Calle Hidalgo 108, Jiutepec", "Carlos Ruiz", "Pendiente"),
                Entrega("LR-9043", "Blvd. Cuauhnáhuac 89, Temixco", "Sofía Gómez", "Pendiente")
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LogiRuta Conductor",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onCerrarSesion) {
                Text("Salir")
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Transmisión GPS en tiempo real",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (gpsActivo) "Activo - Reportando a central" else "Pausado",
                        fontSize = 13.sp
                    )
                }
                Switch(
                    checked = gpsActivo,
                    onCheckedChange = { gpsActivo = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Ruta asignada del día",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(entregas) { entrega ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Guía: ${entrega.guia} - ${entrega.estado}",
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "Cliente: ${entrega.destinatario}")
                        Text(text = "Dirección: ${entrega.direccion}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                entregas = entregas.map {
                                    if (it.guia == entrega.guia) it.copy(estado = "Entregado con evidencia")
                                    else it
                                }
                            },
                            enabled = entrega.estado != "Entregado con evidencia"
                        ) {
                            Text("Registrar evidencia de entrega")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaCliente(onCerrarSesion: () -> Unit) {
    var mostrarAvisoPrivacidad by remember { mutableStateOf(true) }
    var permisoUbicacionConcedido by remember { mutableStateOf(false) }
    var horarioSeleccionado by remember { mutableStateOf("14:00 - 17:00 hrs") }
    var mensajeConfirmacion by remember { mutableStateOf("") }

    val lanzadorPermisos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        permisoUbicacionConcedido = resultados[Manifest.permission.ACCESS_FINE_LOCATION] == true
    }

    if (mostrarAvisoPrivacidad) {
        AlertDialog(
            onDismissRequest = { mostrarAvisoPrivacidad = false },
            title = { Text("Uso de ubicación en segundo plano") },
            text = {
                Text(
                    "LogiRuta Cliente recopila datos de ubicación incluso cuando la aplicación está cerrada o no está en uso para calcular la distancia exacta con el repartidor y enviarte alertas de proximidad de tu paquete."
                )
            },
            confirmButton = {
                Button(onClick = {
                    mostrarAvisoPrivacidad = false
                    val permisos = mutableListOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permisos.add(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    lanzadorPermisos.launch(permisos.toTypedArray())
                }) {
                    Text("Aceptar y continuar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarAvisoPrivacidad = false }) {
                    Text("Rechazar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LogiRuta Cliente",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onCerrarSesion) {
                Text("Salir")
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Rastreo de envío #LR-9041",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "Estado: En camino (a 1.4 km de tu domicilio)")
                Text(text = "Tiempo estimado de llegada: 12 minutos")
                Text(
                    text = if (permisoUbicacionConcedido) "Notificaciones de proximidad: Activas"
                    else "Notificaciones de proximidad: Pendiente de permiso"
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Programar ventana de entrega",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))

        val horarios = listOf("09:00 - 12:00 hrs", "14:00 - 17:00 hrs", "18:00 - 21:00 hrs")
        horarios.forEach { horario ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = horarioSeleccionado == horario,
                    onClick = { horarioSeleccionado = horario }
                )
                Text(text = horario)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
                mensajeConfirmacion = "Entrega reprogramada para el horario: $horarioSeleccionado"
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Confirmar horario de entrega")
        }

        if (mensajeConfirmacion.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = mensajeConfirmacion,
                fontWeight = FontWeight.Medium
            )
        }
    }
}