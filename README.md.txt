# Destinos Perú — Travel Agency

Aplicación móvil desarrollada en **Android Studio** con **Kotlin** para la agencia de viajes **Destinos Perú - Travel Agency**. Cuenta con arranque desde inicio de sesión, portada institucional, catálogo de 5 destinos (**Cajamarca**, **Tingo María**, **Máncora**, **Cusco** y **Arequipa**), registro de reservas en la nube y mapa interactivo con clima en tiempo real.

## Integrantes del Grupo
* **Integrante 1:** Leonardo (`LeonardoVann`)
* **Integrante 2:** Octavio Auris


## Arranque y Navegación de la App
1. **Arranque (`LoginActivity`):** Pantalla inicial de la app (`MAIN` / `LAUNCHER`) con el logo `logo_destinos` y el nombre **Destinos Perú**. Permite iniciar sesión o ir a `RegistroActivity` para crear una cuenta y guardar el usuario en Firestore.
2. **Menú y Contenedor (`MainActivity`):** Muestra el menú lateral con el nombre del usuario consultado desde Firestore y carga por defecto la portada `InicioFragment`.
3. **Inicio (`InicioFragment`):** Presenta el nombre de la agencia, logo, quiénes somos, a qué nos dedicamos, galería de fotos y botón para explorar destinos.
4. **Destinos (`HomeFragment` y `DestinoAdapter`):** Lista en `RecyclerView` los 5 destinos con su foto, paquete, precio en `S/.` y botón para guardar reservas en Firestore.
5. **Mis Reservas (`NosotrosFragment`):** Muestra las reservas registradas.
6. **Mapa y Clima (`ContactosFragment`):** Muestra el mapa con `osmdroid`, marcadores de los 5 destinos, reserva por cantidad de pasajeros y tarjetas con el clima actual.

## APIs y Servicios Utilizados
* **Firebase Authentication:** Inicio de sesión, registro y cierre de sesión de usuarios.
* **Cloud Firestore:** Base de datos en la nube para las colecciones `usuarios` y `reservas`.
* **Open-Meteo API (`https://api.open-meteo.com/v1/forecast`):** API REST gratuita sin API Key consultada mediante `HttpURLConnection` y `JSONArray` para obtener temperatura actual (`°C`) y estado del clima de los 5 destinos.
* **OpenTopoMap + osmdroid:** Carga de tiles del mapa topográfico y marcadores geográficos por latitud y longitud.

## 1. Configuración del Entorno
* **IDE:** Android Studio con Android Gradle Plugin y Kotlin.
* **SDK:** Android SDK (`minSdk` 24+ y `compileSdk`/`targetSdk` 34+).
* **Dispositivo de prueba:** Emulador Android y teléfono físico Android.
* **Control de versiones:** Git y GitHub.

## 2. Dependencias
* **AndroidX y Material:** `androidx.core:core-ktx`, `androidx.appcompat:appcompat`, `com.google.android.material:material`, `androidx.activity:activity-ktx`, `androidx.constraintlayout:constraintlayout`, `androidx.recyclerview:recyclerview`.
* **Firebase:** `firebase-bom`, `firebase-auth`, `firebase-firestore`.
* **Mapas:** `org.osmdroid:osmdroid-android`.
* **Red y JSON:** `java.net.HttpURLConnection` y `org.json.JSONArray` incluidos en el SDK de Android/Java.

## 3. Variables de Entorno
* La API de **Open-Meteo** y las capas de **OpenTopoMap** son públicas y no requieren claves secretas ni variables de entorno adicionales.
* El archivo `local.properties` contiene la ruta local del SDK en cada PC y se mantiene fuera del repositorio mediante `.gitignore`.

## 4. Configuración Firebase
1. Crear un proyecto en Firebase Console.
2. Registrar la app Android con el paquete `com.example.clase04`.
3. Descargar `google-services.json` y colocarlo en `app/google-services.json`.
4. Activar **Authentication** (Correo/contraseña) y **Cloud Firestore** (colecciones `usuarios` y `reservas`).

## 5. Pasos para Ejecutar
1. Clonar o descargar el repositorio desde GitHub (`https://github.com/LeonardoVann/...`).
2. Abrir la carpeta del proyecto en **Android Studio** y esperar que termine **Gradle Sync**.
3. Verificar que exista `app/google-services.json`.
4. Conectar un teléfono Android o iniciar un emulador y presionar **Run (`▶`)**.

## 6. Pasos para Generar APK
1. En Android Studio, ir a **Build > Generate App Bundles or APKs > Generate APKs**.
2. Esperar a que termine la compilación y hacer clic en **locate** en la notificación.
3. Tomar el archivo `app-debug.apk` (en `app/build/outputs/apk/debug/app-debug.apk`), pasarlo al teléfono Android e instalarlo.