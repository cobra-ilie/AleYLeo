# Ale y Leo – Backend v3 (Spring Boot + MySQL + JWT)

API REST de la tienda de artesanías **Ale y Leo**. Todo lo que se hace en la app Android
(registro, inicio de sesión, cambio de clave, favoritos, carro, compras, cambios de estado,
mantención de productos y categorías) queda guardado en MySQL y en la tabla `actividad`.

## Tecnologías
- Java 21, Spring Boot 4.1.2 (Web MVC, Data JPA, Validation, Security)
- MySQL / MariaDB de XAMPP (puerto 3306)
- JWT (JJWT 0.12.6) + BCrypt
- Arquitectura: Controller → Service → Repository, con DTO

## Cómo ejecutarlo
1. Abrir **XAMPP Control Panel** y presionar **Start** en **MySQL** (debe quedar en verde).
2. Abrir esta carpeta en **IntelliJ IDEA** (File → Open → carpeta `AleYLeo-Backend`).
   Esperar que Maven descargue las dependencias.
3. Revisar `src/main/resources/application.properties`:
   - `spring.datasource.password=` está vacía (XAMPP viene sin clave).
   - Si al iniciar aparece **Access denied for user 'root'**, escribir la clave: `spring.datasource.password=root`.
4. Ejecutar `AleYLeoBackendApplication` (botón ▶ verde).
   La base `aleyleo` y sus tablas se crean solas y se cargan los datos iniciales.
5. Probar en el navegador: http://localhost:8080/api/productos

Desde el emulador Android la app usa `http://10.0.2.2:8080/`.

## Usuarios de prueba
| Rol | Correo | Clave |
|---|---|---|
| Propietaria (ADMIN) | admin@aleyleo.cl | admin123 |
| Cliente | cliente@aleyleo.cl | cliente123 |

## Endpoints
| Método | Ruta | Quién |
|---|---|---|
| POST | /api/auth/registro | público |
| POST | /api/auth/login | público |
| POST | /api/auth/logout | con token |
| GET / PUT | /api/usuarios/me | con token |
| PUT | /api/usuarios/me/clave | con token |
| GET | /api/categorias, /api/productos, /api/productos/{id} | público |
| POST / PUT / DELETE | /api/categorias, /api/productos | ADMIN |
| POST | /api/productos/{id}/imagen (multipart `imagen`) | ADMIN |
| GET / POST / DELETE | /api/favoritos, /api/favoritos/{productoId} | CLIENTE |
| GET / PUT / DELETE | /api/carro, /api/carro/{productoId} | CLIENTE |
| POST | /api/pedidos | CLIENTE |
| GET | /api/pedidos/mis-pedidos | CLIENTE |
| GET | /api/pedidos?estado= | ADMIN |
| PUT | /api/pedidos/{id}/estado | ADMIN |
| GET | /api/actividad?accion= | ADMIN |

Las rutas protegidas llevan el header `Authorization: Bearer <token>`.

## Postman
Importar `postman/AleYLeo_v3.postman_collection.json`. Ejecutar primero
"Login cliente" y "Login propietaria": el token se guarda solo en las variables.

## MySQL Workbench
`sql/aleyleo_mysql.sql` tiene el modelo de tablas y consultas útiles, por ejemplo:
```sql
SELECT * FROM actividad ORDER BY fecha DESC;
```

## Pruebas unitarias
`src/test/java/.../service/PedidoServiceTest.java` (JUnit 5 + Mockito):
clic derecho → Run.
