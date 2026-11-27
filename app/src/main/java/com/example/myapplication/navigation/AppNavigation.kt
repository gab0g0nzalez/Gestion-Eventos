package com.example.myapplication.navigation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.example.myapplication.data.remote.ApiConfig
import com.example.myapplication.ui.screens.EventosExternosScreen
import com.example.myapplication.ui.screens.PostScreen
import com.example.myapplication.ui.screen.ActivacionesScreen
import com.example.myapplication.viewmodel.EventosExternosViewModel
import com.example.myapplication.viewmodel.PostViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.data.Repositorio
import com.example.myapplication.ui.screen.AlertasScreen
import com.example.myapplication.ui.screen.ContactoFormScreen
import com.example.myapplication.ui.screen.ContactosScreen
import com.example.myapplication.ui.screen.EventoFormScreen
import com.example.myapplication.ui.screen.EventosScreen
import com.example.myapplication.ui.screen.InicioScreen
import com.example.myapplication.ui.screen.LoginScreen
import com.example.myapplication.ui.screen.OportunidadDetalleScreen
import com.example.myapplication.ui.screen.OportunidadFormScreen
import com.example.myapplication.ui.screen.OportunidadesScreen
import com.example.myapplication.ui.screen.OrganizacionFormScreen
import com.example.myapplication.ui.screen.OrganizacionesScreen
import com.example.myapplication.ui.screen.PerfilScreen
import com.example.myapplication.ui.screen.QrScannerScreen
import com.example.myapplication.ui.screen.RegistroScreen
import com.example.myapplication.ui.screen.ResumenScreen
import com.example.myapplication.viewmodel.UsuarioViewModel
import com.example.myapplication.viewmodel.AuthViewModel
import com.example.myapplication.viewmodel.CatalogoViewModel
import com.example.myapplication.viewmodel.Fabrica
import com.example.myapplication.viewmodel.HomeViewModel
import com.example.myapplication.viewmodel.OportunidadViewModel
import com.example.myapplication.viewmodel.QrViewModel

