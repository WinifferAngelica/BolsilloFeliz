package com.bolsillofeliz.android

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bolsillofeliz.android.data.dto.DashboardDto
import com.bolsillofeliz.android.data.dto.MovimientoDto
import com.bolsillofeliz.android.data.repository.DashboardRepository
import com.bolsillofeliz.android.databinding.ActivityMainBinding
import com.bolsillofeliz.android.navigation.Navegacion
import com.bolsillofeliz.android.session.SessionManager
import com.bolsillofeliz.android.utils.FormatoMoneda
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val repository = DashboardRepository()

    private var trabajoCarga: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        if (!Navegacion.verificarSesion(this)) {
            return
        }

        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(
            layoutInflater
        )

        setContentView(binding.root)

        configurarInsets()
        configurarUsuario()
        configurarToolbar()
        configurarNavegacion()
        configurarBotonAtras()


    }

    override fun onResume() {

        super.onResume()

        if (!Navegacion.verificarSesion(this)) {
            return
        }

        if (::binding.isInitialized) {
            cargarDashboard()
        }
    }
    private fun configurarInsets() {

        ViewCompat.setOnApplyWindowInsetsListener(
            binding.contenidoPrincipal
        ) { view, insets ->

            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            view.setPadding(
                barras.left,
                barras.top,
                barras.right,
                barras.bottom
            )

            insets
        }

        ViewCompat.requestApplyInsets(
            binding.contenidoPrincipal
        )

        androidx.core.view.WindowInsetsControllerCompat(
            window,
            binding.root
        ).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
    }

    private fun configurarUsuario() {

        binding.txtBienvenida.text =
            "¡Hola, ${SessionManager.obtenerNombre()}!"

        val header = binding.navigationView
            .getHeaderView(0)

        header.findViewById<TextView>(
            R.id.txtNombreMenu
        ).text = SessionManager.obtenerNombreCompleto()

        header.findViewById<TextView>(
            R.id.txtCorreoMenu
        ).text = SessionManager.obtenerEmail()
    }

    private fun configurarToolbar() {

        binding.toolbar.setNavigationOnClickListener {

            binding.drawerLayout.openDrawer(
                GravityCompat.START
            )
        }

        binding.toolbar.menu.add("Actualizar")
            .setIcon(R.drawable.ic_actualizar)
            .setShowAsAction(
                android.view.MenuItem.SHOW_AS_ACTION_ALWAYS
            )

        binding.toolbar.setOnMenuItemClickListener {

            cargarDashboard()

            true
        }
    }

    private fun configurarNavegacion() {

        binding.navigationView.setCheckedItem(
            R.id.nav_inicio
        )

        binding.navigationView
            .setNavigationItemSelectedListener { item ->

                binding.drawerLayout.closeDrawer(
                    GravityCompat.START
                )

                when (item.itemId) {

                    R.id.nav_inicio -> {

                        cargarDashboard()
                    }

                    R.id.nav_cuentas -> {

                        Navegacion.irCuentas(this)
                    }

                    R.id.nav_categorias -> {

                        Navegacion.irCategorias(this)
                    }

                    R.id.nav_entidades -> {

                        Navegacion.irEntidades(this)
                    }

                    R.id.nav_transacciones -> {

                        Navegacion.irTransacciones(this)
                    }

                    R.id.nav_transferencias -> {

                        Navegacion.irTransferencias(this)
                    }

                    R.id.nav_presupuestos -> {

                        Navegacion.irPresupuestos(this)
                    }

                    R.id.nav_ahorros -> {

                        Navegacion.irAhorros(this)
                    }

                    R.id.nav_deudas -> {

                        Navegacion.irDeudas(this)
                    }

                    R.id.nav_prestamos -> {

                        Navegacion.irPrestamos(this)
                    }

                    R.id.nav_notificaciones -> {

                        Navegacion.irNotificaciones(this)
                    }

                    R.id.nav_perfil -> {

                        Navegacion.irPerfil(this)
                    }

                    R.id.nav_cerrar_sesion -> {

                        confirmarCerrarSesion()
                    }
                }

                binding.navigationView.setCheckedItem(
                    R.id.nav_inicio
                )

                false
            }
    }

    private fun configurarBotonAtras() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    if (
                        binding.drawerLayout.isDrawerOpen(
                            GravityCompat.START
                        )
                    ) {

                        binding.drawerLayout.closeDrawer(
                            GravityCompat.START
                        )

                    } else {

                        isEnabled = false

                        onBackPressedDispatcher
                            .onBackPressed()
                    }
                }
            }
        )
    }

    private fun cargarDashboard() {

        if (trabajoCarga?.isActive == true) {
            return
        }

        if (!Navegacion.verificarSesion(this)) {
            return
        }

        trabajoCarga = lifecycleScope.launch {

            mostrarCarga(true)

            binding.txtErrorDashboard.visibility =
                View.GONE

            try {

                val dashboard =
                    repository.obtenerDashboard(8)

                mostrarDashboard(dashboard)

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                mostrarError(
                    "No se pudo conectar con el servidor."
                )

            } catch (e: Exception) {

                if (!SessionManager.sesionIniciada()) {

                    Navegacion.irLogin(this@MainActivity)

                } else {

                    mostrarError(
                        e.message ?: "Ocurrió un error."
                    )
                }

            } finally {

                mostrarCarga(false)
            }
        }
    }

    private fun mostrarDashboard(
        dashboard: DashboardDto
    ) {

        mostrarSaldos(dashboard)

        mostrarResumen(dashboard)

        mostrarMovimientos(
            binding.contenedorProximas,
            dashboard.proximas,
            "No tienes transacciones próximas."
        )

        mostrarMovimientos(
            binding.contenedorUltimas,
            dashboard.ultimas,
            "No tienes transacciones registradas."
        )
    }

    private fun mostrarSaldos(
        dashboard: DashboardDto
    ) {

        val contenedor = binding.contenedorSaldos

        contenedor.removeAllViews()

        if (dashboard.saldos.isEmpty()) {

            agregarTexto(
                contenedor,
                "No tienes cuentas registradas."
            )

            return
        }

        // Agrupar los saldos por moneda.

        val grupos = dashboard.saldos.groupBy {
            it.codigoMoneda
        }

        grupos.forEach { (moneda, cuentas) ->

            val total = cuentas.sumOf {
                it.saldo
            }

            agregarTexto(
                contenedor,
                "$moneda: ${
                    FormatoMoneda.formatear(
                        total,
                        cuentas.first().simboloMoneda
                    )
                }",
                R.color.bf_green_dark,
                22f,
                true
            )

            cuentas.forEach { cuenta ->

                agregarTexto(
                    contenedor,
                    "${cuenta.nombre}: ${
                        FormatoMoneda.formatear(
                            cuenta.saldo,
                            cuenta.simboloMoneda
                        )
                    }"
                )
            }

            agregarSeparador(contenedor)
        }
    }

    private fun mostrarResumen(
        dashboard: DashboardDto
    ) {

        val ingresos = dashboard.semanas.sumOf {
            it.ingresos
        }

        val gastos = dashboard.semanas.sumOf {
            it.gastos
        }

        binding.txtIngresos.text =
            FormatoMoneda.formatear(ingresos)

        binding.txtGastos.text =
            FormatoMoneda.formatear(gastos)

        binding.graficoSemanal.actualizarDatos(
            dashboard.semanas
        )
    }

    private fun mostrarMovimientos(
        contenedor: LinearLayout,
        movimientos: List<MovimientoDto>,
        mensajeVacio: String
    ) {

        contenedor.removeAllViews()

        if (movimientos.isEmpty()) {

            agregarTexto(
                contenedor,
                mensajeVacio
            )

            return
        }

        movimientos.forEach { movimiento ->

            val color = if (movimiento.esIngreso) {
                R.color.bf_green_dark
            } else {
                R.color.bf_error
            }

            val signo = if (movimiento.esIngreso) {
                "+"
            } else {
                "-"
            }

            agregarTexto(
                contenedor,
                movimiento.nombre,
                R.color.bf_navy,
                16f,
                true
            )

            agregarTexto(
                contenedor,
                "$signo ${
                    FormatoMoneda.formatear(
                        movimiento.monto.abs()
                    )
                }",
                color,
                18f,
                true
            )

            agregarTexto(
                contenedor,
                "${movimiento.tipo} | ${movimiento.estado}"
            )

            agregarTexto(
                contenedor,
                movimiento.fecha.take(10)
            )

            movimiento.cuenta?.let {

                agregarTexto(
                    contenedor,
                    "Cuenta: $it"
                )
            }

            agregarSeparador(contenedor)
        }
    }

    private fun agregarTexto(
        contenedor: LinearLayout,
        contenido: String,
        color: Int = R.color.bf_text_secondary,
        tamano: Float = 14f,
        negrita: Boolean = false
    ) {

        val texto = TextView(this).apply {

            text = contenido

            textSize = tamano

            setTextColor(
                ContextCompat.getColor(
                    this@MainActivity,
                    color
                )
            )

            setPadding(
                0,
                dp(4),
                0,
                dp(4)
            )

            if (negrita) {

                setTypeface(
                    typeface,
                    Typeface.BOLD
                )
            }
        }

        contenedor.addView(texto)
    }

    private fun agregarSeparador(
        contenedor: LinearLayout
    ) {

        val separador = View(this)

        val parametros = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            dp(1)
        )

        parametros.setMargins(
            0,
            dp(8),
            0,
            dp(8)
        )

        separador.layoutParams = parametros

        separador.setBackgroundColor(
            ContextCompat.getColor(
                this,
                R.color.bf_border
            )
        )

        contenedor.addView(separador)
    }

    private fun mostrarCarga(cargando: Boolean) {

        binding.progresoDashboard.visibility =
            if (cargando) {
                View.VISIBLE
            } else {
                View.GONE
            }
    }

    private fun mostrarError(mensaje: String) {

        binding.txtErrorDashboard.text = mensaje

        binding.txtErrorDashboard.visibility =
            View.VISIBLE
    }

    private fun mostrarPendiente(modulo: String) {

        Toast.makeText(
            this,
            "$modulo estará disponible próximamente.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun confirmarCerrarSesion() {

        MaterialAlertDialogBuilder(this)
            .setTitle("Cerrar sesión")
            .setMessage(
                "¿Estás segura de que deseas cerrar sesión?"
            )
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Cerrar sesión") { _, _ ->

                trabajoCarga?.cancel()

                Navegacion.cerrarSesion(this)
            }
            .show()
    }

    private fun dp(valor: Int): Int {

        return (
                valor * resources.displayMetrics.density
                ).toInt()
    }
}