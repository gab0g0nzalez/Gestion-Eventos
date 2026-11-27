package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.Post
import com.example.myapplication.ui.components.CampoTexto
import com.example.myapplication.ui.components.ConfirmarEliminacion
import com.example.myapplication.ui.components.PantallaSecundaria
import com.example.myapplication.viewmodel.PostViewModel

/**
 * Novedades: publicaciones de una API pública externa (JSONPlaceholder), consumida con Retrofit.
 * Es independiente de los datos propios: no se guarda en Room ni en los microservicios.
 */
@Composable
fun PostScreen(viewModel: PostViewModel, onAtras: () -> Unit = {}) {
    // Observamos el flujo de datos del ViewModel
    val posts by viewModel.postList.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()

    var editando by remember { mutableStateOf<Post?>(null) }
    var formularioAbierto by remember { mutableStateOf(false) }
    var aEliminar by remember { mutableStateOf<Post?>(null) }
    var titulo by remember { mutableStateOf("") }
    var cuerpo by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.fetchPosts() }

    PantallaSecundaria(titulo = "Listado de Posts", onAtras = onAtras) { padding ->
        aEliminar?.let { post ->
            ConfirmarEliminacion(
                titulo = "Eliminar post",
                mensaje = "¿Eliminar \"${post.title}\"? (la API externa solo simula la eliminación)",
                onConfirmar = {
                    viewModel.eliminarPost(post)
                    aEliminar = null
                },
                onCancelar = { aEliminar = null }
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Datos de una API pública externa (jsonplaceholder.typicode.com). " +
                        "No forman parte de los datos de la empresa.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = {
                        editando = null; titulo = ""; cuerpo = ""; formularioAbierto = !formularioAbierto
                    }) { Text("Nuevo post") }
                    OutlinedButton(onClick = { viewModel.fetchPosts() }) { Text("Actualizar") }
                }
            }
            if (formularioAbierto) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (editando == null) "Nuevo post" else "Editar post", style = MaterialTheme.typography.titleMedium)
                            CampoTexto("Título", titulo, { titulo = it })
                            CampoTexto("Contenido", cuerpo, { cuerpo = it }, lineas = 3)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    val post = editando
                                    val aceptado = if (post == null) viewModel.crearPost(titulo, cuerpo)
                                    else viewModel.editarPost(post, titulo, cuerpo)
                                    if (aceptado) {
                                        formularioAbierto = false; editando = null; titulo = ""; cuerpo = ""
                                    }
                                }) { Text("Guardar post") }
                                TextButton(onClick = { formularioAbierto = false; editando = null }) { Text("Cancelar") }
                            }
                        }
                    }
                }
            }
            error?.let { mensaje ->
                item { Text(mensaje, color = MaterialTheme.colorScheme.error) }
            }
            if (cargando) {
                item { Text("Cargando posts…") }
            } else if (posts.isEmpty() && error == null) {
                item { Text("Sin posts para mostrar.") }
            }
            items(posts) { post ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(text = "Título: ${post.title}", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = post.body, style = MaterialTheme.typography.bodyMedium)
                        Row {
                            TextButton(onClick = {
                                editando = post; titulo = post.title; cuerpo = post.body; formularioAbierto = true
                            }) { Text("Editar") }
                            TextButton(onClick = { aEliminar = post }) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }
}
