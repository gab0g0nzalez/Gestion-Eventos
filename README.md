# Gestión de eventos – App Android + microservicios Spring Boot

Proyecto DSY1105 (Duoc UC). Contiene:

- `microservicios/` – 3 microservicios Spring Boot (Java 17, Maven) con base de datos y CRUD.
- `android/` – app Kotlin + Compose (MVVM) integrada a los microservicios con Retrofit, más el consumo de una API externa (JSONPlaceholder) y pruebas unitarias.

> **Estado honesto:** este código se escribió sin acceso a internet, por lo que **no se compiló ni se ejecutó** (ni Maven, ni Gradle, ni las pruebas). Probablemente haya que corregir algún detalle menor al abrirlo. La cobertura ≥ 80 % está diseñada, pero **no está medida**: ejecute `jacocoVerificarCobertura` para confirmarla.

## 1. Microservicios

| Servicio | Puerto | Endpoints principales |
|---|---|---|
| usuarios-service | 8081 | `POST /api/auth/registro`, `POST /api/auth/login`, `GET/POST/PUT/DELETE /api/usuarios` |
| eventos-service | 8082 | `/api/organizaciones`, `/api/eventos`, `/api/contactos` (CRUD), `PATCH /api/contactos/{id}/ultimo-contacto` |
| oportunidades-service | 8083 | `/api/oportunidades` (CRUD), evidencias: `POST /api/oportunidades/{id}/evidencias` (multipart, campo `archivo`, máx. 10 MB), `GET /api/evidencias`, `GET /api/evidencias/{id}/archivo`, `DELETE /api/evidencias/{id}`, `PATCH …/estado\|prioridad\|responsable`, `POST …/seguimientos\|propuestas`, `PUT …/resultado`, `GET /api/seguimientos\|propuestas\|historial\|resultados` |

- Base de datos activa por defecto: **H2 en archivo** (`./data/…`, consola en `/h2-console`), sin instalar nada.
- MySQL opcional: `docker compose up -d` y arrancar con el perfil `mysql`.
- Validación con Bean Validation, errores en formato `{"mensaje": "...", "detalles": {...}}`.
- Eliminar un evento/organización/contacto con oportunidades asociadas responde **409** (la app muestra el motivo).
- Datos de ejemplo se cargan al primer arranque. Cuentas de prueba (clave `123456`): `comercial@ejemplo.com`, `supervisor@ejemplo.com`, `marketing@ejemplo.com`. La app también las trae en `SeedData.kt`: se cargan al primer arranque y permiten ingresar aunque el servidor no responda. `SeedData.kt` también carga datos locales de ejemplo (4 organizaciones, 4 contactos, 5 eventos, 6 oportunidades con seguimientos, propuestas e historial) para probar sin servidor; al conectarse con los microservicios, la sincronización los reemplaza por los del servidor.

Arranque (requiere JDK 17+ y Maven):

```bash
cd microservicios
./iniciar-servicios.sh          # Windows: iniciar-servicios.bat
# o uno a uno:  mvn -pl usuarios-service spring-boot:run
mvn test                         # pruebas de integración de cada servicio
```

## 2. App Android

1. Abra la carpeta `android/` en Android Studio y sincronice Gradle.
2. Con los microservicios activos, ejecute en el **emulador** (usa `10.0.2.2`).
3. En un **celular físico** cambie `HOST` en `data/remote/ApiConfig.kt` por la IP del computador (misma WiFi).

Funcionamiento:
- El servidor es la fuente de verdad; Room es una caché que la UI observa. Se refresca tras cada escritura y cada 10 s (casi tiempo real).
- CRUD desde la interfaz: oportunidades, eventos, organizaciones, contactos (crear/editar/eliminar), seguimientos, propuestas, resultados.
- Si el servidor falla se muestra un mensaje y se conserva lo ya cargado.
- **API externa (Guía 14):** Inicio → «Novedades (posts públicos)». Usa Retrofit contra JSONPlaceholder; vive solo en memoria y no toca Room ni los microservicios. JSONPlaceholder *simula* las escrituras (no guarda).
- El tráfico HTTP sin cifrar (`usesCleartextTraffic`) es solo para desarrollo; en producción use HTTPS.

### Flujo del caso 007D (diagrama)
- **Login** con usuario y clave ficticios → según el **perfil** la pantalla de inicio muestra:
  1. *Ejecutivo comercial*: registrar oportunidad (evento, fecha y comuna, organización, contacto, público esperado, prioridad) → gestiones y propuestas (seguimientos con próxima acción, propuestas).
  2. *Supervisor comercial*: lista con filtros, detalle e historial → supervisión y prioridades (ajustar prioridad, reasignar responsable, panel de carga por responsable).
  3. *Gestión de activaciones* (módulo, disponible para todos los perfiles): confirmar participación, registrar condiciones (espacios, fechas, costo, requisitos), asignar responsable, adjuntar evidencias (foto/documento, se guardan en el servidor) → registrar resultados, evaluación y cerrar la oportunidad.
