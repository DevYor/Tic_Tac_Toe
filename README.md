<div align="center">

# 🕹️ Tic Tac Yor — Edición 8-Bit

**Tres en Raya (Tic-Tac-Toe) retro arcade para Android, desarrollado en Kotlin + Jetpack Compose con estética CRT Pixel Art y banda sonora chiptune sintetizada 100% por código.**

![Platform](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Audio](https://img.shields.io/badge/Audio-8--Bit%20Synth-FF2E88?style=for-the-badge)
![Version](https://img.shields.io/badge/Release-v1.0.0%20Final-FFD600?style=for-the-badge)

</div>

---

## 📸 Capturas de pantalla

<p align="center">
  <img src="docs/screenshots/01-menu-principal.png" alt="Menú principal arcade" width="260" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/02-partida-en-curso.png" alt="Partida en curso" width="260" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/03-victoria.png" alt="Pantalla de victoria con línea dorada" width="260" />
</p>

| Menú Principal | Partida en Curso | Victoria 3 en Raya |
| :---: | :---: | :---: |
| Selector de modo, marquesina pixel art y control de audio | Tablero 3×3 interactivo, marcador por turnos y HUD retro | Banner de trofeo, línea ganadora dorada y fanfarria 8-bit |

---

## ✨ Características principales

- **🎮 Dos modos de juego**
  - **Contra la IA (1 jugador):** Juegas con `X` frente a una inteligencia artificial invencible basada en el algoritmo **Minimax** con priorización estratégica de casillas.
  - **Entre dos (2 jugadores):** Partidas locales en el mismo dispositivo con indicador visual de turno activo y marcador acumulado (`X`, `Empates`, `O`).
- **📺 Estética Arcade Pixel Art 8-Bit**
  - Tipografía retro **Press Start 2P**, paleta neón nocturna (cian, magenta, dorado), sombras duras tipo microswitch y filtro sutil de líneas **CRT scanlines**.
  - Sprites de `X`, `O`, robot, jugadores, trofeo y altavoz dibujados píxel a píxel sobre `Canvas` de Jetpack Compose.
- **🎵 Música y efectos de sonido chiptune 100% nativos**
  - Sintetizador propio en Kotlin ([`ChiptuneSynth`](app/src/main/kotlin/com/devyor/tictacyor/audio/ChiptuneSynth.kt)) sin archivos `.mp3`/`.wav` externos ni librerías de terceros.
  - **Banda sonora en bucle continuo (140 BPM)** de 4 canales estilo NES: melodía (pulso 25%), armonía (pulso 50%), bajo (onda triangular) y percusión retro (ruido LFSR + bombo).
  - **Efectos de sonido retro** para cada acción: colocar `X`, colocar `O`/IA, clic de botones, inicio de partida, fanfarria de victoria, derrota, empate y reinicio.
  - Botón pixel art de **silenciar / activar sonido** en la barra superior con preferencia persistida y pausa automática en segundo plano (`onPause` / `onResume`).

---

## 🧱 Arquitectura del proyecto

```text
app/src/main/kotlin/com/devyor/tictacyor/
├── MainActivity.kt                  # Entrada principal, edge-to-edge y ciclo de vida del audio
├── game/
│   └── TicTacYorEngine.kt           # Lógica pura del juego, marcador e IA Minimax
├── audio/
│   ├── ChiptuneSynth.kt             # Sintetizador PCM 16-bit de ondas 8-bit (BGM + 8 SFX)
│   ├── RetroAudioController.kt      # Interfaz desacoplada para UI, Previews y tests
│   └── RetroSoundManager.kt         # Motor Android AudioTrack con bucle en hilo dedicado
└── ui/
    ├── TicTacYorScreen.kt           # Menú principal, tablero 3×3, marcador y controles
    ├── PixelArtComponents.kt        # Sprites pixel art, botones táctiles y overlay CRT
    └── theme/                       # Paleta ArcadeColors, tema oscuro y tipografía Press Start 2P
```

---

## 🛠️ Requisitos y cómo ejecutarlo

- **Android Studio** (o **Android CLI**) con **JDK 17** y **Android SDK 36** (`minSdk 24`).

### Compilar la APK de debug
```bash
./gradlew assembleDebug
```

### Ejecutar los tests unitarios (motor de juego + sintetizador 8-bit)
```bash
./gradlew testDebugUnitTest
```

### Instalar en un emulador o dispositivo conectado
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## 🚀 Tecnologías utilizadas

- **Kotlin** & **Jetpack Compose** (Material 3 + Canvas personalizado)
- **Android `AudioTrack`** (síntesis PCM en tiempo real / pre-bufferizada sin dependencias externas)
- **JUnit 4** para pruebas unitarias del motor Minimax y del sintetizador chiptune

---

<div align="center">
  <sub>Desarrollado con ❤️ por <strong>DevYor</strong> · Edición 8-Bit v1.0.0</sub>
</div>
