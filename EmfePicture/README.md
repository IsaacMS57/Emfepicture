# EmfePicture

App Android (Kotlin) para subir imágenes/archivos que todos los usuarios pueden
ver, pero que solo su dueño puede editar/eliminar.

## Cómo está construida la app

- **Lenguaje:** Kotlin
- **UI:** XML clásico (Activities), sin Jetpack Compose, para que sea fácil de leer y modificar
- **Backend:** Firebase (Authentication + Firestore + Storage)
- **Carga de imágenes:** Glide
- **Cámara:** `ActivityResultContracts.TakePicture()` + `FileProvider`

### Pantallas
1. `LoginActivity` — usuario / contraseña, con enlace a "Crear cuenta"
2. `RegisterActivity` — crea la cuenta en Firebase Auth + guarda username en Firestore
3. `MainMenuActivity` — 4 botones: Agregar Tarjeta / Tarjetas Creadas / Perfil / Cerrar sesión
4. `AddCardActivity` — cámara o selector de archivos, botones "Subir" y "Eliminar"
5. `CreatedCardsActivity` — lista todas las tarjetas (RecyclerView), checkbox de borrado solo visible en las tuyas
6. `ProfileActivity` — muestra usuario y contraseña (con botón mostrar/ocultar), y cerrar sesión

### ¿Por qué "usuario" en vez de correo?
Firebase Authentication (en su forma más simple y gratuita) trabaja con
email + password. Para que la persona solo vea "Usuario" y "Contraseña"
como pediste, la app arma internamente un correo falso:

```
usuario123  →  usuario123@emfepicture.app
```

Eso se hace en `LoginActivity.kt` y `RegisterActivity.kt`. Es una técnica
común y no tiene costo extra ni requiere servidor de correo real.

### ¿Por qué se guarda la contraseña en Firestore si eso no es seguro?
Me pediste que Perfil muestre la contraseña. Firebase Auth **no permite
leer la contraseña de un usuario una vez creada** (ni siquiera tú como
admin puedes verla), así que la única forma de "mostrarla" es guardarla
aparte, en texto plano, en Firestore. **Te lo advierto honestamente:**
esto es mala práctica de seguridad en una app real con usuarios reales,
porque cualquiera con acceso a la base de datos vería las contraseñas de
todos. Para un proyecto escolar/de práctica no pasa nada, pero si esta
app va a tener usuarios reales, te recomiendo:
- Quitar la pantalla de "ver contraseña" y dejar solo "Cambiar contraseña"
  (usando `updatePassword()` de Firebase Auth), o
- Como mínimo, cifrar la contraseña antes de guardarla.

---

## Paso a paso: crear el proyecto de Firebase (gratis)

1. Ve a https://console.firebase.google.com
2. Clic en **"Agregar proyecto"** → nómbralo `EmfePicture` → siguiente → siguiente → Crear proyecto
3. Dentro del proyecto, clic en el ícono de Android (</>) para "Agregar app"
4. **Nombre del paquete Android:** escribe exactamente `com.emfe.picture`
   (debe coincidir con `applicationId` del `app/build.gradle`)
5. Descarga el archivo **`google-services.json`** que te da Firebase
6. Copia ese archivo dentro de la carpeta `app/` de este proyecto
   (mismo nivel que `app/build.gradle`)
7. En el menú lateral de Firebase, activa:
   - **Authentication** → pestaña "Sign-in method" → habilita **Correo electrónico/contraseña**
   - **Firestore Database** → "Crear base de datos" → modo producción → elige la región más cercana
   - **Storage** → "Comenzar" → modo producción
8. Ve a **Firestore → Reglas** y pega el contenido del archivo `firestore.rules` de este repo
9. Ve a **Storage → Reglas** y pega el contenido del archivo `storage.rules` de este repo
10. Publica ambas reglas

Con el plan gratuito **Spark** (sin tarjeta de crédito) tienes:
- Storage: 5 GB almacenados + 1 GB de descarga por día
- Firestore: 1 GB almacenado + 50,000 lecturas / 20,000 escrituras por día
- Authentication: usuarios ilimitados

Para una app de prácticas o incluso un lanzamiento pequeño, es más que
suficiente y no cuesta nada.

---

## Paso a paso: abrir el proyecto en Android Studio

1. Abre Android Studio → "Open" → selecciona la carpeta `EmfePicture`
2. Espera a que Gradle sincronice (la primera vez descarga dependencias, tarda unos minutos)
3. Confirma que `app/google-services.json` ya esté copiado (paso anterior)
4. Conecta un celular Android (con "Depuración USB" activada) o crea un emulador
5. Clic en ▶ Run

Si Gradle marca error de "wrapper" faltante, en Android Studio ve a
**File → Sync Project with Gradle Files**, o dile a Android Studio que
genere el wrapper automáticamente (lo hace solo al abrir el proyecto).

---

## Paso a paso: subir el proyecto (código) a GitHub

Aclaración importante: este repositorio de GitHub va a guardar el
**código fuente** de la app (los archivos .kt, .xml, etc.), **no las
imágenes que suban los usuarios** — esas viven en Firebase Storage, como
se explicó al inicio.

1. Crea una cuenta en https://github.com si no tienes
2. En GitHub, clic en **"New repository"**
   - Nombre: `EmfePicture`
   - Puede ser público o privado (gratis en ambos casos)
   - NO marques "Add a README" (ya tenemos uno)
3. En tu computadora, abre una terminal dentro de la carpeta del proyecto:

```bash
cd ruta/a/EmfePicture
git init
git add .
git commit -m "Primera versión de EmfePicture"
git branch -M main
git remote add origin https://github.com/TU-USUARIO/EmfePicture.git
git push -u origin main
```

4. Si te pide usuario/contraseña y falla: GitHub ya no acepta contraseña
   normal por HTTPS. Debes crear un **Personal Access Token**:
   GitHub → Settings → Developer settings → Personal access tokens →
   Generate new token → cópialo y úsalo como "contraseña" al hacer push.
   (O más fácil: usa **GitHub Desktop**, que maneja el login por ti.)

5. Ya que quedó subido, cada vez que hagas cambios:

```bash
git add .
git commit -m "Descripción del cambio"
git push
```

**Recuerda:** `app/google-services.json` está en `.gitignore` a propósito,
para no subir tus claves de Firebase a un repo público. Si tu repo es
privado y quieres subirlo de todas formas, quita esa línea del `.gitignore`.

---

## Sobre tu pregunta original: ¿se puede usar GitHub como almacén de imágenes?

Resumen (ya lo hablamos antes de generar el proyecto):
- Técnicamente se puede subir un archivo a un repo por API, pero
  requiere un token con permisos de escritura, y ese token **no se puede
  esconder dentro de una app Android** sin arriesgarte a que lo roben.
- GitHub no fue diseñado para servir imágenes a muchos usuarios con
  reglas de permisos por archivo (como "solo el dueño edita").
- Límite práctico de GitHub: ~100 MB por archivo, repos recomendados <1 GB.
- Por eso esta app usa **Firebase Storage**, gratis hasta 5 GB, con
  reglas de seguridad reales por usuario (ver `storage.rules`).

Si en el futuro quieres investigar la ruta de GitHub de todos modos (por
ejemplo, para aprender sobre backends propios), la forma correcta sería
montar un pequeño servidor (Node.js, por ejemplo) que reciba la imagen de
la app, valide al usuario, y sea ese servidor —no la app— quien tenga el
token y suba a GitHub. Es más trabajo y no aporta ninguna ventaja real
frente a Firebase para este caso.
