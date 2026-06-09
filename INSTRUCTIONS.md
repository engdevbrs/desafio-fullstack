# Instrucciones de ejecución

## Prerrequisitos

| Herramienta | Versión mínima | Nota |
|-------------|----------------|------|
| Java        | 17             | Requerido |
| Node.js     | 18             | Requerido |
| pnpm        | 8              | Requerido |
| Maven       | 3.9            | Opcional — el proyecto incluye Maven Wrapper (`./mvnw`) |

> El backend incluye el **Maven Wrapper**, por lo que no es necesario tener Maven instalado: basta con Java 17. Usa `./mvnw` (Linux/macOS) o `mvnw.cmd` (Windows). El wrapper descarga automáticamente la versión correcta de Maven la primera vez.

---

## Backend

```bash
cd backend
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

Recursos adicionales una vez levantado:

| Recurso         | URL                                    |
|-----------------|----------------------------------------|
| Swagger UI      | http://localhost:8080/swagger-ui.html  |
| OpenAPI JSON    | http://localhost:8080/api-docs         |
| Consola H2      | http://localhost:8080/h2-console       |

Credenciales consola H2:
- JDBC URL: `jdbc:h2:mem:usersdb`
- Usuario: `sa`
- Contraseña: *(vacía)*

Para construir el artefacto sin ejecutarlo:

```bash
cd backend
./mvnw clean package
java -jar target/users-api-1.0.0.jar
```

### Pruebas y cobertura

```bash
cd backend
./mvnw test
```

Para ejecutar las pruebas y generar el reporte de cobertura (JaCoCo):

```bash
cd backend
./mvnw clean verify
```

La verificación falla si la cobertura de líneas baja del 80%. El reporte HTML queda en `target/site/jacoco/index.html`.

---

## Frontend

```bash
cd frontend
pnpm install
pnpm dev
```

La interfaz queda disponible en `http://localhost:5173`.

> El servidor de desarrollo incluye un proxy hacia `http://localhost:8080`, por lo que el backend debe estar corriendo antes de usar la interfaz.

Para construir para producción:

```bash
cd frontend
pnpm build
pnpm preview
```

---

## Ejecución completa (dos terminales)

**Terminal 1 — Backend:**
```bash
cd backend && ./mvnw spring-boot:run
```

**Terminal 2 — Frontend:**
```bash
cd frontend && pnpm install && pnpm dev
```

Abrir `http://localhost:5173` en el navegador.
