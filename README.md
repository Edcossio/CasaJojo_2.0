CasaJojo_app (com.example.jojoaplicacion)

Cliente móvil nativo Android (Kotlin + Jetpack Compose) para gestión de pedidos, punto de retiro y monitor de cocina (KDS) de La Casa JoJo, integrado con backend REST en Spring Boot y persistencia local offline-first mediante Room.

Integrantes: Jose Pizarro, Julian Romero, Jose Marcet y Eduardo Cossio.

Application ID / Package: com.example.jojoaplicacion

Lenguaje / UI: Kotlin, Jetpack Compose (Material 3)

1. Arquitectura y Estructura de Paquetes

El proyecto implementa MVVM (Model-View-ViewModel) con patrón Repository, flujo unidireccional de datos (StateFlow / Channel) e inyección manual de dependencias centralizada en AppContainer y JojoViewModelFactory.

app/src/main/java/com/example/jojoaplicacion/
├── data/
│   ├── local/
│   │   ├── dao/                 # ComandaDao, MenuDao, ProductoDao, PerfilDao
│   │   ├── entity/              # Entidades Room y relación ComandaConItems
│   │   ├── AppDatabase.kt       # Base de datos Room (versión 6)
│   │   └── Migraciones.kt       # Migraciones incrementales v2 -> v6
│   ├── mapper/
│   │   └── Mappers.kt           # Transformación bidireccional DTO <-> Entity <-> Domain
│   ├── repository/
│   │   ├── DivisaRepository.kt  # Consulta de tasa CLP -> USD (API externa)
│   │   ├── MenuRepository.kt    # Sincronización y CRUD de productos
│   │   ├── PedidoRepository.kt  # Ciclo de vida de comandas, monitor y cocina
│   │   ├── PerfilRepository.kt  # Persistencia local de datos de contacto del cliente
│   │   ├── SesionRepository.kt  # Gestión de sesión JWT y rol de operador
│   │   └── TipoMenuRepository.kt# Gestión de configuraciones de menú/combo
│   └── UserPreferencesRepository.kt # Jetpack DataStore (jwt_token, user_rol, modo_app)
├── di/
│   └── AppContainer.kt          # Contenedor de dependencias y ciclo de vida singleton
├── domain/
│   └── validation/
│       └── Validadores.kt       # Reglas puras: Menu, Producto, Armado y Checkout
├── model/
│   ├── Dominio.kt               # Modelos de dominio, filtros y ResultadoOperacion
│   └── Enums.kt                 # CategoriaProducto, EstadoPedido, EstadoPago, MetodoPago
├── network/
│   ├── ApiErrores.kt            # Mapeo de códigos HTTP (401/403/404/409/422/5xx) e IOException
│   ├── AuthInterceptor.kt       # Inyección de header Authorization: Bearer y manejo de 401
│   ├── CasaJojoApi.kt           # Interfaz Retrofit y DTOs de request/response
│   └── RetrofitClient.kt        # Configuración OkHttp + GsonConverterFactory
├── notificaciones/
│   └── NotificadorEstadoPedido.kt # Observador reactivo de transiciones de estado en Room
├── ui/
│   ├── components/              # Componentes reutilizables (Operador, Menús, UX, Avisos)
│   ├── navigation/
│   │   └── NavGraph.kt          # Grafo de navegación y GuardiaOperador
│   ├── screens/                 # Pantallas Cliente y Operador (Home, ArmaTuMenu, Checkout, Ticket, Cocina, etc.)
│   ├── theme/                   # Paleta cromática, tipografía y CasaJojoTheme
│   └── welcome/
│       └── WelcomeScreen.kt     # Selector inicial de rol (Cliente / Personal)
├── utils/
│   ├── Formato.kt               # Formateo monetario (es-CL), fechas y etiquetas de enums
│   ├── NotificationHelper.kt    # Canal de notificaciones local y PendingIntent hacia Ticket
│   └── Tiempo.kt                # Cálculo de minutos restantes/atraso para retiro
├── viewmodel/
│   ├── ArmaMenuViewModel.kt     # Estado de armado de combos y validación de reglas por menú
│   ├── CartViewModel.kt         # Carrito en memoria y consolidación de observaciones
│   ├── CheckoutViewModel.kt     # Validación de contacto, idempotencia y envío de comanda
│   ├── InicioViewModel.kt       # Resolución de ruta inicial según DataStore y JWT
│   ├── JojoViewModelFactory.kt  # Factory de instanciación de ViewModels
│   ├── MenuViewModel.kt         # Exposición reactiva de catálogo y tipos de menú
│   ├── OperadorViewModel.kt     # Login, monitor filtrado, KDS cocina y gestión de stock
│   └── TicketViewModel.kt       # Seguimiento en vivo, historial, edición y cancelación
├── JojoApplication.kt           # Inicialización de AppContainer y loops de sincronización
└── MainActivity.kt              # Host único de Compose y manejo de deep-links de notificación


