# ms-tecnologia

## Levantar bases de datos

```bash
docker compose up -d
docker compose ps
docker compose down        # detener
docker compose down -v     # detener y borrar datos
```

## Ejecutar el microservicio

La configuración de base de datos se toma de variables de entorno:

| Variable      | Obligatoria | Valor por defecto                               |
|---------------|-------------|-------------------------------------------------|
| `DB_USERNAME` | sí          | —                                               |
| `DB_PASSWORD` | sí          | —                                               |
| `DB_URL`      | no          | `r2dbc:mysql://localhost:3306/tecnologia_db`    |
| `SERVER_PORT` | no          | `8081`                                          |

```bash
DB_USERNAME=<usuario> DB_PASSWORD=<clave> ./gradlew bootRun
```

Swagger UI: http://localhost:8081/swagger-ui.html

## Pruebas

```bash
./gradlew clean build      # tests unitarios + integración (Testcontainers con MySQL 8, requiere Docker en ejecución)
```

Reporte de cobertura: `build/reports/jacoco/test/html/index.html`.
