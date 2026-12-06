# La Casa JoJo
## Sistema móvil de pedidos y monitor de cocina

Digitalización del proceso de armado, recepción y seguimiento de pedidos de un local de comida. Proyecto académico para el Examen Transversal de Desarrollo Móvil.

---

## 1. Integrantes del equipo

| Integrante | GitHub |
|---|---|
| Julián Romero | [@JuqZ47](https://github.com/JuqZ47) |
| José Marcet | [@JoseMarcet11](https://github.com/JoseMarcet11) |
| Eduardo Cossio | [@Edcossio](https://github.com/Edcossio) |
| José Pizarro | [@jpizarroh](https://github.com/jpizarroh) |

---

## 2. Descripción del caso planteado

La Casa JoJo necesita gestionar el proceso de pedidos de sus clientes y coordinar su preparación en cocina. Cuando la recepción de pedidos, la selección de productos y el seguimiento de las comandas se realizan sin una herramienta centralizada, puede resultar más difícil mantener la información organizada, conocer el estado de cada pedido y coordinar el trabajo del personal.

El caso plantea la necesidad de contar con una solución móvil que permita a los clientes revisar la oferta disponible, personalizar sus menús y confirmar pedidos. El personal necesita una vista para consultar y gestionar las comandas recibidas.

## 3. Solución propuesta

Se desarrolló **La Casa JoJo**, una aplicación móvil nativa para Android que conecta el flujo de compra del cliente con la gestión interna de pedidos y cocina.

La aplicación tiene dos perfiles de uso.

- **Cliente:** puede revisar el catálogo, armar un menú, agregar productos al pedido, completar el checkout y consultar el ticket y el historial.
- **Operador:** inicia sesión y puede revisar pedidos, consultar el monitor de cocina y gestionar el stock.

La aplicación Android está desarrollada en Kotlin y Jetpack Compose. Se organiza utilizando el patrón MVVM y se comunica con un backend mediante una API REST. El backend utiliza Spring Boot y MySQL. En el dispositivo también se utiliza Room para persistencia local.

### Funcionalidades principales

1. **Catálogo:** muestra los menús y productos disponibles.
2. **Armado de menú:** permite personalizar un menú de acuerdo con las opciones y reglas configuradas.
3. **Carrito y checkout:** reúne los productos seleccionados y permite ingresar los datos necesarios para confirmar el pedido.
4. **Ticket e historial:** permite consultar el detalle y seguimiento de las comandas.
5. **Gestión de operador:** permite iniciar sesión y revisar pedidos, cocina y stock.
6. **Notificaciones:** permite informar cambios relacionados con el estado del pedido.

---

## 4. Capturas de pantalla de la aplicación

Las capturas muestran la app en Android. El ticket y la comanda de Cocina corresponden a pedidos de ensayo.

### 4.1 Catálogo y armado del menú

| Menú del día | A la carta | Arma tu menú |
| :---: | :---: | :---: |
| <img src="docs/capturas/03-catalogo-menu-dia.webp" width="220" alt="Catálogo con los menús del día, precios y disponibilidad"> | <img src="docs/capturas/02-catalogo-a-la-carta.webp" width="220" alt="Catálogo a la carta con productos individuales"> | <img src="docs/capturas/01-armado-menu.webp" width="220" alt="Selección de agregados y ensalada para armar un menú"> |

El cliente puede comprar productos por separado o armar un menú con los agregados y la ensalada disponibles.

### 4.2 Checkout y ticket digital

| Resumen y pago | Validación del formulario | Ticket digital |
| :---: | :---: | :---: |
| <img src="docs/capturas/04-checkout-resumen-pago.webp" width="220" alt="Checkout con total, hora de retiro y opciones de pago"> | <img src="docs/capturas/05-validacion-checkout.png" width="220" alt="Formulario con avisos de validación de datos obligatorios"> | <img src="docs/capturas/06-ticket-digital.png" width="220" alt="Ticket de ensayo con hora de retiro, estado recibido y total"> |

El checkout reúne el resumen, la hora de retiro, el pago y los datos de contacto. Una vez confirmado el pedido, el cliente recibe su ticket y puede volver a abrirlo desde **Mis pedidos**.

### 4.3 Panel del operador y Cocina

| Panel operador | Monitor de cocina |
| :---: | :---: |
| <img src="docs/capturas/07-panel-operador.png" width="220" alt="Panel operador con filtros por estado y fecha, y acceso a Stock y Cocina"> | <img src="docs/capturas/08-monitor-de-cocina.png" width="220" alt="Modo Cocina con una comanda de ensayo en preparación, hora de retiro e indicaciones"> |

El panel permite filtrar los pedidos y acceder a Stock y Cocina. El monitor de cocina muestra la hora de retiro, los productos y las indicaciones, y permite marcar una comanda como lista.

---

## 5. Arquitectura general

Android consulta el catálogo y envía las comandas a la API de Spring Boot. El backend consulta y actualiza MySQL. Room conserva en el dispositivo los datos necesarios para consultar el catálogo y el historial sin conexión, una vez sincronizados. La API externa de tipo de cambio aporta la referencia en USD del checkout.

```mermaid
flowchart LR
    subgraph androidApp["Dispositivo Android"]
        direction TB
        screens["Pantallas · Jetpack Compose"] --> viewModels["ViewModels"]
        viewModels --> repositories["Repositorios"]
        repositories --> roomDb[("Room · SQLite")]
    end

    subgraph cloud["AWS EC2 · Docker"]
        direction TB
        api["API REST · Spring Boot"] --> mysqlDb[("MySQL")]
    end

    androidApp -->|"Retrofit / OkHttp"| cloud
    androidApp -->|"Tipo de cambio CLP a USD"| exchange["API externa de divisas"]
```

**Tecnologías principales**

| Componente | Tecnología |
|---|---|
| Aplicación móvil | Kotlin |
| Interfaz | Jetpack Compose y Material 3 |
| Arquitectura Android | MVVM |
| Persistencia local | Room |
| Comunicación HTTP | Retrofit y OkHttp |
| Backend | Java y Spring Boot |
| Seguridad de operador | Spring Security y JWT |
| Base de datos remota | MySQL |
| Persistencia backend | Spring Data JPA / Hibernate |
| Despliegue backend | Docker en AWS EC2 |

---

## 6. Flujo de navegación

### 6.1 Flujo del cliente

```mermaid
flowchart TD
    welcome["Bienvenida"] --> catalog["Catálogo · Menú del día y a la carta"]
    catalog -->|"Elegir menú"| buildMenu["Arma tu menú"]
    catalog -->|"Agregar producto a la carta"| cart["Catálogo con carrito"]
    buildMenu -->|"Agregar al pedido"| cart
    cart -->|"Ver mi pedido"| checkout["Finalizar pedido"]
    checkout -->|"Confirmar pedido"| ticket["Ticket digital"]
    ticket <-->|"Mis pedidos / ver ticket"| history["Historial"]
```

El cliente puede agregar un producto **A la carta** desde el catálogo. Al terminar, toca **Ver mi pedido** para revisar el carrito y confirmar. El historial también es accesible desde el catálogo.

### 6.2 Flujo del operador

```mermaid
flowchart TD
    welcome["Bienvenida"] -->|"Acceso de personal"| login["Inicio de sesión"]
    login -->|"Sesión válida"| orders["Panel de pedidos"]
    orders <-->|"Pestañas Pedidos y Stock"| stock["Control de stock"]
    orders -->|"Cocina"| kitchen["Monitor de cocina"]
    stock -->|"Cocina"| kitchen
    kitchen -->|"Salir del monitor"| orders
    orders -->|"Cerrar sesión"| welcome
```

El personal inicia sesión desde la bienvenida o desde el catálogo. Una vez dentro, la app usa el JWT de la sesión para consultar las rutas protegidas. **Salir** en Cocina vuelve al panel de pedidos. Desde ese panel se puede cerrar la sesión.

---

## 7. Organización del proyecto

Rutas relevantes dentro del módulo `app/src/main/java/com/example/jojoaplicacion/`:

| Carpeta / archivo | Responsabilidad |
|---|---|
| `ui/screens/` | Pantallas de cliente, operador y cocina |
| `ui/navigation/NavGraph.kt` | Rutas y navegación entre pantallas |
| `viewmodel/` | Estado y lógica de presentación |
| `data/repository/` | Acceso y coordinación de datos |
| `data/local/` | Base de datos local Room |
| `network/` | Cliente Retrofit, API y autenticación |
| `domain/validation/` | Validaciones de reglas del negocio |
| `notificaciones/` y `utils/` | Notificaciones y utilidades |

---

## 8. Instalación y ejecución del proyecto

### APK firmado

[Descargar el APK de entrega](apk_firmada/casaJojo.apk). Se puede instalar en un teléfono Android o en un emulador.

### Desde Android Studio

1. Abrir en Android Studio la carpeta raíz que contiene `settings.gradle.kts` y el módulo `app`.
2. Esperar la sincronización de Gradle.
3. Verificar que el backend esté disponible y que la URL configurada en `network/RetrofitClient.kt` corresponda al entorno de ejecución.
4. Seleccionar un emulador Android o conectar un dispositivo físico.
5. Ejecutar el módulo `app`.

> La conexión al backend permite sincronizar catálogo y estados, enviar pedidos y entrar al panel de personal. Sin conexión, el cliente puede volver a consultar el catálogo y los tickets disponibles en el dispositivo.

---

## 9. Evidencias y material complementario

- Ocho capturas de la aplicación en `docs/capturas/`.
- Diagrama de arquitectura y flujos del cliente y del personal en Mermaid.
- APK firmado en `apk_firmada/casaJojo.apk`.

---

*Proyecto académico — La Casa JoJo.*
