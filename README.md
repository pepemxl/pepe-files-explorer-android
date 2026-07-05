# FileDeck — Explorador de archivos Android

Explorador de archivos para Android en **Kotlin + Jetpack Compose**, con el motor de
indexado/búsqueda CPU-intensivo escrito en **Rust nativo** (UniFFI + cargo-ndk).

## Idea central: indexado/búsqueda intercambiable

La forma de **indexar y buscar** es la pieza configurable desde **Ajustes**. Todo se apoya en
una sola interfaz — `data/search/SearchEngine.kt` — y la UI depende únicamente de ella:

| Estrategia | Implementación | Notas |
|---|---|---|
| **Rust · índice FTS5** | `RustFtsSearchEngine` → crate `rust/filedeck-core` | walk paralelo (`rayon`) + SQLite FTS5. CPU-intensivo, en Rust. |
| **MediaStore** | `MediaStoreSearchEngine` | índice del sistema, sin coste, solo medios. |

`SearchEngineProvider` resuelve el motor activo desde el ajuste persistido; cambiarlo en
Ajustes reconfigura Home/Buscar/Recientes sin tocar la UI.

## Estructura

```
app/                      App Android (Compose, Hilt, DataStore)
  ui/theme|nav|screens|components   8 pantallas + shell + tema del diseño
  data/search|storage|remote|transfer|settings
  domain/model
rust/filedeck-core/       Crate Rust: Indexer (walk+FTS5) expuesto por UniFFI
```

## Compilar

Requisitos: **Android Studio (Ladybug+)**, **JDK 17**, **Rust** (`rustup`) y el **NDK**.

```bash
# 1) Toolchains Rust para Android
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android
cargo install cargo-ndk

# 2) SDK/NDK: crea local.properties con
#    sdk.dir=/ruta/al/Android/Sdk
#    (instala el NDK desde el SDK Manager)

# 3) Build
./gradlew :app:assembleDebug
```

El build de Gradle:
1. `cargoBuild` compila `filedeck-core` a `.so` por ABI (arm64/armeabi-v7a/x86_64).
2. `generateUniffiBindings` genera el Kotlin en `app/build/generated/uniffi/mx/pepe/filedeck/rust/`.

### Probar el core Rust (sin Android)

```bash
cd rust/filedeck-core && cargo test        # walk + FTS5 + recents/categorías
```

## Estado / alcance

- **Funcional:** UI de las 8 pantallas, tema claro/oscuro + acento, motor Rust FTS5 y MediaStore
  intercambiables, navegación de directorios, almacenamiento con % de uso real, permiso
  *Acceso a todos los archivos*, ajustes persistidos, cliente **FTP/FTPS** (commons-net).
- **Stubs marcados:** remoto SFTP/SMB/WebDAV/Drive (tras `RemoteClient`), receptor cercano
  (`NearbyReceiver`, base TCP), bóveda con BiometricPrompt (UI lista, cifrado por integrar).
- Las fuentes IBM Plex del diseño usan el fallback del sistema; suelta los `.ttf` en
  `app/src/main/res/font/` y ajusta `ui/theme/Type.kt` para fidelidad tipográfica total.


## Detalles para hemerar el apk firmado localmente

- Usa gradlew.bat y las mismas rutas de salida que el Makefile; release-signed/bundle pasan `-Psigned` para activar la firma con tu `keystore.properties.`
- Overrides del keystore por variables de entorno en cmd:
    - `set KEY_ALIAS=miapp`
    - `set STORE_PASS=miSecreto`
    - `set KEY_PASS=miSecreto`
    - `make keystore`
- Genera app\release.jks (con keytool del JDK) y escribe keystore.properties con `storeFile=release.jks` (ruta relativa al módulo app\, como espera Gradle).
- Propaga el código de error: si Gradle/cargo fallan, imprime BUILD FALLIDO y sale con exit /b 1.

