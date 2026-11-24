# La Casa JoJo — Sistema de Pedidos y Monitor de Cocina

Aplicación móvil nativa en Android integrada con una API REST en Spring Boot para la gestión de pedidos de clientes, armado de menús y seguimiento de comandas en cocina en tiempo real.

## Tecnologías

* **App Móvil (`app/`):** Kotlin, Jetpack Compose, Material 3, Room, Retrofit, OkHttp y MVVM.
* **Backend (`casa-jojo/`):** Java, Spring Boot, Maven, Spring Security, autenticación JWT y Spring Data JPA.
* **Distribución (`apk_firmada/`):** APK firmada lista para instalación y keystore de firma.

## Funcionalidades Principales

* **Catálogo y Pedidos:** Visualización de menús y productos disponibles, armado de carrito, selección de método de pago y confirmación de comanda.
* **Monitor de Cocina y Operadores:** Inicio de sesión protegido mediante JWT (`Operador`), consulta de comandas activas, edición de observaciones y avance de estados del pedido.
* **Persistencia Híbrida:** Sincronización con API REST y soporte local mediante Room.

## Estructura del Repositorio

```text
CasaJojo_app/
├── app/            # Código fuente de la aplicación Android (Jetpack Compose)
├── casa-jojo/      # Código fuente del backend REST (Spring Boot / Maven)
├── apk_firmada/    # APK compilada y firmada para pruebas/entrega
└── README.md
Ejecución Rápida
1. Iniciar el Backend
Desde la carpeta casa-jojo/:

Bash
./mvnw spring-boot:run
(En Windows PowerShell: .\mvnw.cmd spring-boot:run). El servidor iniciará por defecto en el puerto 8080 con datos iniciales precargados.

2. Configurar la URL en Android
En app/src/main/java/com/example/jojoaplicacion/network/RetrofitClient.kt, verifica BASE_URL según tu entorno de prueba:

Emulador Android: http://10.0.2.2:8080/

Dispositivo físico (misma red Wi-Fi): http://<IP_LOCAL_DEL_PC>:8080/

3. Compilar o Instalar
Abre la raíz del proyecto en Android Studio, sincroniza Gradle y ejecuta el módulo app.

También puedes instalar directamente el archivo .apk ubicado en la carpeta apk_firmada/.

Autores
Julian Romero
Jose Marcet
Eduardo Cossio
José Pizarro