# Ale y Leo – Catálogo de artesanías (DSY1105 · Desarrollo de Aplicaciones Móviles)

Aplicación móvil para una tienda de artesanías chilenas: catálogo por categorías, favoritos,
carro de compras, solicitudes de compra con seguimiento de estado, lector de QR para la feria,
cambio de contraseña y panel de la propietaria con historial de actividad.

Todo lo que se hace en la app queda registrado en el **backend (MySQL)** y en la **base local (Room)**.

## Estructura del repositorio
| Carpeta | Contenido | Se abre con |
|---|---|---|
| [`app-android/`](app-android) | App Android: Kotlin + Jetpack Compose (Material 3), MVVM, Room, Retrofit | Android Studio |
| [`backend/`](backend) | API REST: Java 21 + Spring Boot 4, Spring Security + JWT, MySQL | IntelliJ IDEA |

## Arquitectura
```
App (View → ViewModel → Repository) ──Retrofit/HTTP + JWT──> Backend (Controller → Service → Repository) ──JPA──> MySQL
                         │
                         └── Room (copia local)
```
Cada acción se envía primero al backend; si responde OK se guarda también en Room.
Si el backend no responde, la app muestra "No se pudo conectar con el servidor" y no guarda nada.

## Cómo ejecutarlo
1. **XAMPP** → Start en **MySQL** (puerto 3306).
2. **IntelliJ** → abrir `backend/` → ejecutar `AleYLeoBackendApplication`.
   La base `aleyleo` y los datos de prueba se crean solos. Probar: http://localhost:8080/api/productos
3. **Android Studio** → abrir `app-android/` → ejecutar en el emulador (la app usa `http://10.0.2.2:8080/`).

## Cuentas de prueba (datos ficticios)
| Rol | Correo | Clave |
|---|---|---|
| Cliente | cliente@aleyleo.cl | cliente123 |
| Propietaria | admin@aleyleo.cl | admin123 |

## Pruebas
- App: `app-android/app/src/test/.../ValidacionesTest.kt`
- Backend: `backend/src/test/.../PedidoServiceTest.java`
- API: colección Postman en `backend/postman/`

> MVP académico en entorno controlado. Todos los datos son ficticios.
