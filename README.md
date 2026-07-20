<div align="center">
  <h1>🌟 Aprende Inglés</h1>
  <p><b>Aplicación Android Nativa con IA (Gemini) y Firebase</b></p>
  
  [![Kotlin](https://img.shields.io/badge/Kotlin-100%25-blue?logo=kotlin)](#)
  [![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-UI-4285F4?logo=android)](#)
  [![Firebase](https://img.shields.io/badge/Firebase-Backend-FFCA28?logo=firebase)](#)
  [![Gemini AI](https://img.shields.io/badge/Gemini-AI-8E75B2?logo=google)](#)
</div>

---

## 📖 Descripción del Proyecto

**Aprende Inglés** es una aplicación móvil moderna desarrollada para Android. Su objetivo principal es facilitar el aprendizaje del idioma inglés de una forma interactiva, dinámica y adaptativa, apoyándose fuertemente en Inteligencia Artificial y sincronización de datos en tiempo real.

El proyecto está diseñado bajo un modelo de **Monorepo** que consolida:
1. **La aplicación Android nativa (`app/`)**: Interfaz, lógica de negocio local y consumo de IA.
2. **Scripts de Sembrado (`seeder-node/`)**: Herramienta en Node.js/TypeScript encargada de poblar inicialmente la base de datos de Firebase con vocabulario, lecciones y reglas gramaticales.

---

## 🏛️ Arquitectura y Tecnologías

La aplicación sigue las directrices modernas de desarrollo en Android (**MAD - Modern Android Development**), garantizando un código limpio, reactivo y fácil de testear.

### 🧩 Stack Tecnológico
- **Lenguaje Principal:** Kotlin
- **Interfaz de Usuario (UI):** Jetpack Compose (Material 3)
- **Widgets:** Glance (Para crear App Widgets interactivos usando sintaxis Compose)
- **Programación Asíncrona:** Kotlin Coroutines & Flows
- **Persistencia Local (Offline-first):** Room Database
- **Backend y Sincronización:** Firebase Firestore (Base de datos en tiempo real) y Firebase App Check (reCAPTCHA)
- **Inteligencia Artificial:** Gemini API (Integrado vía `firebase-ai`)
- **Red y Serialización:** Retrofit, OkHttp y Moshi (con KSP para generación de código)
- **Gestión de Entorno:** Secrets Gradle Plugin (para ocultar claves sensibles vía `.env`)
- **Testing:** JUnit, Espresso, Robolectric, y Roborazzi (para pruebas visuales/snapshots)

### 📐 Patrones Arquitectónicos
La app está orientada a una arquitectura moderna en Android (basada en Unidirectional Data Flow, MVVM / MVI), aislando la capa de presentación, dominio y datos, priorizando la inmutabilidad de estados gracias a Jetpack Compose y Kotlin Flows.

---

## 📂 Estructura del Proyecto

```text
aprende-ingles/
├── app/                  # Módulo principal Android (UI, Datos, Dominio).
├── seeder-node/          # Proyecto Node.js/TS para poblar Firestore.
├── gradle/               # Configuraciones y wrappers de Gradle.
├── build.gradle.kts      # Configuración de compilación (nivel de proyecto).
├── .env                  # Variables de entorno (¡NO INCLUIDO en el repo!).
└── .env.example          # Plantilla para crear tu archivo .env.
```

---

## 🚀 Requisitos Previos

Antes de compilar y ejecutar, asegúrate de tener:
- **Android Studio** (Versión recomendada: Ladybug o superior).
- **Java JDK 17** (o superior).
- Una cuenta en **Firebase / Google Cloud** con un proyecto configurado.
- (Opcional) **Node.js v18+** si requieres correr los scripts de la carpeta `seeder-node`.

---

## ⚙️ Instalación y Configuración

### 1. Configuración de Android

1. Clona el repositorio y ábrelo en **Android Studio**.
2. Sincroniza el proyecto con Gradle.
3. En la raíz del proyecto, copia el archivo plantilla `.env.example` y renómbralo a **`.env`**.
4. Edita el archivo **`.env`** con tus claves secretas (Ej: `GEMINI_API_KEY=tu_clave_secreta`).
5. Descarga el archivo **`google-services.json`** de tu consola de Firebase y colócalo dentro de la carpeta `app/`.

### 2. Sembrado de Base de Datos (Opcional)

Si es la primera vez que configuras tu entorno y el Firestore está vacío, puedes inyectar los datos semilla (vocabulario básico, lecciones iniciales):

```bash
cd seeder-node
npm install
# (Asegúrate de colocar tu llave de servicio firebase-key.json aquí)
npm run seed
```
> *Para más información, revisa el [README del seeder](./seeder-node/README.md).*

---

## ▶️ Ejecución

1. Conecta un dispositivo físico Android (con depuración por USB habilitada) o inicia el **Android Emulator**.
2. En Android Studio, selecciona la configuración de ejecución `app`.
3. Haz clic en el botón de **Run** (▶) o presiona `Shift + F10`.

---

## 🛡️ Seguridad y Buenas Prácticas

- **Credenciales Sensibles:** Archivos como `.env`, `debug.keystore`, y `firebase-key.json` han sido excluidos en el archivo `.gitignore` configurado previamente. **Nunca los subas al repositorio público.**
- **Firma de la Aplicación:** 
  - La variante `debug` utiliza `debug.keystore` local de forma automática.
  - La variante `release` está configurada para extraer las rutas y contraseñas del Keystore de producción directamente desde las variables de entorno, evitando quemar contraseñas en el código fuente.
