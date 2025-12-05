# ParkingDA App

Aplicación para la gestión de parqueos en UNICDA, diseñada para administradores y estudiantes.

## Acerca de la App

ParkingDA es una aplicación móvil desarrollada en Kotlin con Jetpack Compose que facilita la administración y el uso de los espacios de estacionamiento en el campus. La aplicación utiliza Firebase para la autenticación de usuarios y la gestión de datos en tiempo real.

## Características

- **Autenticación con Google:** Inicio de sesión seguro y rápido utilizando cuentas de Google.
- **Roles de Usuario:**
    - **Administrador:** Visualiza y gestiona el estado de todos los parqueos.
    - **Estudiante/Visitante:** Visualiza la disponibilidad de parqueos.
- **Interfaz Moderna:** UI desarrollada con Jetpack Compose para una experiencia de usuario fluida y reactiva.
- **Base de Datos en Tiempo Real:** Sincronización instantánea del estado de los parqueos usando Firebase Firestore.

## Configuración del Proyecto

Si has clonado este repositorio, sigue estos pasos para configurar el entorno de desarrollo.

### 1. Configuración de Firebase

La aplicación utiliza Firebase para la autenticación y la base de datos.

1.  **Crea un proyecto en Firebase:** Ve a la [Consola de Firebase](https://console.firebase.google.com/) y crea un nuevo proyecto.
2.  **Añade una app de Android:** Dentro de tu proyecto de Firebase, añade una nueva aplicación de Android.
    -   **Nombre del paquete:** `edu.unicda.parkingda`
3.  **Descarga `google-services.json`:** Descarga el archivo de configuración `google-services.json` y colócalo en el directorio `app/` de tu proyecto.
4.  **Configura la Autenticación:**
    -   En la Consola de Firebase, ve a la sección **Authentication**.
    -   Habilita el proveedor de inicio de sesión de **Google**.
5.  **Añade la huella digital SHA-1:**
    -   Necesitas añadir las huellas digitales SHA-1 de tus keystores (debug y release) a la configuración de tu app de Android en Firebase para que el inicio de sesión con Google funcione.
    -   Para obtener tu SHA-1 de debug, puedes ejecutar el siguiente comando en la terminal de Android Studio:
        ```shell
        ./gradlew signingReport
        ```
    -   Copia la clave SHA-1 de la variante `debug` y pégala en la sección de configuración de tu app en Firebase.

### 2. Ejecutar la App

Una vez configurado Firebase, puedes compilar y ejecutar la aplicación en un emulador o dispositivo físico directamente desde Android Studio.

## Uso

1.  **Inicia Sesión:** Abre la aplicación y haz clic en el botón para iniciar sesión con Google.
2.  **Selecciona tu cuenta:** Elige la cuenta de Google con la que deseas acceder.
3.  **Navegación:**
    -   Si eres **administrador**, serás dirigido a la pantalla de administración donde podrás ver y gestionar los espacios.
    -   Si eres **estudiante**, serás dirigido a la pantalla de visitante para ver la disponibilidad.