- *Marketing* solo consulta y usa el módulo de activaciones.
- Estados: evento identificado → contacto pendiente → contacto realizado → propuesta enviada → en espera de respuesta → participación confirmada / descartada (más algunos estados adicionales).
- **API REST opcional**: «Catálogo de eventos externos» (ID, nombre, fecha, comuna, organización) con Retrofit sobre JSONPlaceholder; las fechas son ficticias. Solo consulta.
- Room guarda oportunidades, eventos, organizaciones, contactos, historial de cambios, seguimientos/gestiones, propuestas, resultados y evidencias.

### Formulario de registro (Guía 11)
Implementado como en la guía: `model/UsuarioUiState` y `UsuarioErrores`, `viewmodel/UsuarioViewModel` (StateFlow + `validarFormulario()`), `RegistroScreen(navController, viewModel)` y `ResumenScreen(viewModel)`. `AppNavigation` crea un único `UsuarioViewModel` con `viewModel()` y lo comparte; las rutas son `"registro"` y `"resumen"`, y `MainActivity` envuelve la navegación en un `Scaffold`.
Diferencias necesarias: se agregó el campo **Área** (el servicio de usuarios lo exige), la «dirección» se guarda como `zona`, y el resumen tiene un botón «Confirmar y crear cuenta» que envía los datos a usuarios-service.

## 3. Pruebas (Guía 15)

Unitarias (Kotest + MockK + coroutines-test, JUnit Platform) en `android/app/src/test`: validaciones, fechas, alertas, indicadores, filtros, `Repositorio`, `ErroresRed`, `PostRepository`, y los ViewModels (`Auth`, `Home`, `Oportunidad`, `Catalogo`, `Post`, `Fabrica`).
UI (Compose) en `androidTest`: `PostScreenTest`, `EventosScreenTest`.

```bash
cd android
./gradlew testDebugUnitTest            # pruebas unitarias
./gradlew jacocoReporteUnitario        # informe HTML en app/build/reports/jacoco/
./gradlew jacocoVerificarCobertura     # falla si la cobertura de líneas < 80 %
./gradlew connectedDebugAndroidTest    # pruebas de UI (emulador/dispositivo)
```

La cobertura se mide sobre la lógica (dominio, ViewModel, repositorios, errores/DTOs de red), no sobre la UI Compose. `QrViewModel` (LiveData) no tiene prueba propia.

## 4. Pasos manuales de la guía (los hace usted)

- GitHub: `git add . && git commit -m "Creación de unit test" && git push`.
- Trello: tablero con listas *Por hacer / En curso / Finalizado* y tarjetas de las tareas.

### Si las pruebas fallan con `NoClassDefFoundError: io.mockk.impl.JvmMockKGateway`
MockK 1.13.x no funciona con JDK recientes (21+), que es el que trae Android Studio. El proyecto usa MockK 1.14.5. Después de actualizar: *File → Sync Project with Gradle Files* y luego *Build → Clean Project*. Si persiste, en *Settings → Build Tools → Gradle → Gradle JDK* elija JDK 17.

## Si la app no muestra datos
1. Abra `http://localhost:8081/`, `:8082/` y `:8083/` en el navegador del computador: cada servicio responde `{"servicio":..., "estado":"activo"}`. Pruebe también `http://localhost:8082/api/eventos` y `http://localhost:8083/api/oportunidades`.
2. En el **emulador** la app usa `10.0.2.2` (el computador). En un **celular físico** cambie `HOST` en `data/remote/ApiConfig.kt` por la IP del computador (misma WiFi) y permita los puertos 8081-8083 en el firewall de Windows.
3. Si un servicio no responde, la pantalla de inicio muestra un aviso rojo con el servicio y el motivo; los datos de los otros servicios se siguen actualizando.
4. Los datos de ejemplo locales se cargan al abrir la app cuando no hay oportunidades guardadas. Si aun así no aparecen, desinstale la app o borre sus datos.

## Compatibilidad: Pixel 7 con Android 14 (API 34)

- `minSdk = 24`, `targetSdk = 34`, así que la app corre con el comportamiento de Android 14. `compileSdk` sigue en 37 (instálalo desde el SDK Manager si no lo tienes).
- Crear el emulador: Device Manager → Create Device → **Pixel 7** → imagen del sistema **UpsideDownCake (API 34)**, preferiblemente "Google APIs".
- Emulador: las URLs usan `10.0.2.2`, que apunta al computador donde corren los microservicios (puertos 8081-8083). En un Pixel 7 físico cambia el host en `ApiConfig` por la IP local del computador.
- Cámara QR: el permiso se pide en tiempo de ejecución (obligatorio desde Android 6). En el emulador, la cámara virtual se configura en Advanced Settings del AVD.
- Adjuntar evidencias usa el selector de archivos del sistema, sin permisos de almacenamiento.
- Gesto "atrás" predictivo habilitado (`enableOnBackInvokedCallback`).
