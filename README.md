# Práctica 5 · App Revistas Científicas UTEQ

Aplicación Android nativa, escrita en **Kotlin**, que consume el servicio web público de revistas científicas de la **Universidad Técnica Estatal de Quevedo (UTEQ)**. Con ella se pueden recorrer las revistas, sus ediciones y sus artículos, leer los resúmenes, abrir la versión HTML y descargar los PDF.

**Autor:** Johan Carvajal ([@JohanCarvajal04](https://github.com/JohanCarvajal04))
**Institución:** Universidad Técnica Estatal de Quevedo

---

## Contenido

- [Funcionalidades](#funcionalidades)
- [Capturas](#capturas)
- [Flujo de navegación](#flujo-de-navegación)
- [Servicio web consumido](#servicio-web-consumido)
- [Arquitectura y estructura del proyecto](#arquitectura-y-estructura-del-proyecto)
- [Tecnologías y dependencias](#tecnologías-y-dependencias)
- [Seguridad](#seguridad)
- [Requisitos y ejecución](#requisitos-y-ejecución)

---

## Funcionalidades

| Pantalla | Qué muestra | Acciones |
|---|---|---|
| **Revistas** (`RevistasActivity`) | Portada, nombre, sigla y descripción de cada revista | Tocar una revista abre sus ediciones |
| **Ediciones** (`IssuesActivity`) | Ediciones agrupadas por **año** (banda con el total por año), con portada, *Vol. / Núm.*, título, fecha y DOI | Tocar una edición abre sus artículos |
| **Artículos** (`PubsActivity`) | Título, sección, autores, fecha, DOI y resumen de cada artículo | Ver el resumen completo en un diálogo, abrir el **HTML** o descargar el **PDF** |
| **Visor HTML** (`HtmlActivity`) | Galerada HTML del artículo, sin la página envoltorio de OJS | Zoom con gestos y barra de progreso de carga |

Comportamiento común a todas las listas (`ListaActivity`):

- Cabecera institucional con título, subtítulo de contexto y un contador de registros.
- Estados de **cargando**, **lista vacía**, **error** (con botón *Reintentar*) y **error con datos anteriores**, en cuyo caso se sigue mostrando la última información obtenida junto con un aviso.
- Botón **Actualizar** para volver a consultar el servicio.
- Los datos se conservan al **rotar la pantalla** gracias a un `ViewModel`, sin repetir la petición.
- Animación de entrada de la lista (`layout_fall_down`).
- Soporte de *edge-to-edge*: se aplican los insets de la barra de estado, la barra de navegación y el *notch*.

Descarga de PDF (`DescargasPdf`):

- Se hace con `DownloadManager` hacia la carpeta pública **Descargas**, con un nombre de archivo saneado (`UTEQ_<titulo>_<n>.pdf`).
- Al terminar aparece un **Snackbar** con la acción *Abrir*, que lanza el visor de PDF del dispositivo.
- Las descargas en curso no se pierden al rotar la pantalla.

---

## Capturas

Ejecución en el emulador *Medium Phone API 37*. Las imágenes están en [`docs/capturas/`](docs/capturas/).

| 1. Revistas | 2. Ediciones | 3. Artículos |
|:---:|:---:|:---:|
| <img src="docs/capturas/01-revistas.png" width="260" alt="Lista de revistas científicas"> | <img src="docs/capturas/02-ediciones.png" width="260" alt="Ediciones agrupadas por año"> | <img src="docs/capturas/03-articulos.png" width="260" alt="Artículos de una edición"> |
| Revistas disponibles con portada, sigla y descripción. | Ediciones agrupadas por año, con portada, fecha y DOI. | Artículos con autores, resumen y botones **PDF** / **HTML**. |

---

## Flujo de navegación

```mermaid
flowchart LR
    A[RevistasActivity<br/>journals.php] -- journal_id --> B[IssuesActivity<br/>issues.php]
    B -- issue_id --> C[PubsActivity<br/>pubs.php]
    C -- url HTML --> D[HtmlActivity<br/>WebView]
    C -- url PDF --> E[DownloadManager<br/>Descargas]
    C -- tocar tarjeta --> F[Diálogo de resumen]
```

Los datos pasan de una pantalla a otra como *extras* del `Intent` (`journal_id`, `issue_id`, `url` y `titulo`).

---

## Servicio web consumido

URL base: `https://revistas.uteq.edu.ec/ws/`

| Endpoint | Parámetro | Campos JSON utilizados | Modelo |
|---|---|---|---|
| `journals.php` | — | `journal_id`, `name`, `abbreviation`, `portada`, `description` | `Revista` |
| `issues.php` | `j_id` | `issue_id`, `title`, `volume`, `number`, `year`, `date_published`, `doi`, `cover` | `Issue` |
| `pubs.php` | `i_id` | `title`, `section`, `authors[].nombres`, `date_published`, `doi`, `abstract`, `galeys[].label`, `galeys[].UrlViewGalley` | `Publicacion` |

Las peticiones se centralizan en el objeto `Api`, que usa Volley con estas características:

- Una sola `RequestQueue` para toda la app.
- Un *timeout* de 12 s con 1 reintento.
- Se elimina el BOM UTF-8 antes de parsear la respuesta.
- Las peticiones se cancelan al cerrar la pantalla, porque cada una lleva como *tag* su Activity.
- Los errores se traducen a mensajes comprensibles: *sin conexión*, *tiempo agotado*, *error del servidor*, etc.

Las galeradas de OJS se transforman así:

- `.../article/view/ID/GALLEY` pasa a `.../article/download/ID/GALLEY` para descargar el PDF.
- A esa misma URL de descarga se le añade `?inline=1` para mostrar el HTML puro en el visor.

---

## Arquitectura y estructura del proyecto

Las tres pantallas de lista heredan de una clase base genérica, `ListaActivity<T>`. Cada una solo define su endpoint, cómo convertir un `JSONObject` a su modelo, los textos que muestra y su adaptador.

```
app/src/main/java/com/uteq/software/app_revista_cientifica_uteq/
├── ListaActivity.kt        # Base genérica: carga, estados, ViewModel, insets
├── RevistasActivity.kt     # Pantalla 1 (launcher)
├── IssuesActivity.kt       # Pantalla 2
├── PubsActivity.kt         # Pantalla 3
├── HtmlActivity.kt         # Visor de la galerada HTML (WebView)
├── api/
│   └── Api.kt              # Cliente REST con Volley
├── Model/
│   ├── Revista.kt
│   ├── Issue.kt
│   └── Publicacion.kt
├── adapters/
│   ├── RevistaAdapter.kt
│   ├── IssueAdapter.kt     # Dos tipos de fila: banda de año + edición
│   └── PublicacionAdapter.kt
└── utils/
    ├── DescargasPdf.kt     # DownloadManager + Snackbar "Abrir"
    ├── Enlaces.kt          # Validación de dominio y conversión de URLs OJS
    ├── Pantalla.kt         # aplicarInsets() para edge-to-edge
    └── Vistas.kt           # textoPlano(), mostrarSiHay(), soloFecha()

app/src/main/res/
├── layout/   activity_list, activity_html, item_revista, item_anio, item_issue, item_pub
├── anim/     layout_fall_down, item_fall_down
├── drawable/ íconos vectoriales, fondos y placeholder de portada
└── values/   colors, strings (con plurales), style (Theme.RevistasUTEQ)
```

---

## Tecnologías y dependencias

| Componente | Versión |
|---|---|
| Lenguaje | Kotlin (Java 11 de destino) |
| Android Gradle Plugin | 9.5.3 |
| `compileSdk` / `targetSdk` | 37 |
| `minSdk` | 34 (Android 14) |
| Volley (HTTP) | 1.2.1 |
| Glide (imágenes) | 4.16.0 |
| Material Components | 1.14.0 |
| AndroidX AppCompat / Core KTX / Activity KTX | 1.8.0 / 1.10.1 / 1.13.0 |
| RecyclerView / ConstraintLayout | 1.4.0 / 2.2.2 |
| Pruebas | JUnit 4.13.2, AndroidX JUnit 1.3.0, Espresso 3.7.0 |

Permiso declarado: `android.permission.INTERNET`.

---

## Seguridad

- **Lista blanca de dominio:** solo se abren o descargan enlaces `https://revistas.uteq.edu.ec` (`Enlaces.seguro`). Un enlace de otro origen se rechaza.
- **WebView restringido:** JavaScript y el acceso a archivos y a contenido están desactivados, y la navegación fuera del dominio institucional queda bloqueada.
- **Saneado de nombres de archivo:** el título del PDF se limpia antes de usarlo como nombre en *Descargas*.
- **Parámetros codificados:** los identificadores se pasan con `Uri.encode` en las URLs del servicio.

---

## Requisitos y ejecución

1. **Android Studio** con soporte para AGP 9.5 y el SDK 37 instalado.
2. Un dispositivo o emulador con **Android 14 (API 34)** o superior y conexión a Internet.
3. Clonar el repositorio y abrirlo en Android Studio:

   ```bash
   git clone https://github.com/JohanCarvajal04/Practica-5-App-revistas-UTEQ.git
   ```

4. Sincronizar Gradle y ejecutar la configuración **app**, o compilar desde la terminal:

   ```bash
   ./gradlew assembleDebug
   ```

   El APK queda en `app/build/outputs/apk/debug/`.
