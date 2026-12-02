# App Escuela Escritora Marcela Paz - Proyecto Semestral

Aplicación móvil Android nativa desarrollada en **Kotlin + Jetpack Compose** junto a un **Microservicio Backend en Spring Boot**, para la gestión y reserva de espacios escolares de la Escuela Escritora Marcela Paz (San Bernardo).

## 👥 Integrantes
- [Nombre completo de Integrante 1 - Amaro Piña]

## 📖 Contexto del Proyecto
La escuela cuenta con múltiples espacios compartidos (laboratorios, biblioteca, salas de innovación, etc.) que actualmente se reservan de forma verbal, generando duplicidad de reservas y falta de trazabilidad. 

Este proyecto soluciona la problemática mediante una arquitectura Full-Stack dividida en dos perfiles:
- **Solicitante (Docentes, UTP, PIE):** Consulta disponibilidad, solicita reservas adjuntando documentos de respaldo y revisa su historial.
- **Inspectoría (Administrador):** Revisa, aprueba o rechaza solicitudes (exigiendo justificación escrita y permitiendo adjuntar archivos).

## 🛠️ Tecnologías y Arquitectura

### Frontend (App Android)
- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose (Material Design 3)
- **Arquitectura:** MVVM (Model-View-ViewModel) + Clean Architecture (capas de datos, dominio y presentación).
- **Navegación:** Navigation Compose.
- **Persistencia Local:** DataStore Preferences (para mantener la sesión activa).
- **Consumo de APIs:** Retrofit 2 + Gson.
- **Asincronía:** Corrutinas y StateFlow.
- **Pruebas Unitarias:** JUnit 4, MockK y Coroutines Test.

### Backend (Microservicio)
- **Framework:** Spring Boot 3
- **Lenguaje:** Java 17
- **Base de Datos:** H2 (en memoria, con Spring Data JPA).
- **Endpoints:** API RESTful para operaciones CRUD de reservas.

### APIs Externas
- **Nager.Date:** Consumo de API pública para consultar los días feriados en Chile y mostrarlos dinámicamente en la pantalla de inicio.

## ✨ Funcionalidades Implementadas (EFT)
- **Autenticación y Roles:** Login validado que redirige a vistas distintas según el perfil (Inspectoría o Solicitante).
- **Persistencia de Sesión:** Uso de DataStore para mantener al usuario logueado.
- **Formulario de Reserva Validado:** 
  - Validaciones desacopladas (lógica en ViewModel).
  - Anticipación mínima de 1 día hábil y validación de choque de horarios.
  - Selector de fecha nativo (`DatePickerDialog`).
- **Recursos Nativos:** 
  - Notificaciones locales al registrar una reserva.
  - Selector de archivos del sistema (SAF) para adjuntar documentos a la reserva o al rechazo.
- **Integración Full-Stack:** La app envía y recibe datos en tiempo real del backend Spring Boot (operaciones CRUD).
- **Consumo de API Externa:** Visualización del feriado actual en la pantalla de inicio.
- **Animaciones:** Transiciones fluidas entre pantallas y retroalimentación visual (`AnimatedVisibility`) en errores de formularios.
- **Pruebas Unitarias:** Cobertura de lógica de negocio y ViewModels (superior al 80% de la lógica principal).

## 🚀 Pasos para Ejecutar el Proyecto

### 1. Levantar el Backend (Spring Boot)
1. Abre la carpeta del backend en **IntelliJ IDEA**.
2. Espera a que Maven descargue las dependencias.
3. Ejecuta la clase principal `BackendReservasApplication.java`.
4. El servidor estará corriendo en `http://localhost:8080`. Puedes verificar ingresando a `http://localhost:8080/api/reservas` en tu navegador.

### 2. Ejecutar la App Android
1. Abre el proyecto Android en **Android Studio**.
2. Sincroniza Gradle (Sync Now).
3. Enciende un emulador de Android (API 24 o superior) o conecta un dispositivo físico por USB.
4. Presiona **Run (▶)**.

*Nota: La app apunta a `http://10.0.2.2:8080/`, que es la IP especial para que el emulador acceda al `localhost` de tu PC.*

## 🧪 Ejecutar las Pruebas Unitarias
1. Abre el proyecto en Android Studio.
2. En el panel izquierdo, cambia la vista de "Android" a "Project".
3. Navega a `app/src/test/java/...`.
4. Haz clic derecho sobre la carpeta `test` y selecciona **Run 'Tests in...'**.
5. Podrás ver el reporte de los tests pasados (en verde) en la consola inferior.

## 📦 APK Firmado (Release)
El archivo APK firmado se encuentra en la carpeta `/release` o adjunto a la entrega del proyecto. 
*Para generar uno nuevo: Build > Generate Signed Bundle/APK > APK > release.*

## 📁 Estructura del Proyecto (Frontend)

```text
app/src/main/java/cl/appescuelamarcelapaz/app/
├── data/
│   ├── local/          # DataStore y NotificationHelper
│   ├── network/        # Retrofit (API propia y externa)
│   └── repository/     # Auth, Reserva y Feriado
├── domain/
│   ├── model/          # Modelos (Rol, Reserva, Espacio)
│   └── validation/     # ReservaValidator (Lógica pura)
├── ui/
│   ├── components/     # Componentes UI
│   ├── home/           # Pantalla principal
│   ├── inspectoria/    # Vistas y lógica del administrador
│   ├── login/          # Autenticación
│   ├── misreservas/    # Historial del solicitante
│   ├── reserva/        # Formulario de nueva reserva
│   └── theme/          # Colores y tipografía
└── navigation/         # AppNavigation (rutas)
