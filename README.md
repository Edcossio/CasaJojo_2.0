# Casa JoJo  - Aplicación Móvil Android

Proyecto desarrollado para la asignatura **DSY1105 - Desarrollo de Aplicaciones Móviles**. 
Consiste en una aplicación nativa para Android que digitaliza el proceso de pedidos de un restaurante de comida casera, permitiendo a los clientes armar su menú y a los operadores gestionar el inventario, los pedidos y la cocina en tiempo real de forma local.

## Integrantes y Datos de Entrega
*   **Estudiante 1:** Julián Romero
*   **Estudiante 2:** José Pizarro
*   **Estudiante 3:** José Marcet
*   **Estudiante 4:** Eduardo Cossio
*   **Sección:** DSY1105 - Desarrollo de Aplicaciones Móviles
*   **Docente:** Nancy Beatriz Bernal Sánchez
*   **GitHub:** https://github.com/Edcossio/CasaJojo_app

## Funcionalidades Principales

### Para el Cliente
*   **Armar Menú:** Selección de plato principal, configuración dinámica de agregados, ensaladas, postres y bebidas (validando el mínimo y máximo de agregados permitidos por cada tipo de menú).
*   **A la carta:** Catálogo individual de productos disponibles.
*   **Carrito y Checkout:** Formulario validado (nombre, teléfono chileno, hora de retiro) con autocompletado local si el usuario da su consentimiento.
*   **Ticket Digital y Notificaciones:** Seguimiento en vivo del estado del pedido (Recibido, En preparación, Listo) y notificaciones locales nativas cuando el pedido cambia de estado.

### Para el Operador (Caja/Cocina)
*   **Panel de Pedidos:** Filtros por fecha (Hoy, Todas, Personalizada), búsqueda por ID/monto, transiciones de estado seguras y confirmación de pagos.
*   **Gestión de Inventario (Stock):** Modificación de precios, disponibilidad de productos y creación/edición de tipos de menú (combos) con sus reglas de composición.
*   **Modo Cocina:** Pantalla de alto contraste y texto grande, diseñada para ser leída a distancia, destacando alergias y tiempos de retiro.

## Arquitectura y Tecnologías
*   **Lenguaje:** Kotlin
*   **UI:** Jetpack Compose + Material Design 3
*   **Patrón de Arquitectura:** MVVM (Model-View-ViewModel)
*   **Persistencia de Datos:** Room Database (SQLite) con migraciones estructuradas (versión actual: 6).
*   **Inyección de Dependencias:** Manual a través de `AppContainer`.
*   **Asincronía:** Kotlin Coroutines & Flow (StateFlow / SharedFlow).
*   **Testing:** Pruebas unitarias en JVM para la lógica de validación de menús, tiempos y estados de UI (JUnit 4).

## Recursos Nativos Utilizados
1.  **TimePickerDialog y DatePickerDialog:** Para la selección nativa de hora de retiro y filtros de fecha.
2.  **NotificationManager y NotificationChannel:** Para el envío de notificaciones locales (integradas con el permiso `POST_NOTIFICATIONS` de Android 13+).

## 🎨 Animaciones Integradas
*   `AnimatedVisibility`: Para la aparición de errores en formularios y el carrito flotante.
*   `Crossfade`: Para la transición entre pestañas (Armar menú / A la carta).
*   `animateContentSize`: Para la expansión fluida de las tarjetas de pedidos en el panel del operador.
*   `animateFloatAsState` y `animateColorAsState`: Para el feedback visual en botones y cambios de estado en las pestañas.

## Cómo ejecutar el proyecto

1. Clona este repositorio en tu computadora.
2. Abre la carpeta del proyecto en **Android Studio** (asegúrate de tener la versión Giraffe o superior).
3. Permite que Gradle descargue las dependencias (Sincronización).
4. Selecciona un emulador (API 24 o superior, preferiblemente API 33+ para probar las notificaciones) o conecta un dispositivo físico vía USB.
5. Presiona el botón **Run (Play)** para compilar e instalar la aplicación.
6. Para acceder al panel de operador desde la pantalla de inicio, usa las credenciales de prueba:
   *   **Usuario:** `demo`
   *   **Clave:** `jojo-demo`

## Ejecutar Pruebas Unitarias
Para correr los tests automáticos y validar las reglas de negocio, ejecuta en la terminal:
```bash
./gradlew testDebugUnitTest