@Composable
fun AppNavigation() {
    val contexto = LocalContext.current
    val repo = remember { Repositorio.obtener(contexto) }
    val fabrica = remember { Fabrica(repo) }

    // Control del permiso de cámara
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // true cuando el usuario negó el permiso; en ese caso Android ya no muestra el diálogo
    var permisoRechazado by remember { mutableStateOf(false) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        permisoRechazado = !isGranted
        if (isGranted) {
            Toast.makeText(contexto, "Permiso de cámara concedido", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(contexto, "Se necesita permiso de cámara para escanear QR", Toast.LENGTH_LONG).show()
        }
    }

    // Al volver de Ajustes del sistema, vuelve a comprobar el permiso
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                hasCameraPermission = ContextCompat.checkSelfPermission(
                    contexto,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observador) }
    }

    fun abrirAjustesApp() {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", contexto.packageName, null)
        )
        contexto.startActivity(intent)
    }

    // ViewModels principales
    val authVm: AuthViewModel = viewModel(factory = fabrica)
    val homeVm: HomeViewModel = viewModel(factory = fabrica)
    val opVm: OportunidadViewModel = viewModel(factory = fabrica)
    val catVm: CatalogoViewModel = viewModel(factory = fabrica)

    // Si QrViewModel necesita la fábrica, reemplaza viewModel() por viewModel(factory = fabrica)
    val qrViewModel: QrViewModel = viewModel()
    val postVm: PostViewModel = viewModel()
    val eventosExternosVm: EventosExternosViewModel = viewModel()

    // Guía 11: aquí creamos el ViewModel del formulario una sola vez y lo compartimos entre las pantallas
    val usuarioViewModel: UsuarioViewModel = viewModel()

    val usuario by authVm.usuario.collectAsState()
    val nav = rememberNavController()

    // Sincronización casi en tiempo real: al abrir la app y luego cada pocos segundos mientras esté visible.
    LaunchedEffect(Unit) {
        repo.sembrarSiVacio() // usuarios de demostración listos desde el primer arranque
        while (isActive) {
            repo.sincronizar()
            delay(ApiConfig.INTERVALO_SINCRONIZACION_MS)
        }
    }

    // Errores de red o del servidor al guardar, editar o eliminar
    LaunchedEffect(Unit) {
        repo.mensajes.collect { Toast.makeText(contexto, it, Toast.LENGTH_LONG).show() }
    }

    fun ir(ruta: String) {
        nav.navigate(ruta) {
            popUpTo(Rutas.INICIO) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun irAInicioTrasIngresar() {
        nav.navigate(Rutas.INICIO) {
            popUpTo(Rutas.LOGIN) { inclusive = true }
        }
    }

    NavHost(
        navController = nav,
        startDestination = if (repo.sesionIniciada()) Rutas.INICIO else Rutas.LOGIN
    ) {
        composable(Rutas.LOGIN) {
            val ui by authVm.ui.collectAsState()
            LoginScreen(
                ui = ui,
                onEditar = authVm::editar,
                onIngresar = { authVm.iniciarSesion { irAInicioTrasIngresar() } },
                onIrRegistro = {
                    authVm.limpiarErrores()
                    nav.navigate(Rutas.REGISTRO)
                }
            )
        }
        composable(Rutas.REGISTRO) {
            RegistroScreen(nav, usuarioViewModel)
        }
        composable(Rutas.RESUMEN) {
            val ui by authVm.ui.collectAsState()
            val datos by usuarioViewModel.estado.collectAsState()
            ResumenScreen(
                viewModel = usuarioViewModel,
                onConfirmar = {
                    authVm.registrar(datos.nombre, datos.correo, datos.clave, datos.area, datos.direccion) {
                        usuarioViewModel.reiniciar()
                        irAInicioTrasIngresar()
                    }
                },
                onCorregir = {
                    authVm.limpiarErrores()
                    nav.popBackStack()
                },
                error = ui.registroError,
                cargando = ui.cargando
            )
        }

        composable(Rutas.INICIO) {
            InicioScreen(
                homeVm = homeVm,
                usuario = usuario,
                rutaActual = Rutas.INICIO,
                onNavegar = ::ir,
                onNuevaOportunidad = { nav.navigate(Rutas.formularioOportunidad(0)) }
            )
        }
        composable(Rutas.OPORTUNIDADES) {
            OportunidadesScreen(
                opVm = opVm,
                catVm = catVm,
                rutaActual = Rutas.OPORTUNIDADES,
                onNavegar = ::ir,
                onAbrir = { nav.navigate(Rutas.oportunidad(it)) },
                onNueva = { nav.navigate(Rutas.formularioOportunidad(0)) }
            )
        }
        composable(
            Rutas.OPORTUNIDAD,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            val qrContent by entrada.savedStateHandle
                .getStateFlow<String?>("qr_content", null)
                .collectAsState()

            OportunidadDetalleScreen(
                id = entrada.arguments?.getLong("id") ?: 0L,
                qrContent = qrContent,
                onQrContentConsumed = { entrada.savedStateHandle["qr_content"] = null },
                opVm = opVm,
                catVm = catVm,
                perfil = usuario?.perfil,
                onAtras = { nav.popBackStack() },
                onEditar = { nav.navigate(Rutas.formularioOportunidad(it)) }
            )
        }
        composable(
            Rutas.FORMULARIO_OPORTUNIDAD,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entrada ->
            val qrContent by entrada.savedStateHandle
                .getStateFlow<String?>("qr_content", null)
                .collectAsState()
            OportunidadFormScreen(
                id = entrada.arguments?.getLong("id") ?: 0L,
                qrContent = qrContent,
                onQrContentConsumed = { entrada.savedStateHandle["qr_content"] = null },
                opVm = opVm,
                catVm = catVm,
                onGuardado = { nuevoId ->
                    nav.navigate(Rutas.oportunidad(nuevoId)) {
                        popUpTo(Rutas.FORMULARIO_OPORTUNIDAD) { inclusive = true }
                    }
                },
                onVolver = { nav.popBackStack() },
                onAbrirEscaner = { nav.navigate(Rutas.QR) }
            )
        }

        composable(Rutas.EVENTOS) {
            EventosScreen(
                catVm = catVm,
                onAtras = { nav.popBackStack() },
                onNuevo = { nav.navigate(Rutas.formularioEvento(0)) },
                onEditar = { nav.navigate(Rutas.formularioEvento(it)) }
            )
        }
        composable(Rutas.EVENTO_FORM, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entrada ->
            EventoFormScreen(
                catVm = catVm,
                id = entrada.arguments?.getLong("id") ?: 0L,
                onGuardado = { nav.popBackStack() },
                onAtras = { nav.popBackStack() }
            )
        }
        composable(Rutas.ORGANIZACIONES) {
            OrganizacionesScreen(
                catVm = catVm,
                onAtras = { nav.popBackStack() },
                onNuevo = { nav.navigate(Rutas.formularioOrganizacion(0)) },
                onEditar = { nav.navigate(Rutas.formularioOrganizacion(it)) }
            )
        }
        composable(Rutas.ORGANIZACION_FORM, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entrada ->
            OrganizacionFormScreen(
                catVm = catVm,
                id = entrada.arguments?.getLong("id") ?: 0L,
                onGuardado = { nav.popBackStack() },
                onAtras = { nav.popBackStack() }
            )
        }
        composable(Rutas.CONTACTOS) {
            ContactosScreen(
                catVm = catVm,
                onAtras = { nav.popBackStack() },
                onNuevo = { nav.navigate(Rutas.formularioContacto(0)) },
                onEditar = { nav.navigate(Rutas.formularioContacto(it)) }
            )
        }
        composable(Rutas.CONTACTO_FORM, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entrada ->
            ContactoFormScreen(
                catVm = catVm,
                id = entrada.arguments?.getLong("id") ?: 0L,
                onGuardado = { nav.popBackStack() },
                onAtras = { nav.popBackStack() }
            )
        }
        composable(Rutas.ACTIVACIONES) {
            ActivacionesScreen(
                homeVm = homeVm,
                onAtras = { nav.popBackStack() },
                onAbrir = { nav.navigate(Rutas.oportunidad(it)) }
            )
        }
        composable(Rutas.EVENTOS_EXTERNOS) {
            EventosExternosScreen(viewModel = eventosExternosVm, onAtras = { nav.popBackStack() })
        }
        composable(Rutas.NOVEDADES) {
            PostScreen(viewModel = postVm, onAtras = { nav.popBackStack() })
        }

        composable(Rutas.ALERTAS) {
            AlertasScreen(
                homeVm = homeVm,
                rutaActual = Rutas.ALERTAS,
                onNavegar = ::ir,
                onAbrir = { nav.navigate(Rutas.oportunidad(it)) }
            )
        }
        composable(Rutas.PERFIL) {
            PerfilScreen(
                usuario = usuario,
                rutaActual = Rutas.PERFIL,
                onNavegar = ::ir,
                onCerrarSesion = {
                    authVm.cerrarSesion {
                        nav.navigate(Rutas.LOGIN) {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(Rutas.QR) {
            QrScannerScreen(
                viewModel = qrViewModel,
                onQrRead = { content ->
                    nav.previousBackStackEntry?.savedStateHandle?.set("qr_content", content)
                    nav.popBackStack()
                },
                hasCameraPermission = hasCameraPermission,
                permisoRechazado = permisoRechazado,
                onRequestPermission = {
                    requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onAbrirAjustes = { abrirAjustesApp() }
            )
        }
    }
}