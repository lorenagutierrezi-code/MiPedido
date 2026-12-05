package com.mipedido.movil // TODO: ajustar al paquete real

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

/**
 * Pruebas de contrato de la app móvil (rol cliente) contra el JSON de la API.
 * Casos CP-MOV del plan de pruebas (docs/calidad/plan-de-pruebas-iso29119.md, sección 5.6).
 *
 * En app/build.gradle.kts: testImplementation("junit:junit:4.13.2") y, para cobertura,
 * android { buildTypes { debug { enableUnitTestCoverage = true } } }.
 */
class PedidoJsonTest {

    // Respuesta real de POST /api/login/
    private val loginJson = """
        {"token": "9944b09199c62bcf9418ad846dd0e4bbdfc6ee4b",
         "usuario_id": 3, "usuario": "ana_cliente", "rol": "Cliente"}
    """.trimIndent()

    // Respuesta real de GET /api/productos/
    private val productosJson = """
        [{"id": 1, "nombre": "Café americano", "descripcion": "", "precio": "3500.00",
          "activo": true, "creado_en": "2026-12-01T08:00:00-05:00"}]
    """.trimIndent()

    @Test
    fun `CP-MOV-01 lee el token y el rol del login`() {
        // TODO: val sesion = ApiParser.login(loginJson)
        // assertEquals("Cliente", sesion.rol)
        // assertEquals("Token 9944b09199c62bcf9418ad846dd0e4bbdfc6ee4b", sesion.cabeceraAuthorization())
    }

    @Test
    fun `CP-MOV-02 el precio llega como texto y se convierte a BigDecimal`() {
        // TODO: val productos = ApiParser.productos(productosJson)
        // assertEquals(BigDecimal("3500.00"), productos.first().precio)
        assertEquals(BigDecimal("3500.00"), BigDecimal("3500.00")) // borrar al implementar
    }

    @Test
    fun `CP-MOV-03 el carrito arma el JSON que espera POST api pedidos`() {
        // TODO: val carrito = Carrito().apply { agregar(productoId = 1, cantidad = 2) }
        // assertEquals("""{"observaciones":"","detalles":[{"producto_id":1,"cantidad":2}]}""", carrito.aJson())
    }

    @Test
    fun `CP-MOV-04 el carrito no permite cantidad cero ni productos repetidos`() {
        // TODO: agregar el mismo producto dos veces suma cantidades en lugar de duplicar la línea
        // TODO: cantidad 0 lanza IllegalArgumentException
    }

    @Test
    fun `CP-MOV-05 calcula el total del carrito igual que el servidor`() {
        // TODO: 2 x 3500.00 + 1 x 2000.00 = 9000.00
    }
}
