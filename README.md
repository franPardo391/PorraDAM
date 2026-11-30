# Porra DAM

Miniproyecto de **Programación Multimedia y Dispositivos Móviles** (2º DAM · IES El Campico).
App de Android con Kotlin y Jetpack Compose para hacer la porra de los clásicos Real Madrid – FC Barcelona.

Autor: Francisco Pardo Hernández

## Entrega actual: datos desde JSON, listas, editar/borrar y filtros

![Jornada (todos), Jornada (pendientes) y Clasificación con búsqueda](docs/capturas_json.png)

| Requisito del enunciado | Dónde está |
|---|---|
| 1. Carga de datos externa desde JSON | `app/src/main/assets/partidos.json` y `participantes.json`, leídos con `org.json` en `data/LectorJson.kt` (un `object`) |
| 2. Modelos de datos | `data/model/`: `Equipo`, `Marcador`, `Partido` (con `jornada` y `fecha`), `Participante` |
| 3. ViewModels de cada modelo | `JornadaViewModel` (partidos y pronósticos) y `ClasificacionViewModel` (participantes). Los dos son `AndroidViewModel` para poder abrir `assets` |
| 4. Mostrar la información con LazyColumn | `PantallaJornada` (`items(..., key = { it.id })`) y `PantallaClasificacion` |
| 5. Editar y borrar | Lápiz y papelera en cada tarjeta. Partidos: `AlertDialog` para poner el resultado real (`DialogoResultado`). Participantes: `AlertDialog` con alias y puntos |
| 6. Filtros | Jornada: chips por jornada (J1 · J2 · J3) y por estado (Todos · Pendientes · Jugados), combinados. Clasificación: búsqueda por alias |

Detalles:

- Al entrar se ve la **jornada que toca** (la primera con partidos sin jugar).
- Los **puntos** de la cabecera se calculan con `domain/calcularPuntos` sobre los partidos jugados y la porra guardada.
- En Clasificación, el **puesto es el real** aunque se filtre (si buscas «Javi» sale 9.º, no 1.º).
- Las ediciones y borrados se guardan **en memoria**: sobreviven al girar el móvil (viven en el ViewModel), pero no se escriben en el JSON porque `assets/` es de solo lectura.
- La barra inferior ya cambia entre Jornada y Clasificación. «Resultados» sigue desactivada (Tema 3).

## Estructura (paquetes por capas)

```
org/elcampico/porradam/
  MainActivity.kt         cambia de pantalla con rememberSaveable + enum Pantalla
  data/model/             Equipo, Marcador, Partido, Participante
  data/                   LectorJson (lee assets), JornadaDePrueba (solo para @Preview)
  domain/                 calcularPuntos
  ui/components/          EscudoEquipo, MarcadorSelector, PartidoCard, FondoEstadio, BarraInferior, ChipFiltro
  ui/jornada/             PantallaJornada, JornadaViewModel, DialogoResultado
  ui/clasificacion/       PantallaClasificacion, ClasificacionViewModel
  ui/bienvenida/          PantallaBienvenida
  ui/theme/               Color, Type, Theme
app/src/main/assets/      partidos.json, participantes.json
```

## Cómo ejecutarlo

Abrir la carpeta en Android Studio, esperar al *Gradle sync* y pulsar ▶ con un emulador (API 24 o superior).
Los tests de la regla de puntuación están en `src/test` (5 tests).

## Entrega anterior (Tema 2) · etiqueta `v0.1-tema2`

UI de las pantallas *Bienvenida* y *Jornada*: foto de fondo a pantalla completa, cinco partidos de prueba escritos a mano,
selector de goles con flechas (0 a 9), botón **Guardar mi porra** con el estado en `JornadaViewModel`,
y la regla de puntuación con sus tests. Extras: campos de texto en Bienvenida, barra inferior dibujada y escudos como imagen.

![Bienvenida y Jornada en el emulador (Tema 2)](docs/capturas.png)

Tabla de capas y partido mal puntuado del mockup: [`docs/MP3_Analisis.md`](docs/MP3_Analisis.md).
