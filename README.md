# Casa JoJo · Android nativo · EP2 DSY1105

Avance académico implementado en Kotlin, Jetpack Compose y Material Design 3. **Toda esta versión opera en DEMOSTRACIÓN LOCAL**: catálogo ficticio, acceso didáctico de operador y comandas persistentes en Room en un único dispositivo. No envía pedidos reales, no procesa pagos reales ni comunica dispositivos entre sí.

## Integrantes y entrega

- Integrantes: **pendiente de completar por el equipo**. No se atribuye autoría humana ficticia al código generado con asistencia.
- Equipo/sección/docente: pendiente de completar.
- Repositorio público GitHub y acceso docente: pendiente; no se realizó push.
- Tablero Trello: pendiente; ver `docs/TRELLO.md`.
- Fecha y hora de cierre académico: **no proporcionadas**. Confirmarlas en AVA antes de publicar.

**Regla oficial de entrega (página 3 de la pauta inspeccionada): cambios, incluso mínimos, después de la fecha de entrega y antes de la evaluación implican un 1.0 automático grupal e individual.** Congelar la entrega con etiqueta y SHA reales, detener cambios y automatizaciones durante ese período. Este README no declara que el plazo haya vencido. La entrega grupal y activación individual en AVA también son obligatorias según la pauta.

## Abrir y ejecutar

1. Abrir esta carpeta `JojoAplicacion` en Android Studio con soporte para AGP 8.13 (Otter o compatible posterior).
2. Elegir Gradle JDK **17**. No es necesario cambiar el JDK de macOS.
3. Instalar SDK Platform **36**, Build Tools **35.0.0**, Platform Tools y una imagen de emulador API 35 o 36. Aceptar licencias oficiales.
4. Android Studio crea `local.properties` con la ruta del SDK del equipo. No subirlo a Git.
5. Sincronizar Gradle; ejecutar el módulo `app` en teléfono/emulador API 24 o posterior. Para permiso de notificaciones usar API 33+.

Desde la carpeta real de esta entrega en el Mac de preparación:

```bash
cd '/Users/pepemarcet/Documents/Codex/2026-10-14/prompt-maestro-para-codex-casa-jojo/outputs/JojoAplicacion'
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
./gradlew :app:lintDebug
```

La última orden de pruebas conectadas necesita un dispositivo iniciado y visible en `adb devices`. Los resultados efectivamente ejecutados se documentan en `docs/VERIFICACION.md`; la presencia de una prueba no implica que se haya ejecutado.

## Configuración verificada contra el ejemplo docente

| Componente | Versión |
|---|---|
| AGP / Gradle Wrapper | 8.13.0 / 8.13 |
| Kotlin / Compose compiler | 2.0.21 / 2.0.21 |
| KSP | 2.0.21-1.0.28 |
| Compose BOM | 2024.09.00 |
| Material 3 | Administrada por BOM |
| Room | 2.6.1 |
| Lifecycle | 2.9.4 |
| Navigation Compose | 2.9.5 |
| Activity Compose / Core KTX | 1.11.0 / 1.17.0 |
| compileSdk / targetSdk / minSdk | 36 / 36 / 24 |
| Java / Kotlin JVM target | 17 / 17 |

Se mantuvieron las versiones del ejemplo `MisNotesAppMVVM` y se añadió soporte de pruebas de coroutines, Room y UI Automator. El ejemplo compilaba para JVM 11; esta entrega unifica toolchain y bytecode en 17. No usa Hilt, Firebase, WebView ni frameworks híbridos. Namespace nuevo `cl.casajojo`; applicationId `cl.casajojo.demo` identifica la instalación didáctica. No existía package Android previo que conservar.

## Demostración en clase

1. Abrir Inicio sin login → Arma tu menú.
2. Elegir Pollo, Arroz y Puré. Verificar Papas mayo deshabilitado; desmarcar Puré y comprobar que vuelve a habilitarse.
3. Elegir ensalada, observaciones y alergias. Añadir al carrito. A la carta permite añadir bebida/jugo sin menú.
4. Revisar checkout. Probar nombre/teléfono vacíos y teléfono inválido; los errores son por campo y no borran entradas.
5. Elegir hora con el **TimePickerDialog Android real**, método de pago y datos. Activar Recordar si se desea.
6. Revisar resumen y confirmar. Se crea una comanda Room con ID local autogenerado. No se usa un ID remoto ficticio.
7. En Ticket, pulsar Activar avisos y conceder permiso en Android 13+; la denegación conserva las funciones.
8. Volver a Inicio → Acceso de personal. Usuario **demo**, clave **jojo-demo**, ambos expresamente de demostración.
9. Pasar comanda a preparación y observar notificación local. Pestaña En preparación → Marcar pagado → Cancelar o Confirmar. Solo Confirmar persiste el pago.
10. Cambiar stock mediante Switch; volver al catálogo y verificar que ya no permite seleccionar el producto agotado.
11. Abrir Cocina y girar el dispositivo; comprobar tarjetas grandes sin campos financieros. Marcar listo desde preparación.
12. Cerrar y volver a abrir la app: historial, disponibilidad y perfil autorizado siguen en Room. Sesión de operador y borrador del carrito no se persisten.

