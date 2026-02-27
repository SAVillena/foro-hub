# Foro Hub API REST

<p align="center">
   <img src="https://img.shields.io/badge/Spring_Boot-3.4.3-brightgreen.svg"/>
   <img src="https://img.shields.io/badge/Java-17-orange.svg"/>
   <img src="https://img.shields.io/badge/MySQL-8.4-blue.svg"/>
   <img src="https://img.shields.io/badge/Docker-Enabled-blueviolet.svg"/>
</p>

## 📝 Descripción
Este proyecto corresponde al Challenge final del curso de backend de **Spring Boot 3 desarrollado por Alura Latam**. 
El objetivo es construir una API RESTful para un Foro llamado **Foro Hub**, el cual permite a los usuarios crear, consultar, actualizar y eliminar tópicos de discusión enfocados en cursos de programación.

La API asegura las rutas usando autenticación stateless mediante JSON Web Tokens (JWT) a través de Spring Security. La base de datos es MySQL levantada localmente usando Docker, e inicialmente construida por medio de herramientas de migración para versionado como Flyway.

## 🛠️ Tecnologías y Herramientas utilizadas
- **Java 17**
- **Spring Boot 3.4.3**
  - Spring Web (MVC)
  - Spring Data JPA (Hibernate)
  - Spring Security
  - API Validation
- **Auth0 java-jwt** (Generación y validación HMAC256)
- **MySQL 8.4**
- **Flyway** (Migrations)
- **Lombok** (Reducción de Boilerplate)
- **Docker & Docker Compose**
- **Maven** (Gestión de Dependencias)

## 🚀 Instalación y Despliegue Local

1. Clonar el repositorio.
2. Asegúrate de tener Docker corriendo en el ambiente. Ejecutar el `docker-compose.yml` para inicializar el contenedor de base de datos MySQL 8 asegurando que el puerto local `3307` esté disponible.
   ```bash
   docker-compose down -v && docker-compose up -d
   ```
3. Ejecutar Spring Boot (Automáticamente aplicará las migraciones de Flyway a la base de datos `forohub_db`).
   ```bash
   mvnw.cmd spring-boot:run
   ```

*NOTA:* El servidor local correrá por defecto en el puerto **8081**.

### Creación de Usuarios Locales
Para entrar al sistema es necesario al menos un usuario en la tabla. Ejecuta esto en otra terminal para insertar un usuario/curso mock en el contenedor de base de datos de Docker que tiene la contraseña encriptada en *BCrypt* (*'123456'*):
```bash
docker exec -it forohub-mysql mysql -u alura -palura_password forohub_db -e "INSERT INTO usuarios (nombre, correo_electronico, contrasena) VALUES ('Usuario Prueba', 'sergio@email.com', '\$2a\$10\$Y50UaMFOxteibQEYLrwuHeehHYfcoafCopUazP12.rqB41bsolF5.'); INSERT INTO cursos (nombre, categoria) VALUES ('Spring Boot 3', 'Programacion');"
```

## 🔐 Endpoints y Autenticación

Todos los endpoints (excepto `/login`) requieren autenticación mediante un **Bearer Token**.

### 1. Obtener Token JWT
- **POST** `http://localhost:8081/login`
- **Body JSON:**
  ```json
  {
    "correoElectronico": "sergio@email.com",
    "contrasena": "123456"
  }
  ```
- **Retorna:** `200 OK` con un token JWT válido por 2 horas en el sistema.

### 2. Crear Tópico
- **POST** `http://localhost:8081/topicos`  *(Requiere Bearer Token)*
- **Body JSON:**
  ```json
  {
    "titulo": "Duda con Spring",
    "mensaje": "No me corre la aplicación",
    "autorId": 1,
    "cursoId": 1
  }
  ```

### 3. Mostrar Todos los Tópicos
- **GET** `http://localhost:8081/topicos` *(Requiere Bearer Token)*
- Obtiene una lista `Pageable` con diseño en paginación ordenadas por `fechaCreacion`.

### 4. Mostrar Detalle de Tópico por ID
- **GET** `http://localhost:8081/topicos/{id}` *(Requiere Bearer Token)*

### 5. Actualizar Tópico
- **PUT** `http://localhost:8081/topicos/{id}` *(Requiere Bearer Token)*
- Permite actualizar el título y mensaje del tópico.

### 6. Eliminar Tópico
- **DELETE** `http://localhost:8081/topicos/{id}` *(Requiere Bearer Token)*

## 🌟 Desarrollado para:
**Alura Latam** - Formación Spring Boot Backend API Rest.