2. Persistencia, Concurrencia y Sincronización

Base de Datos Local (AppDatabase v6)

Tablas: productos, menus, cliente_perfil, comandas, comanda_items.

Integridad Referencial y Rendimiento:

Clave foránea comandaId en comanda_items con onDelete = ForeignKey.CASCADE.

Índice único index_comandas_token sobre comandas(token) para garantizar idempotencia en reintentos de creación.

Índice index_comandas_horaRetiro sobre comandas(horaRetiro).

Migraciones: Esquema versionado con migraciones explícitas (MIGRACION_2_3, MIGRACION_3_4, MIGRACION_4_5, MIGRACION_5_6) y fallbackToDestructiveMigrationFrom(1).

Ciclos de Sincronización en Segundo Plano

Proceso

Ubicación

Intervalo

Mecanismo

Sincronización de catálogo y menús

JojoApplication (applicationScope)

30 000 ms

GET api/menus + GET api/productos volcados transaccionalmente a Room (withTransaction).

Sincronización de pedidos activos

JojoApplication (applicationScope)

10 000 ms

Consulta GET api/pedidos/{token} para comandas con estadoPedido != 'RETIRADO'; elimina registros si el servidor responde 404.

Monitor de pedidos y KDS Cocina

PedidoRepositoryRoom (flow)

5 000 ms

Polling continuo sobre GET api/comandas y GET api/comandas/cocina mientras exista suscripción activa en UI.

Notificaciones locales de estado

NotificadorEstadoPedido

Reactivo (Flow)

Observa ComandaDao.observarHistorial(), omite la emisión inicial (línea base) y dispara alertas vía NotificationHelper al pasar a EN_PREPARACION o LISTO (descarta al pasar a RETIRADO).

Seguridad e Idempotencia

Autenticación JWT (AuthInterceptor): Adjunta Authorization: Bearer <token> en peticiones autenticadas. Ante una respuesta HTTP 401 con token presente, invoca SesionRepository.expirar(), limpiando credenciales en DataStore y redirigiendo mediante GuardiaOperador a login_operador.

Idempotencia de Pedidos: CheckoutViewModel genera un UUID por transacción; si ocurre un fallo de red o base de datos tras el envío, el reintento reutiliza el mismo token evitando duplicidad en backend y Room.

Validación Defensa en Profundidad (PedidoRepositoryRoom.validar): Antes de ejecutar POST api/pedidos, verifica contra Room la disponibilidad de cada ítem, la composición exacta del menú (ArmadoValidator.esComposicionValida) y la vigencia de precios.

3. Grafo de Navegación (AppNavGraph)

Ruta

Parámetros

Protección

ViewModel(s)

Descripción

welcome

—

Pública

InicioViewModel

Selección inicial de modo (CLIENTE / OPERADOR).

home

—

Pública

MenuViewModel, CartViewModel, TicketViewModel

Catálogo dividido en Arma tu menú y A la carta, más banner de pedido activo.

arma_menu/{idProteina}

idProteina: Long

Pública

ArmaMenuViewModel, CartViewModel

Configuración de agregados, ensalada, postre, bebida y observaciones.

checkout

—

Pública

CheckoutViewModel, CartViewModel

Formulario de contacto, selección de hora de retiro, método de pago y confirmación.

ticket/{idComanda}

idComanda: Long

Pública

TicketViewModel

Seguimiento en vivo, edición de indicaciones y cancelación (solo en estado RECIBIDO).

historial

—

Pública

TicketViewModel

Listado histórico de comandas almacenadas en Room.

login_operador

—

Pública

OperadorViewModel

Autenticación JWT de personal (OPERADOR / ADMIN).

operador/pedidos

—

GuardiaOperador

OperadorViewModel

Monitor de comandas con filtros por estado, rango de fechas, ID y monto.

operador/stock

—

GuardiaOperador

OperadorViewModel

Gestión CRUD de menús, productos, precios y disponibilidad en tiempo real.

operador/cocina

—

GuardiaOperador

OperadorViewModel

Pantalla KDS de alto contraste ordenada por hora de retiro y tiempo restante.

4. Contrato de Red y Endpoints (RetrofitClient)

Base URL Backend: http://10.0.2.2:8080/ (configurable en network/RetrofitClient.kt; usesCleartextTraffic="true" habilitado en AndroidManifest.xml).

Timeouts OkHttp: 10s conexión / 10s lectura.

Endpoints Backend (CasaJojoApi)

Método

Endpoint

Auth

Descripción

GET

/api/productos

Pública

Obtiene catálogo completo de productos y disponibilidad.

GET

/api/menus

Pública

Obtiene tipos de menú y reglas de composición.

POST

/api/pedidos

Pública

Registra nueva comanda con token de idempotencia.

GET

/api/pedidos/{token}

Pública

Consulta estado actualizado de una comanda por su token.

PATCH

/api/pedidos/{token}

Pública

