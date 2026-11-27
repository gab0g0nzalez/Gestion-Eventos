package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Fila de la lista de oportunidades, con datos del evento, la organización y el responsable. */
data class OportunidadResumen(
    val id: Long,
    val nombre: String,
    val tipo: TipoOportunidad,
    val estado: EstadoOportunidad,
    val prioridad: Prioridad,
    val fechaDeteccion: String,
    val responsableId: Long?,
    val responsableNombre: String?,
    val eventoNombre: String?,
    val eventoFecha: String?,
    val eventoComuna: String?,
    val eventoRegion: String?,
    val organizacionNombre: String?,
    val fechaUltimaActualizacion: String
)

private const val SQL_RESUMEN = """
SELECT o.id AS id, o.nombre AS nombre, o.tipo AS tipo, o.estado AS estado,
       o.prioridad AS prioridad, o.fechaDeteccion AS fechaDeteccion,
       o.responsableId AS responsableId, u.nombre AS responsableNombre,
       e.nombre AS eventoNombre, e.fechaInicio AS eventoFecha,
       e.comuna AS eventoComuna, e.region AS eventoRegion,
       org.nombre AS organizacionNombre,
       o.fechaUltimaActualizacion AS fechaUltimaActualizacion
FROM oportunidades o
LEFT JOIN usuarios u ON u.id = o.responsableId
LEFT JOIN eventos e ON e.id = o.eventoId
LEFT JOIN organizaciones org ON org.id = o.organizacionId
ORDER BY o.fechaUltimaActualizacion DESC
"""

@Dao
interface AppDao {

    // ---------- Lectura (la UI observa estos flujos; los datos vienen de los microservicios) ----------

    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun observarUsuario(id: Long): Flow<UsuarioEntity?>

    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contarUsuarios(): Int

    @Query("SELECT COUNT(*) FROM oportunidades")
    suspend fun contarOportunidades(): Int

    @Query("SELECT * FROM usuarios ORDER BY nombre")
    fun observarUsuarios(): Flow<List<UsuarioEntity>>

    @Query("SELECT * FROM eventos WHERE id = :id")
    suspend fun obtenerEvento(id: Long): EventoEntity?

    @Query("SELECT * FROM eventos ORDER BY fechaInicio")
    fun observarEventos(): Flow<List<EventoEntity>>

    @Query("SELECT * FROM organizaciones ORDER BY nombre")
    fun observarOrganizaciones(): Flow<List<OrganizacionEntity>>

    @Query("SELECT * FROM contactos ORDER BY nombre")
    fun observarContactos(): Flow<List<ContactoEntity>>

    @Query("SELECT * FROM oportunidades WHERE id = :id")
    suspend fun obtenerOportunidad(id: Long): OportunidadEntity?

    @Query("SELECT * FROM oportunidades WHERE id = :id")
    fun observarOportunidad(id: Long): Flow<OportunidadEntity?>

    @Query("SELECT * FROM oportunidades")
    fun observarTodasOportunidades(): Flow<List<OportunidadEntity>>

    @Query(SQL_RESUMEN)
    fun observarResumen(): Flow<List<OportunidadResumen>>

    @Query("SELECT * FROM seguimientos WHERE oportunidadId = :oportunidadId ORDER BY fecha DESC, hora DESC")
    fun observarSeguimientos(oportunidadId: Long): Flow<List<SeguimientoEntity>>

    @Query("SELECT * FROM seguimientos")
    fun observarTodosSeguimientos(): Flow<List<SeguimientoEntity>>

    @Query("SELECT * FROM propuestas WHERE oportunidadId = :oportunidadId ORDER BY fechaEnvio DESC")
    fun observarPropuestas(oportunidadId: Long): Flow<List<PropuestaEntity>>

    @Query("SELECT * FROM propuestas")
    fun observarTodasPropuestas(): Flow<List<PropuestaEntity>>

    @Query("SELECT * FROM historial WHERE oportunidadId = :oportunidadId ORDER BY id DESC")
    fun observarHistorial(oportunidadId: Long): Flow<List<HistorialEntity>>

    @Query("SELECT * FROM resultados WHERE oportunidadId = :oportunidadId")
    fun observarResultado(oportunidadId: Long): Flow<ResultadoEntity?>

    @Query("SELECT * FROM evidencias WHERE oportunidadId = :oportunidadId ORDER BY id DESC")
    fun observarEvidencias(oportunidadId: Long): Flow<List<EvidenciaEntity>>

    // ---------- Escritura: solo la caché local; la fuente de verdad es el servidor ----------

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarUsuarios(items: List<UsuarioEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarOrganizaciones(items: List<OrganizacionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarEventos(items: List<EventoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarContactos(items: List<ContactoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarOportunidades(items: List<OportunidadEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarSeguimientos(items: List<SeguimientoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarPropuestas(items: List<PropuestaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarHistorial(items: List<HistorialEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarResultados(items: List<ResultadoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cargarEvidencias(items: List<EvidenciaEntity>)

    @Query("DELETE FROM evidencias")
    suspend fun vaciarEvidencias()

    @Query("DELETE FROM usuarios")
    suspend fun vaciarUsuarios()

    @Query("DELETE FROM organizaciones")
    suspend fun vaciarOrganizaciones()

    @Query("DELETE FROM eventos")
    suspend fun vaciarEventos()

    @Query("DELETE FROM contactos")
    suspend fun vaciarContactos()

    @Query("DELETE FROM oportunidades")
    suspend fun vaciarOportunidades()

    @Query("DELETE FROM seguimientos")
    suspend fun vaciarSeguimientos()

    @Query("DELETE FROM propuestas")
    suspend fun vaciarPropuestas()

    @Query("DELETE FROM historial")
    suspend fun vaciarHistorial()

    @Query("DELETE FROM resultados")
    suspend fun vaciarResultados()

    // Cada microservicio reemplaza solo sus propias tablas: si uno está caído, los demás datos se actualizan igual.

    @Transaction
    suspend fun reemplazarUsuarios(usuarios: List<UsuarioEntity>) {
        vaciarUsuarios(); cargarUsuarios(usuarios)
    }

    /** eventos-service: organizaciones, eventos y contactos. */
    @Transaction
    suspend fun reemplazarCatalogo(
        organizaciones: List<OrganizacionEntity>,
        eventos: List<EventoEntity>,
        contactos: List<ContactoEntity>
    ) {
        vaciarOrganizaciones(); cargarOrganizaciones(organizaciones)
        vaciarEventos(); cargarEventos(eventos)
        vaciarContactos(); cargarContactos(contactos)
    }

    /** oportunidades-service: oportunidades y todo lo que cuelga de ellas. */
    @Transaction
    suspend fun reemplazarGestion(
        oportunidades: List<OportunidadEntity>,
        seguimientos: List<SeguimientoEntity>,
        propuestas: List<PropuestaEntity>,
        historial: List<HistorialEntity>,
        resultados: List<ResultadoEntity>,
        evidencias: List<EvidenciaEntity>
    ) {
        vaciarOportunidades(); cargarOportunidades(oportunidades)
        vaciarSeguimientos(); cargarSeguimientos(seguimientos)
        vaciarPropuestas(); cargarPropuestas(propuestas)
        vaciarHistorial(); cargarHistorial(historial)
        vaciarResultados(); cargarResultados(resultados)
        vaciarEvidencias(); cargarEvidencias(evidencias)
    }
}