## Arquitectura

`MainActivity → AppNavigation → Screen(UiState, callbacks) → ViewModel → interfaces Repository → Room`.

- `JojoApplication` crea un solo `AppContainer` con base y repositorios mediante inyección manual.
- `AppViewModelProvider` usa `viewModelFactory` y `APPLICATION_KEY`, siguiendo el ejemplo docente.
- `MenuViewModel`: catálogo, selección, máximo dos agregados, observaciones y construcción de líneas.
- `CheckoutViewModel`: carrito, contacto, consentimiento, errores, revisión y guardado; bloquea confirmaciones repetidas antes de iniciar la coroutine.
- `PedidoViewModel`: historial y ticket observados mediante Flow Room.
- `OperadorViewModel`: acceso didáctico, filtros, pago confirmado, disponibilidad y estados consecutivos.
- `UiEvento` usa Channel/receiveAsFlow para mensajes y navegación de una sola ejecución. La navegación se concentra en `AppNavigation`; las pantallas no reciben NavController.
- StateFlow privado mutable / público de solo lectura; collectAsStateWithLifecycle en el contenedor de navegación.
- `Validaciones`: reglas reutilizables probadas sin Android.
- `ComandaCocina`: proyección que excluye total, precios, teléfono, pago y estado financiero.

## Datos, consentimiento e integridad

Room tiene cuatro tablas normalizadas: `productos`, `pedidos`, `pedido_lineas` y `cliente_perfil`. La relación pedido-líneas tiene clave foránea e índice. El token de confirmación tiene restricción única. Creación, líneas y perfil se guardan en una misma transacción; cualquier error revierte el conjunto.

La disponibilidad y precios se vuelven a validar al confirmar; un producto agotado entre selección y confirmación rechaza el pedido y mantiene el carrito. Un producto sin precio no se puede comprar. El catálogo de prueba se inserta con IGNORE; reabrir no pisa el stock modificado. Las transiciones usan UPDATE condicional por estado anterior; una pulsación repetida con estado obsoleto no avanza dos veces ni genera otra notificación.

El perfil para autocompletar se guarda solo con Recordar. Desmarcar elimina ese perfil. Los datos de contacto del pedido se conservan en su historial como información de la comanda, distinción que explica el formulario. No se guardan contraseñas. Backups deshabilitados para evitar exportar automáticamente estos datos didácticos. No hay migración destructiva ni fallbackToDestructiveMigration; conservar esquemas en `app/schemas` y añadir migraciones al cambiar versión.

## Recursos y animaciones

TimePickerDialog nativo integrado con estado del checkout. NotificationManager/NotificationChannel, PendingIntent inmutable y permiso POST_NOTIFICATIONS solicitados desde Ticket. Los cambios efectivos del operador emiten avisos; un estado obsoleto no repite el aviso. Sin permiso se guarda el estado y se informa al usuario. No hay push, polling ni actualizaciones remotas con la app cerrada.

AnimatedVisibility en errores, confirmación de agregado y filtros; Crossfade en cargas y seguimiento; animateContentSize en tarjetas y animateColorAsState en estado.

## Pendientes y límites

- Spring Boot, Retrofit y autenticación real: **no implementados, no necesarios para este avance local autorizado**. No hay llamadas HTTP simuladas. Para integración futura reemplazar interfaces y separar IDs remotos/locales; compartir contratos antes de habilitar ventas reales.
- Documentos acta/backlog/requisitos/diseño.docx: no disponibles durante esta implementación; ver decisiones en `docs/DIAGNOSTICO.md`.
- Validación comercial de catálogo, precios, opción Sin ensalada y horario: pendiente. No hay límite horario inventado.
- No se implementa edición/cancelación de pedidos ya creados; el pedido se corrige en checkout antes de confirmarse. A partir de preparación se indica bloqueo; no existe una ruta local de edición que lo eluda.
- No hay cuentas ni separación entre terminales, sucursales o clientes en esta demo de un dispositivo. La sesión solo limita acciones didácticas dentro de la app.
- Borrador en ViewModel: sobrevive a rotación, no a la muerte del proceso. Persisten pedidos confirmados, stock y perfil consentido.
- Validación en dispositivos adicionales, accesibilidad con lector y tamaños extremos: completar antes de afirmar cobertura universal.
- GitHub/Trello y participación grupal: deben aportarlos los integrantes con trabajo verificable. No se garantiza una calificación académica.

## Fuentes y evidencias

Ver `docs/DIAGNOSTICO.md`, `docs/CORRESPONDENCIA.md`, `docs/RUBRICA.md`, `docs/PRUEBAS_MANUALES.md`, `docs/VERIFICACION.md` y `docs/ARCHIVOS.md`.

Referencia oficial de persistencia: [Room y generación KSP](https://developer.android.com/jetpack/androidx/releases/room). El esquema exportado y los tests ejercitan la versión del ejemplo, sin migrar a la más reciente por disponibilidad.
#   C a s a J o j o _ a p p  
 