Actualiza observaciones mientras el pedido está en RECIBIDO.

DELETE

/api/pedidos/{token}

Pública

Cancela comanda mientras está en RECIBIDO (409 si ya avanzó).

POST

/api/operadores/login

Pública

Autentica operador y retorna JWT + datos de rol.

GET

/api/comandas

Bearer JWT

Lista comandas para el monitor (soporta query param ?estado=).

GET

/api/comandas/cocina

Bearer JWT

Obtiene cola activa formateada para Modo Cocina.

PATCH

/api/comandas/{id}/estado

Bearer JWT

Transiciona estado (RECIBIDO → EN_PREPARACION → LISTO → RETIRADO).

PATCH

/api/comandas/{id}/pago

Bearer JWT

Registra estado de pago como PAGADO.

POST

/api/productos

Bearer JWT

Crea nuevo producto en el catálogo.

PATCH

/api/productos/{id}/disponibilidad

Bearer JWT

Habilita o marca como agotado un producto.

PATCH

/api/productos/{id}/precio

Bearer JWT

Modifica precio individual de un producto.

PATCH

/api/productos/{id}/menu

Bearer JWT

Vincula o desvincula una proteína a un tipo de menú.

POST

/api/menus

Bearer JWT

Crea nuevo tipo de menú (combo).

PUT

/api/menus/{id}

Bearer JWT

Actualiza parámetros de un menú existente.

PATCH

/api/menus/{id}/disponibilidad

Bearer JWT

Habilita o marca como agotado un menú.

DELETE

/api/menus/{id}

Bearer JWT

Elimina menú (409 si existen pedidos asociados).

API Externa

Método

URL

Descripción

GET

https://open.er-api.com/v6/latest/CLP

Obtiene tasa de conversión referencial CLP → USD en el flujo de checkout.

5. Despliegue del Entorno y Ejecución

Backend Spring Boot (Docker)

Desde el directorio raíz del repositorio backend:

docker compose up -d --build


El servicio queda expuesto en http://localhost:8080 (accesible desde el emulador Android vía http://10.0.2.2:8080/).

Credenciales de demostración (Operador): Usuario demo / Clave jojo-demo.

Cliente Android

Clonar el repositorio y abrir en Android Studio.

Si se ejecuta en dispositivo físico en lugar de emulador, actualizar BASE_URL en app/src/main/java/com/example/jojoaplicacion/network/RetrofitClient.kt con la IP LAN del servidor.

Ejecutar Sync Project with Gradle Files y compilar el variant debug o release.

En Android 13+ (API 33+), conceder el permiso POST_NOTIFICATIONS desde la tarjeta contextual en TicketScreen para recibir alertas de cambio de estado.

6. Pruebas Unitarias y Cobertura

La suite de pruebas unitarias está implementada en app/src/test/java/com/example/jojoaplicacion/ utilizando JUnit 4, MockK y kotlinx-coroutines-test (UnconfinedTestDispatcher).

Configuración Gradle (Compatibilidad JDK 25)

En app/build.gradle.kts se configuran los argumentos JVM requeridos por ByteBuddy/MockK y la exclusión de Lint vital en builds release:

android {
    testOptions {
        unitTests.all {
            it.jvmArgs(
                "-Dnet.bytebuddy.experimental=true",
                "-XX:+EnableDynamicAgentLoading"
            )
        }
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}


Ejecución por Terminal

./gradlew testDebugUnitTest


Cobertura de Lógica de Negocio (JaCoCo / IntelliJ Coverage)

Módulo / Paquete

Clases Cubiertas

Líneas Cubiertas

Alcance de Pruebas

domain.validation

100% (4/4)

100% (42/42)

Validaciones de nombre, precio, rangos de agregados, composición de menú y formato telefónico chileno (+569XXXXXXXX).

viewmodel

97% (47/48)

90% (387/428)

CartViewModel, CheckoutViewModel, MenuViewModel, ArmaMenuViewModel, TicketViewModel, InicioViewModel y OperadorViewModel.

data (mapper + repository)

—

—

Mapeo DTO/Entity/Domain, idempotencia de creación, manejo de conflictos HTTP 409/404, sincronización y sesión JWT.

network

79% (19/24)

68% (89/130)

Extracción de mensajes de error API (ApiErrores) e inyección/expiración de token en AuthInterceptor.

utils & notificaciones

—

—

Formateo monetario/temporal, cálculo de retrasos y emisión/descarte de notificaciones locales (NotificadorEstadoPedido).

7. Firma Digital y Artefactos de Distribución

El paquete de distribución release fue firmado mediante KeyStore Java (.jks) generado desde Android Studio (Build > Generate Signed App Bundle or APK).

Ubicación de artefactos en el repositorio: apk_firmada/

apk_firmada/app-release.apk (APK firmado en variante release)

apk_firmada/casajojo.jks (Archivo KeyStore con certificado de firma)

Evidencia de APK Firmado y KeyStore (.jks)
