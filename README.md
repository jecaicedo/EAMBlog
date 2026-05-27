# EAMBlog 📚

Aplicación móvil Android para la comunidad universitaria de la **Institución Universitaria EAM**. Permite a estudiantes, profesores y administradores publicar y leer entradas de blog desde sus dispositivos móviles.

---

## 👥 Integrantes del grupo

> _(Escribir los nombres de los integrantes aquí)_

---

## 🛠️ Especificaciones Técnicas

| Elemento | Detalle |
|---|---|
| **IDE** | Android Studio Ladybug o superior |
| **Lenguaje** | Kotlin |
| **UI Framework** | Jetpack Compose (100% declarativo) |
| **Base de datos** | Room Database |
| **Preferencias** | Jetpack DataStore |
| **Navegación** | Jetpack Navigation Compose |
| **Arquitectura** | MVVM + Repository Pattern |
| **Min SDK** | API 24 (Android 7.0) |
| **Target SDK** | API 34 (Android 14) |
| **Build** | Gradle (Kotlin DSL) + KSP |

---

## 🚀 Cómo clonar, compilar y ejecutar

### 1. Clonar el repositorio

```bash
git clone <URL_DEL_REPOSITORIO>
cd EAMBlog
```

### 2. Abrir en Android Studio

1. Abre **Android Studio** (Ladybug o versión más reciente).
2. Selecciona **File → Open** y navega hasta la carpeta `EAMBlog`.
3. Espera a que Gradle sincronice las dependencias automáticamente.

### 3. Compilar el proyecto

Desde Android Studio:

```
Build → Make Project  (Ctrl + F9)
```

O desde la terminal:

```bash
# Windows
.\gradlew assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

### 4. Ejecutar en emulador o dispositivo físico

**Emulador:**
1. Ve a **Tools → Device Manager**.
2. Crea un AVD con API 24 o superior.
3. Presiona el botón ▶ **Run** (Shift + F10).

**Dispositivo físico:**
1. Activa **Opciones de desarrollador** → **Depuración USB**.
2. Conecta el dispositivo por USB.
3. Selecciónalo en el menú de dispositivos y presiona ▶ **Run**.

---

## 📁 Estructura del Proyecto

```
app/src/main/java/com/eam/blog/
│
├── EAMBlogApplication.kt          # Application class (Room lazy init)
│
├── data/
│   ├── local/
│   │   ├── AppDatabase.kt         # Base de datos Room (singleton)
│   │   ├── PostDao.kt             # DAO con operaciones CRUD
│   │   └── PostEntity.kt          # Entidad Room de Post
│   ├── preferences/
│   │   └── UserPreferencesManager.kt  # Sesión de usuario con DataStore
│   └── repository/
│       └── PostRepository.kt      # Fuente única de verdad (Room → dominio)
│
├── models/
│   ├── Post.kt                    # Modelo de dominio Post
│   └── User.kt                    # Modelo de dominio User + UserRole
│
├── navigation/
│   ├── AppNavigation.kt           # NavHost central con todas las rutas
│   └── Screen.kt                  # Rutas tipadas (sealed class)
│
├── screens/
│   ├── WelcomeScreen.kt           # Pantalla de bienvenida
│   ├── LoginScreen.kt             # Autenticación + selector de rol
│   ├── HomeScreen.kt              # Feed con estados: Loading / Error / Success
│   ├── CreatePostScreen.kt        # Formulario de creación de post
│   └── PostDetailScreen.kt        # Detalle con likes persistentes
│
├── viewmodel/
│   ├── PostViewModel.kt           # Estado de posts + PostsUiState
│   └── UserViewModel.kt           # Sesión del usuario
│
├── components/
│   ├── PostCard.kt                # Tarjeta de post reutilizable
│   └── TopBar.kt                  # Barra superior reutilizable
│
└── ui/theme/
    ├── Color.kt                   # Paleta de colores EAM
    ├── Theme.kt                   # Tema Material 3
    └── Type.kt                    # Tipografía
```

---

## 🏗️ Arquitectura

```
UI (Compose Screens)
       ↕
  ViewModels  ←─ StateFlow / collectAsState
       ↕
  Repository  ←─ Única fuente de verdad
      ↙  ↘
 Room DB   DataStore
(Posts)   (Sesión usuario)
```

---

## ✅ Criterios de Entrega Implementados

### 1. Interfaz y Layouts (>80%)
- ✅ 100% Jetpack Compose — cero XML de vistas
- ✅ Material Design 3 con paleta EAM (azul `#1565C0` / naranja `#FF6F00`)
- ✅ Layouts: `Scaffold`, `LazyColumn`, `Column`, `Row`, `Box`, `Card`
- ✅ Modo oscuro automático según configuración del sistema

### 2. Navegación entre Vistas (>70%)
- ✅ `NavHost` centralizado en `AppNavigation.kt`
- ✅ 5 rutas funcionales: Welcome → Login → Home → CreatePost → PostDetail
- ✅ Paso de argumentos: `postId` en la ruta de detalle
- ✅ Manejo correcto del back stack (botón Atrás del sistema)

### 3. Almacenamiento Local (>30%)
- ✅ **Room Database** — Posts persisten entre sesiones (`posts` table)
- ✅ **DataStore** — Sesión del usuario persiste entre reinicios
- ✅ Likes de posts se actualizan y persisten en Room
- ✅ Estados de UI: `Loading` / `Success` / `Error` (CA 3.3)
- ✅ Datos de demostración cargados automáticamente al primer inicio

### 4. Control de Versiones
- ✅ Repositorio Git con historial de commits
- ✅ README.md con instrucciones completas (este archivo)

---

## 📱 Flujo de Usuario

1. **Bienvenida** — Pantalla inicial con logo EAM.
2. **Login** — Ingresa email, contraseña y selecciona rol (Estudiante / Profesor / Admin).
3. **Home** — Feed de publicaciones ordenadas por fecha (datos desde Room).
4. **Crear Post** — Formulario con título y contenido; se guarda en Room al publicar.
5. **Detalle** — Lee el post completo, da like (se persiste), elimina si eres el autor.

---

## 🔮 Funcionalidades Futuras

- [ ] Edición de posts existentes
- [ ] Sección de comentarios funcional
- [ ] Imágenes adjuntas a los posts
- [ ] Autenticación real con backend (Firebase Auth)
- [ ] Sincronización en la nube (Firebase Firestore)

---

*Desarrollado como proyecto académico — Institución Universitaria EAM*
