# Users CLI con DDD y arquitectura hexagonal

Ejemplo pedagógico simple para comprender las bases de Domain-Driven Design (DDD) y arquitectura hexagonal en Java, sin depender de frameworks avanzados ni contenedores de inyección de dependencias.

## Objetivo

El proyecto muestra cómo estructurar y organizar el código separando las reglas de negocio, los casos de uso, los puertos y los adaptadores.

La intención no es construir una aplicación lista para producción. El objetivo es facilitar el aprendizaje de los conceptos fundamentales antes de incorporar herramientas como Spring, bases de datos, proveedores de caché, ORM o mecanismos automáticos de inyección de dependencias.

## Casos de uso

La aplicación permite gestionar usuarios desde una interfaz de línea de comandos:

1. Registrar un usuario.
2. Buscar un usuario por ID.
3. Listar los usuarios registrados.

Los datos se almacenan en memoria durante la ejecución de la aplicación.

## Arquitectura

El proyecto aplica arquitectura hexagonal para mantener las reglas de negocio independientes de la interfaz de usuario y del mecanismo de persistencia.

```text
src/main/java/com/jcaa/udec/collections
├── domain
│   ├── core
│   │   ├── exception
│   │   ├── model
│   │   └── valueobject
│   └── port
│       └── out
├── application
│   └── service
├── adapter
│   └── persistence
│       └── memory
└── entrypoint
    ├── cli
    └── controller
```

### Dominio

Contiene el modelo `Usuario`, las excepciones y los Value Objects responsables de proteger las invariantes:

- `UsuarioId`
- `NombreUsuario`
- `Password`
- `Email`

### Aplicación

Contiene los servicios que coordinan los casos de uso y se comunican con el exterior mediante puertos.

### Adaptadores

Implementan persistencia en memoria para guardar y consultar usuarios. No son mocks: son implementaciones concretas no durables.

### Entrypoints

Incluyen la interfaz CLI y el controlador que transforma las entradas del usuario en comandos de aplicación.

## Decisiones pedagógicas

- Las dependencias se ensamblan manualmente en `Main`.
- No se utiliza Spring ni un contenedor de inyección de dependencias.
- No se utiliza una base de datos.
- No se utiliza ORM.
- No se utiliza caché.
- La persistencia en memoria permite observar con claridad el flujo entre capas.

## Requisitos

- Java 17 o superior.
- Maven 3.9 o superior.

## Ejecutar pruebas

```bash
mvn clean install
```

## Revisar cobertura

El build genera el reporte JaCoCo en:

```text
target/site/jacoco/index.html
```

Para revisar la cobertura diferencial respecto a `main`:

```bash
diff-cover target/site/jacoco/jacoco.xml --compare-branch=main
```
Debes instalar **diff-cover** que es una utilidad desarrollando sobre Python.

## Ejecutar la aplicación

```bash
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.jcaa.udec.Main
```

---

# Actividad final: consultas, base remota, exportación y notificación

## Relación con las actividades anteriores

Este repositorio es mi fork de las actividades anteriores del curso (CRUDL de Equipo con arquitectura hexagonal en Java, sin ORM). En esta actividad se conserva el menú de consola y el funcionamiento de los casos de uso de Usuario y de Equipo, y se agregan consultas JDBC sobre una base remota, exportación con el patrón Strategy y notificación por correo SMTP.

Mi CEA es el campeonato de fútbol.

## Requisitos

- JDK 17 o superior (probado con JDK 26) y Maven 3.9 o superior.
- Una base PostgreSQL remota en Supabase (Session pooler) y una cuenta SMTP en Brevo.

## Configuración (credenciales fuera del repositorio)

1. Copia `config.example.properties` como `config.local.properties` en la raíz del proyecto. Ese archivo está en `.gitignore` y no se sube.
2. Rellena los parámetros. También pueden definirse como variables de entorno, que tienen prioridad.

| Parámetro | Variable de entorno | Descripción |
|---|---|---|
| db.url | DB_URL | URL JDBC del Session pooler de Supabase (Connect, Direct connection string, Session pooler, JDBC), con `sslmode=require` |
| db.user | DB_USER | Usuario del pooler, con la forma `postgres.<id-del-proyecto>` |
| db.password | DB_PASSWORD | Contraseña de la base de datos del proyecto |
| smtp.host | SMTP_HOST | `smtp-relay.brevo.com` |
| smtp.port | SMTP_PORT | `587` (STARTTLS) |
| smtp.user | SMTP_USER | Login SMTP de Brevo |
| smtp.password | SMTP_PASSWORD | Clave SMTP generada en Brevo (no la contraseña de la cuenta) |
| mail.from | MAIL_FROM | Remitente verificado en Brevo |
| mail.to | MAIL_TO | Cuenta de prueba que recibe la notificación |

## Base de datos

Los scripts están en la carpeta `database/`: `ddl.sql` (tablas, claves e índices) y `dml.sql` (datos de prueba: 6 equipos, 3 estadios, 18 jugadores, 9 partidos y 24 goles). En el SQL Editor de Supabase se ejecuta primero `ddl.sql` y después `dml.sql`.

### Modelo entidad-relación y modelo relacional

El DER y el modelo relacional que corresponden a los scripts están en esta sección del README.

