# ForoHub API

API REST desarrollada con **Spring Boot 3** para gestionar un sistema de foros.  
Permite crear, consultar, actualizar y eliminar tópicos, protegidos por autenticación **JWT**.

Este proyecto fue desarrollado como parte del challenge **ForoHub** de Alura Latam.

---

## Tecnologías utilizadas

- **Java 17**
- **Spring Boot 3**
- **Spring Web**
- **Spring Security + JWT**
- **Spring Data JPA (Hibernate)**
- **MySQL**
- **Maven**
- **Swagger / OpenAPI (springdoc)**
- **JUnit 5 + Spring Boot Test + MockMvc**

---

## Funcionalidades principales

- **Autenticación JWT**
  - Login vía `/login` devolviendo un token JWT.
  - Protección de todos los endpoints (excepto `/login` y Swagger).
- **Gestión de tópicos (`/topicos`)**
  - Crear un tópico.
  - Listar tópicos (con paginación y filtros opcionales).
  - Consultar un tópico por ID.
  - Actualizar un tópico.
  - Eliminar un tópico (borrado lógico).
- **Manejo global de errores**
  - Validaciones (`@Valid`) con respuesta 400.
  - Recursos no encontrados (`404`).
  - Errores de negocio y `RuntimeException`.
- **Documentación con Swagger / OpenAPI**
- **Tests de integración** para `/login` y `/topicos`.

---

## Autenticación

La API utiliza **JWT (JSON Web Token)** para proteger todos los endpoints excepto el login y la documentación Swagger.

### Endpoint de login

`POST /login`

Request (JSON):

```json
{
  "email": "tu_usuario@correo.com",
  "password": "tu_password"
}
```

Respuesta:

```json
{
  "token": "jwt_token_aqui"
}
```

Este token debe enviarse en las siguientes solicitudes dentro del header:

```http
Authorization: Bearer TU_TOKEN
```

---

## Endpoints principales

### Autenticación

- **POST** `/login`  
  Devuelve un token JWT válido para usar en el resto de la API.

### Tópicos (`/topicos`)

- **POST** `/topicos`  
  Crear un nuevo tópico (requiere JWT).

- **GET** `/topicos`  
  Listar tópicos (requiere JWT).  
  Soporta paginación y filtros, por ejemplo:
  - `GET /topicos?page=0&size=10`
  - `GET /topicos?curso=Spring Boot&anio=2024`

- **GET** `/topicos/{id}`  
  Obtener el detalle de un tópico por ID (requiere JWT).

- **PUT** `/topicos/{id}`  
  Actualizar un tópico existente (requiere JWT).

- **DELETE** `/topicos/{id}`  
  Eliminar un tópico (borrado lógico, requiere JWT).

---

## Cómo ejecutar el proyecto

### 1. Clonar el repositorio

```bash
git clone https://github.com/EmmanuelR15/ForoHub.git
cd ForoHub
```

### 2. Configurar la base de datos

Crear la base de datos en MySQL:

```sql
CREATE DATABASE forohub;
```

Configurar credenciales en `src/main/resources/application.properties`  
(o copiar desde `application-example.properties`):

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/forohub
spring.datasource.username=your_db_username
spring.datasource.password=your_db_password

api.security.secret=your_jwt_secret
```

> **Nota**: El proyecto incluye un inicializador que crea (o corrige) un usuario por defecto `admin@forohub.com` con contraseña `admin123` si no existe.

### 3. Ejecutar el proyecto

Con Maven:

```bash
mvn spring-boot:run
```

La API estará disponible en:

```text
http://localhost:8080
```

---

## Documentación de la API (Swagger)

Con la aplicación en ejecución, puedes acceder a la documentación interactiva en:

```text
http://localhost:8080/swagger-ui.html
```

o directamente:

```text
http://localhost:8080/swagger-ui/index.html
```

---

## Tests

Para ejecutar los tests (incluyendo los de integración con `MockMvc`):

```bash
mvn test
```

Los tests validan:

- `POST /login` devuelve un JWT válido.
- `GET /topicos` sin token devuelve **403**.
- `GET /topicos` y `POST /topicos` con token devuelven **200/201**.

---

## Estructura del proyecto

```text
src/main/java/com/alura/forohub
 ├─ config       # Configuración de seguridad, inicialización de datos, etc.
 ├─ controller   # Controladores REST (Autenticación, Tópicos)
 ├─ dto          # DTOs de request/response
 ├─ entity       # Entidades JPA (Usuario, Topico, etc.)
 ├─ exception    # Manejo global de errores y excepciones de negocio
 ├─ repository   # Repositorios Spring Data JPA
 ├─ security     # Filtro JWT, servicio de tokens
 └─ service      # Lógica de negocio (Autenticación, Tópicos)

src/test/java/com/alura/forohub
 └─ ApiIntegrationTest.java  # Tests de integración básicos
```

---

## Autor

Desarrollado por **Emmanuel Ruiz** como parte del challenge **ForoHub** de Alura Latam.

