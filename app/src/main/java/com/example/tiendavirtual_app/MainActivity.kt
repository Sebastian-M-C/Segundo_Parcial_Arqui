package com.example.tiendavirtual_app

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout

class MainActivity : AppCompatActivity() {

    // Drawer y navegación
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var sidebar: LinearLayout
    private lateinit var btnMenu: ImageButton

    // Navegación del sidebar
    private lateinit var navDashboard: LinearLayout
    private lateinit var navCategorias: LinearLayout
    private lateinit var navProductos: LinearLayout
    private lateinit var navUsuarios: LinearLayout
    private lateinit var navPedidos: LinearLayout
    private lateinit var navReportes: LinearLayout
    private lateinit var navConfiguracion: LinearLayout

    // Tarjetas del dashboard
    private lateinit var cardCategorias: LinearLayout
    private lateinit var cardProductos: LinearLayout
    private lateinit var cardUsuarios: LinearLayout
    private lateinit var cardPedidos: LinearLayout
    private lateinit var cardReportes: LinearLayout
    private lateinit var cardConfiguracion: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_simple) // Asegúrate que este es el layout correcto

        initViews()
        setupEventListeners()
    }

    private fun initViews() {
        // Drawer y botón menú
        drawerLayout = findViewById(R.id.drawerLayout)
        sidebar = findViewById(R.id.sidebar)
        btnMenu = findViewById(R.id.btnMenu)

        // Items del sidebar
        navDashboard = findViewById(R.id.navDashboard)
        navCategorias = findViewById(R.id.navCategorias)
        navProductos = findViewById(R.id.navProductos)
        navUsuarios = findViewById(R.id.navUsuarios)
        navPedidos = findViewById(R.id.navPedidos)
        navReportes = findViewById(R.id.navReportes)
        navConfiguracion = findViewById(R.id.navConfiguracion)

        // Tarjetas del dashboard
        cardCategorias = findViewById(R.id.cardCategorias)
        cardProductos = findViewById(R.id.cardProductos)
        cardUsuarios = findViewById(R.id.cardUsuarios)
        cardPedidos = findViewById(R.id.cardPedidos)
        cardReportes = findViewById(R.id.cardReportes)
        cardConfiguracion = findViewById(R.id.cardConfiguracion)
    }

    private fun setupEventListeners() {
        // Botón menú hamburguesa
        btnMenu.setOnClickListener {
            drawerLayout.openDrawer(sidebar)
        }

        // Navegación del sidebar
        navDashboard.setOnClickListener {
            closeDrawerAndShowMessage("Dashboard")
        }
        navCategorias.setOnClickListener {
            closeDrawerAndNavigateToCategoria()
        }
        navProductos.setOnClickListener {
            closeDrawerAndNavigateToProducto()
        }
        navUsuarios.setOnClickListener {
            closeDrawerAndNavigateToUsuario()
        }
        navPedidos.setOnClickListener {
            closeDrawerAndNavigateToPedido()
        }
        navReportes.setOnClickListener {
            closeDrawerAndNavigateToReportes()
        }
        navConfiguracion.setOnClickListener {
            closeDrawerAndShowMessage("Configuración")
        }

        // Tarjetas del dashboard
        cardCategorias.setOnClickListener { navigateToCategoria() }
        cardProductos.setOnClickListener { navigateToProducto() }
        cardUsuarios.setOnClickListener { navigateToUsuario() }
        cardPedidos.setOnClickListener { navigateToPedido() }
        cardReportes.setOnClickListener { navigateToReportes() }
        cardConfiguracion.setOnClickListener {
            Toast.makeText(this, "Configuración del sistema", Toast.LENGTH_SHORT).show()
        }
    }

    private fun closeDrawerAndShowMessage(message: String) {
        drawerLayout.closeDrawer(sidebar)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun closeDrawerAndNavigateToCategoria() {
        drawerLayout.closeDrawer(sidebar)
        navigateToCategoria()
    }

    private fun closeDrawerAndNavigateToProducto() {
        drawerLayout.closeDrawer(sidebar)
        navigateToProducto()
    }

    private fun closeDrawerAndNavigateToUsuario() {
        drawerLayout.closeDrawer(sidebar)
        navigateToUsuario()
    }

    private fun closeDrawerAndNavigateToPedido() {
        drawerLayout.closeDrawer(sidebar)
        navigateToPedido()
    }

    private fun closeDrawerAndNavigateToReportes() {
        drawerLayout.closeDrawer(sidebar)
        navigateToReportes()
    }

    private fun navigateToCategoria() {
        try {
            val intent = Intent(this, com.example.tiendavirtual_app.categoria.PCategoriaActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            showErrorToast("Error al abrir Categorías: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun navigateToProducto() {
        try {
            val intent = Intent(this, com.example.tiendavirtual_app.producto.PProductoActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            showErrorToast("Error al abrir Productos: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun navigateToUsuario() {
        try {
            val intent = Intent(this, com.example.tiendavirtual_app.usuario.PUsuarioActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            showErrorToast("Error al abrir Usuarios: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun navigateToPedido() {
        try {
            val intent = Intent(this, com.example.tiendavirtual_app.pedido.PPedidoActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            showErrorToast("Error al abrir Pedidos: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun navigateToReportes() {
        try {
            val intent = Intent(this, com.example.tiendavirtual_app.reporte.PReporteActivity::class.java)
            startActivity(intent)
        } catch (e: Exception) {
            showErrorToast("Error al abrir Reportes: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun showErrorToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onBackPressed() {
        if (drawerLayout.isDrawerOpen(sidebar)) {
            drawerLayout.closeDrawer(sidebar)
        } else {
            super.onBackPressed()
        }
    }
}