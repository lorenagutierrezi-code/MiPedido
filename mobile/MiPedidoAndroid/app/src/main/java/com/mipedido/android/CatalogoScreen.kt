package com.mipedido.android

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

// --- Modelos alineados con el contrato de la API ---
data class ProductoDto(
    val id: Int,
    val nombre: String,
    val precio: Double,
    val stock: Int? = null
)

data class ItemPedidoRequest(
    val producto_id: Int,
    val cantidad: Int
)

data class CrearPedidoRequest(
    val observaciones: String = "",
    val detalles: List<ItemPedidoRequest>
)

// --- Servicio y Cliente Retrofit ---
interface PedidoApiService {
    @GET("api/productos/")
    suspend fun getProductos(
        @Header("Authorization") authHeader: String? = null
    ): List<ProductoDto>

    @POST("api/pedidos/")
    suspend fun crearPedido(
        @Header("Authorization") authHeader: String,
        @Body body: CrearPedidoRequest
    ): Map<String, Any>
}

object PedidoApiClient {
    // Usa http://10.0.2.2:8000/ si pruebas en el emulador de Android Studio
    private const val BASE_URL = "http://10.0.2.2:8000/"

    val service: PedidoApiService by lazy {
        val client = OkHttpClient.Builder().build()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PedidoApiService::class.java)
    }
}

// --- Pantalla de Catálogo y Carrito (Jetpack Compose) ---
@Composable
fun CatalogoScreen(
    token: String,
    onCerrarSesion: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    var productos by remember { mutableStateOf<List<ProductoDto>>(emptyList()) }
    var carrito by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var observaciones by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(true) }
    var enviando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }

    fun cargarProductos() {
        scope.launch {
            cargando = true
            mensaje = null
            try {
                productos = PedidoApiClient.service.getProductos("Token $token")
            } catch (e: Exception) {
                mensaje = "Error al cargar productos: ${e.message}"
            } finally {
                cargando = false
            }
        }
    }

    LaunchedEffect(Unit) {
        cargarProductos()
    }

    val total = productos.sumOf { (carrito[it.id] ?: 0) * it.precio }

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
            Text("Catálogo", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onCerrarSesion) {
                Text("Cerrar sesión")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (mensaje != null) {
            Text(
                text = mensaje!!,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        when {
            cargando -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            productos.isEmpty() -> {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(onClick = { cargarProductos() }) {
                        Text("Reintentar carga")
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(productos) { producto ->
                        val cantidad = carrito[producto.id] ?: 0
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                                    Text("$${"%.2f".format(producto.precio)}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(
                                        onClick = {
                                            if (cantidad > 0) {
                                                carrito = carrito + (producto.id to (cantidad - 1))
                                            }
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) { Text("-") }
                                    Text(
                                        text = "$cantidad",
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            carrito = carrito + (producto.id to (cantidad + 1))
                                        },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) { Text("+") }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = observaciones,
            onValueChange = { observaciones = it },
            label = { Text("Observaciones (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val detalles = carrito
                    .filter { it.value > 0 }
                    .map { ItemPedidoRequest(producto_id = it.key, cantidad = it.value) }
                if (detalles.isEmpty()) {
                    mensaje = "Agrega al menos un producto."
                    return@Button
                }
                scope.launch {
                    enviando = true
                    mensaje = null
                    try {
                        PedidoApiClient.service.crearPedido(
                            authHeader = "Token $token",
                            body = CrearPedidoRequest(
                                observaciones = observaciones,
                                detalles = detalles
                            )
                        )
                        carrito = emptyMap()
                        observaciones = ""
                        mensaje = "Pedido enviado correctamente."
                    } catch (e: Exception) {
                        mensaje = "Error al enviar pedido: ${e.message}"
                    } finally {
                        enviando = false
                    }
                }
            },
            enabled = !enviando && total > 0,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (enviando) "Enviando..." else "Confirmar pedido ($${"%.2f".format(total)})")
        }
    }
}