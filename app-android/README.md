# Ale y Leo – App Android v3 (Kotlin + Jetpack Compose + Retrofit + Room)

Catálogo de artesanías con favoritos, carro, solicitudes de compra, estados de pedido,
lector de QR, cambio de contraseña, panel de la propietaria e historial de actividad.

**Fase 3:** la app está conectada al backend Spring Boot (`AleYLeo-Backend`).
Cada acción se envía primero al backend; si responde OK, se guarda también en Room.
Si el backend está apagado aparece **"No se pudo conectar con el servidor"** y no se guarda nada.

## Cómo ejecutarla
1. Encender el backend (ver su README): XAMPP → MySQL **Start**, luego IntelliJ → ▶ `AleYLeoBackendApplication`.
2. Android Studio → **Open** → esta carpeta. Esperar el *Gradle Sync*.
3. **Desinstalar la versión anterior de la app del emulador** (cambiaron las tablas de Room).
4. Ejecutar en el emulador. La app usa `http://10.0.2.2:8080/` (= localhost del computador).
5. Cuentas de prueba (están en el backend):
   - Cliente: `cliente@aleyleo.cl` / `cliente123`
   - Propietaria: `admin@aleyleo.cl` / `admin123`

## Qué queda registrado (backend MySQL + Room)
| Acción en la app | Backend | Room |
|---|---|---|
| Registro / inicio de sesión / cierre de sesión | usuario + actividad | usuario, sesion (token), actividad |
| Cambio de contraseña, editar perfil | usuario + actividad | usuario, actividad |
| Favoritos y carro | favorito, carro_item + actividad | favorito, carro, actividad |
| Compra | pedido, pedido_detalle, stock + actividad | pedido, pedido_detalle, actividad |
| Estados de pedido, productos, categorías, fotos | tablas + actividad | tablas, actividad |

## Packages
| Package | Responsabilidad |
|---|---|
| `model` | Entidades de Room (tablas): Usuario, Sesion (con token), Categoria, Producto, Favorito, Carro, Pedido, PedidoDetalle, Actividad |
| `dao` | Consultas SQL (@Query, @Insert, @Update, @Delete) |
| `database` | `AppDatabase` (Room 3, singleton) |
| `remote` | Retrofit: `RetrofitClient`, `AleYLeoApi` (endpoints), `ApiDto` (JSON), `ErrorApi` (mensajes de error) |
| `repository` | Intermediario: llama al backend y luego guarda en Room |
| `viewmodel` | Estado de cada pantalla y lógica (MVVM) |
| `view` / `view.admin` | Pantallas Compose del cliente y de la propietaria |
| `ui.components` | Componentes reutilizables |
| `navigation` | `Routes`, `AppNavigation` (NavHost) y `Navegacion` (irA, irYLimpiar) |
| `util` | Validaciones, formato, hash de contraseñas y QR |

## Probar el QR
Abrir **Etiquetas_QR_Ale_y_Leo.pdf** y tocar la pestaña *Escanear*, o escribir `ALEYLEO:PRODUCTO:1`.

Pruebas unitarias: `app/src/test/.../ValidacionesTest.kt` (clic derecho → Run).
