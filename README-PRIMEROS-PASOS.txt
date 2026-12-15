LEVEL-UP GAMER - BACKEND SPRING BOOT

REQUISITOS
- JDK 21 instalado.
- IntelliJ IDEA.
- MySQL Server y MySQL Workbench (o servicio MySQL equivalente).

BASE DE DATOS
1. Abre MySQL Workbench.
2. Ejecuta:
   CREATE DATABASE levelup_gamer;
3. Edita src/main/resources/application.properties:
   DB_USER: por defecto root
   DB_PASSWORD: escribe tu contraseña de MySQL después de los dos puntos en spring.datasource.password.
   Alternativamente configura las variables de entorno DB_USER y DB_PASSWORD.
4. No compartas ni subas tus contraseñas a GitHub.

ABRIR EN INTELLIJ
1. Descomprime el ZIP.
2. IntelliJ > Open > selecciona la carpeta levelup-backend (la que contiene pom.xml).
3. Si pregunta, elige Load Maven Project.
4. Configura Maven home path como Bundled (Maven 3), si está disponible.
5. Espera a que descargue dependencias.
6. Ejecuta LevelUpGamerApplication.java.

ENDPOINTS
GET    http://localhost:8080/api/productos
GET    http://localhost:8080/api/productos/1
POST   http://localhost:8080/api/productos       (ADMIN + JWT)
PUT    http://localhost:8080/api/productos/1     (ADMIN + JWT)
DELETE http://localhost:8080/api/productos/1     (ADMIN + JWT)
POST   http://localhost:8080/api/auth/registro
POST   http://localhost:8080/api/auth/login
Swagger: http://localhost:8080/swagger-ui/index.html

REGISTRO Y ADMINISTRADOR
- El registro público crea siempre usuarios CLIENTE.
- Para crear un ADMIN de prueba, registra primero un usuario desde /api/auth/registro.
- Luego, en MySQL Workbench ejecuta:
  UPDATE usuarios SET rol='ADMIN' WHERE email='tu-correo@ejemplo.com';
- Inicia sesión de nuevo para recibir un JWT con rol ADMIN.
- Nunca agregues un selector público de rol ADMIN al formulario de registro.

IMPORTANTE
Este backend se entrega como base funcional de desarrollo y está configurado para MySQL.
La integración React requiere conectar el frontend a estos endpoints y enviar Authorization: Bearer <token>
en las operaciones administrativas. El token debe manejarse con cuidado; para producción se recomienda
cookie HttpOnly + Secure + SameSite y HTTPS. No uses esta clave JWT de ejemplo en producción.
