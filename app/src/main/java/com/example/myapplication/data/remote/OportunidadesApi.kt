package com.example.myapplication.data.remote

import com.example.myapplication.data.EstadoOportunidad
import com.example.myapplication.data.HistorialEntity
import com.example.myapplication.data.OportunidadEntity
import com.example.myapplication.data.Prioridad
import com.example.myapplication.data.PropuestaEntity
import com.example.myapplication.data.ResultadoEntity
import com.example.myapplication.data.SeguimientoEntity
import okhttp3.MultipartBody
import com.example.myapplication.data.EvidenciaEntity
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * oportunidades-service (puerto 8083). El parámetro usuarioId identifica quién hizo el cambio
 * para que el servidor lo deje en el historial de auditoría.
 */
interface OportunidadesApi {

    @GET("api/oportunidades")
    suspend fun oportunidades(): List<OportunidadEntity>

    @POST("api/oportunidades")
    suspend fun crear(@Body oportunidad: OportunidadEntity, @Query("usuarioId") usuarioId: Long?): OportunidadEntity

    @PUT("api/oportunidades/{id}")
    suspend fun actualizar(
        @Path("id") id: Long,
        @Body oportunidad: OportunidadEntity,
        @Query("usuarioId") usuarioId: Long?
    ): OportunidadEntity

    @DELETE("api/oportunidades/{id}")
    suspend fun eliminar(@Path("id") id: Long)

    @PATCH("api/oportunidades/{id}/estado")
    suspend fun cambiarEstado(
        @Path("id") id: Long,
        @Query("estado") estado: EstadoOportunidad,
        @Query("usuarioId") usuarioId: Long?
    ): OportunidadEntity

    @PATCH("api/oportunidades/{id}/prioridad")
    suspend fun cambiarPrioridad(
        @Path("id") id: Long,
        @Query("prioridad") prioridad: Prioridad,
        @Query("usuarioId") usuarioId: Long?
    ): OportunidadEntity

    /** Con responsableId nulo la oportunidad queda sin responsable. */
    @PATCH("api/oportunidades/{id}/responsable")
    suspend fun asignarResponsable(
        @Path("id") id: Long,
        @Query("responsableId") responsableId: Long?,
        @Query("usuarioId") usuarioId: Long?
    ): OportunidadEntity

    @POST("api/oportunidades/{id}/seguimientos")
    suspend fun registrarSeguimiento(
        @Path("id") id: Long,
        @Body seguimiento: SeguimientoEntity,
        @Query("usuarioId") usuarioId: Long?
    ): SeguimientoEntity

    @POST("api/oportunidades/{id}/propuestas")
    suspend fun registrarPropuesta(
        @Path("id") id: Long,
        @Body propuesta: PropuestaEntity,
        @Query("usuarioId") usuarioId: Long?
    ): PropuestaEntity

    @PATCH("api/propuestas/{id}/respuesta")
    suspend fun responderPropuesta(
        @Path("id") id: Long,
        @Body respuesta: RespuestaRequest,
        @Query("usuarioId") usuarioId: Long?
    ): PropuestaEntity

    @PUT("api/oportunidades/{id}/resultado")
    suspend fun guardarResultado(
        @Path("id") id: Long,
        @Body resultado: ResultadoEntity,
        @Query("usuarioId") usuarioId: Long?
    ): ResultadoEntity

    @GET("api/seguimientos")
    suspend fun seguimientos(): List<SeguimientoEntity>

    @GET("api/propuestas")
    suspend fun propuestas(): List<PropuestaEntity>

    @GET("api/historial")
    suspend fun historial(): List<HistorialEntity>

    @GET("api/resultados")
    suspend fun resultados(): List<ResultadoEntity>

    @GET("api/evidencias")
    suspend fun evidencias(): List<EvidenciaEntity>

    /** Sube una foto o documento (multipart, campo "archivo"). */
    @Multipart
    @POST("api/oportunidades/{id}/evidencias")
    suspend fun subirEvidencia(
        @Path("id") id: Long,
        @Part archivo: MultipartBody.Part,
        @Query("usuarioId") usuarioId: Long?
    ): EvidenciaEntity

    @DELETE("api/evidencias/{id}")
    suspend fun eliminarEvidencia(@Path("id") id: Long, @Query("usuarioId") usuarioId: Long?)
}
