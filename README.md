# eventosYa 🎫

**eventosYa** es una aplicación móvil moderna desarrollada en Android con **Jetpack Compose** y **Material 3**, diseñada para simplificar la gestión, compra y validación de entradas para eventos. La aplicación ofrece una experiencia fluida tanto para usuarios finales como para administradores, integrando servicios potentes de la nube y hardware.

## 🚀 Características Principales

### 🔐 Autenticación y Seguridad
*   **Login Multimodal**: Inicio de sesión mediante Correo/Contraseña y **Google Sign-In** utilizando la API moderna de **Credential Manager**.
*   **Gestión de Perfiles**: Registro de nuevos usuarios con almacenamiento automático de roles (`admin`/`user`) en **Firebase Firestore**.
*   **Recuperación de Cuenta**: Flujo integrado de restablecimiento de contraseña vía email.

### 🛡️ Módulo de Administración (Adaptativo)
*   **Navegación Inteligente**: Interfaz que se adapta automáticamente al tamaño de la pantalla:
    *   **Móvil**: Barra de navegación inferior (`NavigationBar`).
    *   **Tablets/Desktop**: Panel lateral (`NavigationRail`).
*   **Dashboard de Eventos**: Visualización en tiempo real de eventos con patrón **List-Detail** para pantallas grandes.
*   **Gestión de Eventos**: Creación y eliminación de eventos con sincronización instantánea en Firestore.

### 🎟️ Sistema de Tickets y QR
*   **Compra de Entradas**: Flujo de compra simplificado con generación automática de tickets vinculados al usuario.
*   **Generación de QR**: Cada ticket genera un código QR único (librería **ZXing**) con la firma digital de la compra.
*   **Escáner de Validación**: Herramienta para administradores que utiliza **CameraX** y **Google ML Kit** para validar tickets físicos en tiempo real.

### 💳 Integración con Google Wallet
*   **Pases Digitales**: Opción para añadir entradas directamente a la **Billetera de Google** mediante el SDK de Google Wallet.
*   **Historial Centralizado**: Permite al usuario llevar sus entradas sin necesidad de abrir la aplicación.

### 🎨 Experiencia de Usuario (UX/UI)
*   **Tema Material 3**: Implementación completa de esquemas de colores claros y oscuros.
*   **Personalización**: Soporte para **Color Dinámico** (Android 12+) y **Alto Contraste**.
*   **Persistencia**: Preferencias de tema guardadas localmente mediante **Jetpack DataStore**.

## 🛠️ Tecnologías Utilizadas

*   **Lenguaje**: Kotlin
*   **UI**: Jetpack Compose (Material 3)
*   **Backend**: Firebase (Auth, Firestore, Analytics)
*   **Navegación**: Compose Navigation con soporte adaptativo.
*   **Hardware**: CameraX (Escaneo) y ZXing (Generación de QR).
*   **Google APIs**: Credential Manager, Google Sign-In, Google Wallet API.
*   **Persistencia**: DataStore Preferences.

## 📋 Requisitos y Configuración

Para ejecutar este proyecto, es necesario:

1.  **Firebase**:
    *   Configurar un proyecto en Firebase Console.
    *   Registrar las huellas **SHA-1** y **SHA-256** de tu entorno de desarrollo.
    *   Descargar y colocar `google-services.json` en la carpeta `app/`.
    *   Habilitar los métodos de inicio de sesión (Email y Google).

2.  **Google Wallet API**:
    *   Registrar un perfil de negocio en la **Google Pay & Wallet Console**.
    *   Crear una clase de tipo `Event Ticket` con el ID correspondiente en el código.

3.  **Android Studio**:
    *   Versión Ladybug o superior recomendada.
    *   Android SDK 36 para la compilación.

---
Desarrollado con ❤️ para la gestión moderna de eventos.