```mermaid
erDiagram
    EQUIPOS ||--o{ JUGADORES : tiene
    EQUIPOS ||--o{ PARTIDOS : "es local en"
    EQUIPOS ||--o{ PARTIDOS : "es visitante en"
    ESTADIOS ||--o{ PARTIDOS : alberga
    PARTIDOS ||--o{ GOLES : registra
    JUGADORES ||--o{ GOLES : anota
    EQUIPOS {
        int id_equipo PK
        string nombre
        string ciudad
        int anio_fundacion
    }
    ESTADIOS {
        int id_estadio PK
        string nombre
        int capacidad
    }
    JUGADORES {
        int id_jugador PK
        string nombre
        string posicion
        int dorsal
        int id_equipo FK
    }
    PARTIDOS {
        int id_partido PK
        date fecha
        int jornada
        int id_local FK
        int id_visitante FK
        int id_estadio FK
    }
    GOLES {
        int id_gol PK
        int id_partido FK
        int id_jugador FK
        int minuto
    }
```

Modelo relacional (PK en negrita, FK con #):

- equipos(**id_equipo**, nombre, ciudad, anio_fundacion)
- estadios(**id_estadio**, nombre, capacidad)
- jugadores(**id_jugador**, nombre, posicion, dorsal, #id_equipo)
- partidos(**id_partido**, fecha, jornada, #id_local, #id_visitante, #id_estadio)
- goles(**id_gol**, #id_partido, #id_jugador, minuto)

## Consultas implementadas

El listado de consultas del CEA no está numerado, por lo que se cita el enunciado original. Se ejecutan desde el menú de consola (opción 6, Consultas del campeonato) contra la base remota, con JDBC y `PreparedStatement`, sin ORM.

| Opción | Consulta | Enunciado original del CEA | Filtros | Resultado esperado con los datos de prueba |
|---|---|---|---|---|
| 2 | Partidos de una jornada (cruce de partidos, equipos y estadios) | "Listar todos los partidos programados." (filtrada por jornada) | Número de jornada | Con jornada 1: 3 partidos (Tiburones de Cartagena vs Halcones de Barranquilla, Leones de Medellin vs Aguilas de Cali, Jaguares de Bogota vs Delfines de Santa Marta) |
| 3 | Máximos goleadores (agregación con COUNT y GROUP BY) | "Listar los goleadores del campeonato." | Cantidad de goleadores a mostrar | Con 5: Mateo Salazar 5, Camilo Herrera 4, Carlos Mendoza 4, Felipe Gomez 4, Jorge Diaz 2 |
| 4 | Partidos en un estadio por rango de fechas (cruce de cuatro tablas) | "Obtener detalles sobre los estadios donde se jugarán los partidos." (filtrada por estadio y fechas) | Nombre del estadio, fecha inicial y fecha final | Con `Estadio Heroes del Caribe` del 2026-03-01 al 2026-03-31: 3 partidos (jornadas 1, 2 y 3) |
| 6 | Clasificación de los equipos (agregación con CTE, COUNT FILTER, SUM y GROUP BY) | "Mostrar la clasificación de los equipos." | Ninguno | Jaguares de Bogota 7 puntos, Tiburones de Cartagena 7, Aguilas de Cali 5, Leones de Medellin 5, Halcones de Barranquilla 0, Delfines de Santa Marta 0 |
| 7 | Enfrentamientos previos entre dos equipos (cruce de cuatro tablas y subconsultas) | "Consultar los enfrentamientos previos entre dos equipos." | Nombre del primer equipo y del segundo | Con `Tiburones de Cartagena` y `Halcones de Barranquilla`: 2026-03-01, jornada 1, resultado 2 a 1 en Estadio Heroes del Caribe |

Consultas adicionales de apoyo, que no figuran en el listado del CEA: opción 1 (jugadores de un equipo, con filtro por nombre del equipo) y opción 5 (goles a favor por equipo).

## Exportación con el patrón Strategy

Después de cada consulta se puede exportar el resultado. El contrato común es `ExportadorReportePort` (puerto de salida) y hay un exportador por formato: `ExportadorJson`, `ExportadorExcel` y `ExportadorPdf`, en `adapter/export`. `ExportarResultadoService` es el contexto que elige la estrategia según el formato. Los archivos se generan en la carpeta `reports/`, que no se sube a Git.

## Notificación por correo

Después de exportar se puede enviar una notificación con el nombre de la consulta, la fecha, el formato y la cantidad de registros. Se usan `EmailSenderPort` (puerto de salida) y `JavaMailEmailSenderAdapter` (adaptador SMTP), configurado con Brevo. El correo no incluye contraseñas.

## Manejo de fallos

- Si la base remota no responde o rechaza la conexión, la consola informa el error y vuelve al menú de consultas.
- Si falla el envío del correo, el archivo exportado se conserva y la consola muestra por separado el resultado de la exportación y el estado de la notificación.

## Flujo de trabajo en Git

Cada funcionalidad se desarrolló en una rama corta y se integró a `main` de este fork mediante Pull Request, con mensajes siguiendo Conventional Commits: `chore/database-scripts-and-config`, `feature/jdbc-consultas-campeonato`, `feature/consultas-menu`, `feature/export-strategy-json`, `feature/export-excel`, `feature/export-pdf`, `feature/email-notification` y `docs/readme-final`.

## Cómo ejecutar

```
mvn compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.mainClass=com.jcaa.udec.collections.entrypoint.cli.EquipoApp
```

En el menú principal, la opción 6 abre las consultas del campeonato.