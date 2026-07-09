<div align="center">
  <h1>Aprende Inglés - Aplicación Android con IA</h1>
  <p>Una aplicación móvil nativa para aprender inglés impulsada por <b>Jetpack Compose</b>, <b>Firebase</b> y la <b>Inteligencia Artificial de Gemini</b>.</p>
</div>

---

## 📱 Descripción del Proyecto

Este repositorio contiene el código fuente de "Aprende Inglés", una aplicación móvil moderna de Android diseñada para facilitar el aprendizaje del idioma inglés de forma interactiva y adaptativa, utilizando IA y sincronización en la nube. 

El repositorio es un **monorepo** que incluye:
1. La aplicación Android nativa (`app/`).
2. Un script en Node.js para el poblado de datos iniciales en la base de datos (`seeder-node/`).

## 🚀 Tecnologías y Arquitectura (Android)

La aplicación está construida siguiendo las directrices modernas de desarrollo de Android (Modern Android Development - MAD):

- **Lenguaje:** Kotlin 
- **Interfaz de Usuario (UI):** Jetpack Compose (Material 3)
- **Base de Datos Local:** Room Database (Offline-first / caché local)
- **Backend y Nube:** Firebase (Firestore para base de datos en tiempo real)
- **Inteligencia Artificial:** Integración de Gemini API vía Firebase AI / Google AI Studio.
- **Red y Parsing:** Retrofit, OkHttp, Moshi (conversión JSON)
- **Programación Asíncrona:** Kotlin Coroutines & Flows
- **Widgets:** Glance (Widgets interactivos con sintaxis Compose)
- **Testing:** JUnit, Espresso, Robolectric y Roborazzi (para pruebas visuales)

## 🏗️ Estructura del Proyecto

```text
aprende-ingles/
├── app/                  # Módulo principal de la aplicación Android.
├── seeder-node/          # Scripts en Node.js/TypeScript para poblar datos en Firestore.
├── build.gradle.kts      # Configuración de compilación a nivel de raíz.
├── .env                  # Archivo de variables de entorno (claves de IA, etc.).
└── gradle/               # Wrappers y configuraciones de Gradle.
```

## 🛠️ Requisitos Previos

- [Android Studio](https://developer.android.com/studio) (Versión recomendada: Ladybug o superior)
- Java JDK 17 (o superior)
- Una cuenta de Google Cloud / Firebase para los servicios backend.
- (Opcional) Node.js v18+ si necesitas poblar/sembrar la base de datos de Firebase.

## ⚙️ Instalación y Configuración

### 1. Configurar la App de Android

1. Clona el repositorio y ábrelo en **Android Studio**.
2. Deja que Gradle sincronice y descargue las dependencias necesarias.
3. En la raíz del proyecto, copia el archivo `.env.example` y nómbralo **`.env`**.
4. Añade tus claves de entorno en el archivo `.env`. Probablemente necesites agregar tu API Key de Gemini:
   ```env
   GEMINI_API_KEY=tu_api_key_aqui
   ```
5. Si vas a utilizar servicios de Firebase, asegúrate de colocar el archivo `google-services.json` correspondiente dentro de la carpeta `app/`.

### 2. Poblar la Base de Datos (Opcional / Desarrollo)

Si acabas de crear el entorno de Firebase y necesitas los datos base (lecciones, palabras, conectores), dirígete a la carpeta `seeder-node/` y revisa su propio [README.md](./seeder-node/README.md). En resumen:
```bash
cd seeder-node
npm install
# (Configura tu firebase-key.json)
npm run seed
```

## ▶️ Ejecución Local

1. Conecta un dispositivo físico Android (con depuración USB activa) o inicia un Emulador desde Android Studio.
2. Selecciona la configuración de compilación de la app (`app`) y pulsa el botón **Run** (▶) o presiona `Shift + F10`.

## 🛡️ Notas de Seguridad y Contribución

- **NO SUBIR CLAVES:** El archivo `.env`, `debug.keystore` y el archivo `firebase-key.json` de Node están ignorados en el `.gitignore`. Asegúrate de nunca exponer tus API Keys en commits públicos.
- **Firma de la App:** La app está configurada para firmarse automáticamente con `debug.keystore` en la variante de Debug. Para entornos de Release (Producción), requiere configuración adicional usando las variables de entorno de tu máquina local (o CI/CD) (mira `build.gradle.kts`).
