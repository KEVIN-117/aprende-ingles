# Firebase Seeder para Aprende Inglés

Este proyecto es un script basado en Node.js y TypeScript (apoyado en `firebase-admin`) diseñado para poblar (seed) y migrar la base de datos de **Firestore** de la aplicación móvil de aprendizaje de inglés.

## 🚀 Características Principales
- **TypeScript**: Tipado estático y moderno para mantener el código estructurado.
- **Firebase Admin SDK**: Interactúa con la base de datos de Firebase con privilegios de administrador.
- **Scripts de Sembrado y Migración**: Contiene lógica para importar estructuras iniciales (como listas de palabras, lecciones y conectores).
- **Lectura desde JSON**: Extrae los datos desde archivos estáticos (`data.json`, `linking_words.json`) e inyecta la información de forma automatizada en las colecciones.

## 🏗️ Arquitectura del Proyecto

El proyecto está diseñado de forma minimalista como una herramienta de línea de comandos (scripts):

```text
seeder-node/
├── src/
│   ├── seed.ts            # Lógica principal de sembrado (poblado inicial de datos).
│   └── migrate.ts         # Lógica para realizar migraciones o actualizaciones masivas en las colecciones.
├── data.json              # Datos base en formato JSON.
├── linking_words.json     # Diccionario y datos específicos (ej. conectores/palabras de enlace).
├── firebase-key.json      # Llave de la cuenta de servicio de Firebase (IGNORADO EN GIT).
├── .env                   # Variables de entorno (IGNORADO EN GIT).
├── .env.example           # Plantilla para las variables de entorno.
├── package.json           # Dependencias y scripts npm.
└── tsconfig.json          # Configuración de compilación para TypeScript.
```

## 🛠️ Especificaciones Técnicas
- **Entorno**: Node.js (`@types/node` >= 20.x)
- **Lenguaje**: TypeScript (`ts-node` y `typescript` para ejecución/compilación)
- **Manejo de entorno**: `dotenv` para cargar variables confidenciales.
- **Base de Datos**: Google Cloud Firestore (vía `firebase-admin` 12.x).

## 📦 Instalación y Configuración

1. Asegúrate de tener Node.js instalado (se recomienda v18 o superior).
2. Sitúate en la carpeta `seeder-node` y ejecuta:
   ```bash
   npm install
   ```
3. **Configuración de credenciales de Firebase:**
   - Ve a la Consola de Firebase -> Configuración del proyecto -> Cuentas de servicio.
   - Genera una nueva clave privada.
   - Renombra el archivo descargado a `firebase-key.json` y colócalo en la raíz de `seeder-node/`.
4. **Configura tus variables de entorno:**
   - Copia o renombra `.env.example` a `.env` y ajusta los valores que requiera el proyecto.

## 🚀 Uso y Scripts Disponibles

### Sembrado de Datos Iniciales (Seed)
Para poblar Firestore con los datos iniciales utilizando `src/seed.ts` (esto usa `ts-node` para ejecutar en tiempo real):
```bash
npm run seed
```

### Compilar a JavaScript
Si necesitas generar una versión de producción pre-compilada en la carpeta `dist/`:
```bash
npm run build
```

## ⚠️ Advertencias
- El archivo **`firebase-key.json`** y el **`.env`** son confidenciales. Por seguridad, el `.gitignore` ya está configurado para evitar subirlos al repositorio.
- Los scripts pueden **sobrescribir** datos. Verifica que estás apuntando al proyecto correcto de Firebase antes de ejecutarlos.