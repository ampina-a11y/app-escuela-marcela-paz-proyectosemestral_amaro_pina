# ReservaEscolar MP - App Escuela Marcela Paz

Aplicación móvil Android nativa (Kotlin + Jetpack Compose) con backend en Spring Boot (Render) y base de datos PostgreSQL (Neon), para la gestión de reservas de espacios escolares en la Escuela Escritora Marcela Paz (San Bernardo).

## 👥 Integrantes
- Amaro Piña

## ✨ Funcionalidades Implementadas
- Login con validación desacoplada y selección de rol (Solicitante / Inspectoría).
- Persistencia local de sesión con DataStore Preferences.
- Navegación dinámica por rol con BottomNavigationBar.
- Formulario de reserva validado (anticipación mínima de 1 día hábil, choque de horarios, formato HH:mm).
- Selector de fecha nativo (DatePickerDialog).
- Selector de archivos del sistema (SAF) para adjuntar documentos de respaldo.
- Notificaciones locales al registrar una reserva.
- Panel de Inspectoría para aprobar o rechazar reservas con justificación escrita y adjunto de archivo.
- Consumo de API externa (Nager.Date) para consultar feriados en Chile.
- Animaciones funcionales (transiciones fade y AnimatedVisibility en errores).
- Pruebas unitarias con JUnit y MockK.

## 🔗 Endpoints Usados
### Propios (Backend Spring Boot en Render)
- `GET /api/reservas` — Listar todas las reservas.
- `POST /api/reservas` — Crear una nueva reserva.
- `PUT /api/reservas/{id}/estado` — Aprobar o rechazar una reserva (body: `{ "estado": "ACEPTADA|RECHAZADA", "justificacionRechazo": "...", "archivoUri": "...", "archivoNombre": "..." }`).
- Base URL: `https://[tu-backend].onrender.com/`

### Externo
- `GET https://date.nager.at/api/v3/PublicHolidays/2024/CL` — Feriados en Chile (Nager.Date).

## 🚀 Instrucciones para Ejecutar
### 1. Backend (Spring Boot)
- Repositorio: https://github.com/ampina-a11y/escuela-marcela-paz-backend
- El backend está desplegado en Render y conectado a PostgreSQL en Neon. Las variables de entorno (`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`) están configuradas en Render.
- Para correr localmente: `mvn spring-boot:run` (requiere configurar las variables de entorno de Neon).

### 2. App Android
- Abrir el proyecto en Android Studio.
- Sincronizar Gradle.
- Ejecutar en emulador (API 24+) o dispositivo físico.
- La URL base de Retrofit apunta a Render (`(https://escuela-marcela-paz-backend.onrender.com/)`).

### 3. Pruebas Unitarias
- En Android Studio: clic derecho en `app/src/test` > `Run 'Tests in...'`.

## 📦 APK Firmado y Keystore
- **APK firmado:** `[app/app-release.apk]`
- **Keystore (.jks):** `[/keystore.jks]`
- **Configuración de firma:** en `app/build.gradle.kts` (sección `signingConfigs`).

## 📁 Código Fuente
- **App móvil:** este repositorio.
- **Microservicio backend:** (https://github.com/ampina-a11y/escuela-marcela-paz-backend)

## 🤝 Evidencia de Trabajo Colaborativo
- **GitHub App:** [Link commits]
- **GitHub Backend:** [Link commits]
- **Trello:** [Link al tablero]
- **Commits por integrante:** [Breve resumen de quién hizo qué].
