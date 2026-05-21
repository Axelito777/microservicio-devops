# 🛒 Microservicio de Inventario — MS-INVENTARIO

Microservicio desarrollado en Java con Spring Boot para la gestión de inventario de una tienda. Permite administrar productos con su stock, descripción, nombre y demás atributos relacionados.

**Integrantes:**
- Axel Subiabre
- Matias Molina

**Asignatura:** Ingeniería DevOps — DOY0101  
**Institución:** Duoc UC

---

## 📋 Descripción del Proyecto

Este repositorio corresponde a la Evaluación Parcial N°1 de la asignatura Ingeniería DevOps. El objetivo es implementar un flujo de trabajo DevOps completo utilizando Git, GitHub y GitHub Actions sobre un microservicio de inventario previamente desarrollado.

---

## 🌿 Estrategia de Ramificación — GitFlow

Se eligió **GitFlow** como estrategia de ramificación por las siguientes razones:

- Permite separar claramente el código en producción (`main`) del código en desarrollo (`develop`).
- Facilita el trabajo colaborativo en paralelo mediante ramas `feature/`.
- Permite gestionar errores críticos de forma ordenada mediante ramas `hotfix/` sin interrumpir el desarrollo normal.
- Es ideal para proyectos con ciclos de desarrollo estructurados y entregas definidas.

### Diagrama del flujo

```
main
 └── develop
       ├── feature/modelo-producto
       └── feature/controller-producto

main ←── hotfix/error (arreglo urgente directo a main)
```

---

## 🌱 Naming de Ramas

| Prefijo | Uso | Ejemplo |
|---|---|---|
| `main` | Código estable en producción | `main` |
| `develop` | Integración y pruebas | `develop` |
| `feature/` | Nueva funcionalidad | `feature/modelo-producto` |
| `hotfix/` | Arreglo urgente en producción | `hotfix/error` |

### Ramas del proyecto

- `main` — código base del microservicio
- `develop` — rama de integración
- `feature/modelo-producto` — se agregó el modelo de producto
- `feature/controller-producto` — se agregó el controlador de producto
- `hotfix/error` — se corrigió un error crítico en producción

---

## 📝 Convenciones de Commits

Se utilizó el estándar **Conventional Commits** para mantener trazabilidad del código:

| Prefijo | Uso |
|---|---|
| `feat:` | Nueva funcionalidad |
| `fix:` | Corrección de un error |
| `hotfix:` | Arreglo urgente en producción |
| `ci:` | Cambios en la configuración de CI/CD |
| `docs:` | Cambios en documentación |
| `refactor:` | Refactorización de código |

### Ejemplos

```
feat: agrega modelo de producto con atributos nombre, stock y descripcion
fix: corrige validacion de stock negativo
hotfix: corrige error critico en endpoint de productos
ci: agrega github actions para CI pipeline
docs: actualiza README con convenciones del equipo
```

---

## 🔀 Flujo de Merge

### Features → Develop
1. Se crea la rama `feature/` desde `develop`
2. Se realizan los cambios y se hace `push`
3. Se abre un **Pull Request** hacia `develop`
4. El compañero revisa y aprueba
5. Se realiza el merge

### Develop → Main
1. Una vez probados todos los cambios en `develop`
2. Se abre un **Pull Request** hacia `main`
3. Se revisa y aprueba
4. Se realiza el merge

### Hotfix → Main y Develop
1. Se crea la rama `hotfix/` desde `main`
2. Se corrige el error
3. Se abre **Pull Request** hacia `main`
4. Se abre **Pull Request** hacia `develop` (para mantenerla actualizada)

---

## 👥 Estrategia de Revisión de Pull Requests

- Todo Pull Request debe ser revisado y aprobado por el compañero antes del merge.
- No se permite hacer merge directo a `main` sin Pull Request.
- Se deben revisar los cambios en el código antes de aprobar.
- En caso de conflictos, se resuelven en conjunto antes del merge.

---

## ⚙️ GitHub Actions — CI Pipeline

Se configuró un workflow de integración continua en `.github/workflows/ci.yml` que se ejecuta automáticamente en los siguientes eventos:

- **Push a `develop`** — compila y testea los cambios nuevos
- **Pull Request a `main`** — valida que el código esté listo para producción

### ¿Qué hace el pipeline?

1. Clona el repositorio
2. Configura Java 17
3. Compila el proyecto con Maven (`mvn compile`)
4. Ejecuta los tests (`mvn test`)

### Rol en CI/CD

Este pipeline cumple la función de **Integración Continua (CI)**, automatizando la verificación del código cada vez que se integran cambios. Permite detectar errores de compilación o tests fallidos antes de llegar a producción, reduciendo el riesgo de desplegar código defectuoso.

---

## 📌 Conclusiones

### Axel Subiabre
*Me parecio una evaluacion muy llamativa ya que yo no tenia un conocimiento muy claro de como usar github y con esta evaluacion pude aprender a trabajar github mas profesionalmente*

### Matias Molina
*Durante el desarrollo de este proyecto pude comprender de mejor manera cómo funciona el trabajo colaborativo utilizando Git y GitHub. Al principio me costó entender el uso de ramas y la diferencia entre main y develop, pero a medida que avanzamos fui logrando mayor claridad en el uso de GitFlow.

Considero que una de las partes más importantes fue la simulación del trabajo en equipo, ya que tuvimos que coordinarnos para no sobrescribir cambios y utilizar correctamente los pull requests. Esto me permitió entender la importancia de la comunicación y la organización en proyectos reales.

---

## 🛠️ Tecnologías

- Java 17
- Spring Boot
- Maven
- Git / GitHub
- GitHub Actions

---

## 🚀 EP2 — Pipeline CI/CD

Esta sección documenta la implementación del pipeline completo para la Evaluación Parcial N°2, cubriendo contenedores, pruebas, seguridad, despliegue y orquestación.

---

### Diagrama del Pipeline

```mermaid
flowchart LR
    A([Push / PR]) --> B

    subgraph JOB1["① test"]
        B[Checkout] --> C[Setup Java 17]
        C --> D[Cache Maven]
        D --> E[mvn test -Dspring.profiles.active=test]
        E --> F[Upload surefire-reports]
    end

    subgraph JOB2["② security"]
        G[Checkout] --> H[Snyk Maven Scan]
        H --> I{Vulnerabilidades\ncríticas?}
        I -- Sí --> X([❌ BLOQUEADO])
        I -- No --> J([✅ OK])
    end

    subgraph JOB3["③ build-docker"]
        K[Checkout] --> L[Docker Buildx]
        L --> M[Login Docker Hub]
        M --> N["Build & Push\n:latest + :SHA"]
    end

    subgraph JOB4["④ deploy  (solo main)"]
        O[Checkout] --> P[Crear .env]
        P --> Q[docker compose up -d]
        Q --> R[curl health check]
        R --> S[Log trazabilidad]
        S --> T[docker compose down]
    end

    JOB1 --> JOB2 --> JOB3 --> JOB4
```

---

### Tabla de Jobs

| # | Job | Herramienta | Qué hace | Bloquea si… |
|---|-----|-------------|----------|-------------|
| 1 | **test** | JUnit 5 + Maven + H2 | Ejecuta todas las pruebas unitarias con base de datos en memoria | Algún test falla |
| 2 | **security** | Snyk | Analiza dependencias Maven en busca de CVEs | Se detecta vulnerabilidad de severidad `high` o superior |
| 3 | **build-docker** | Docker Buildx + Docker Hub | Construye la imagen multistage y la publica con tag `:latest` y `:<SHA>` | Falla el build o el push |
| 4 | **deploy** | Docker Compose | Levanta la app + PostgreSQL en entorno simulado, verifica que responde y registra trazabilidad | El servicio no pasa el health check — solo se ejecuta en `main` |

---

### 🔍 Trazabilidad

Cada commit que llega a `main` queda rastreado de extremo a extremo:

| Etapa | Evidencia |
|-------|-----------|
| **Código** | `git commit` con mensaje Conventional Commits |
| **Tests** | Artefacto `test-results` (surefire-reports) adjunto al workflow run |
| **Seguridad** | Resultado del scan Snyk visible en la pestaña Actions |
| **Imagen** | Tag `docker.io/<usuario>/ms-inventario:<SHA>` inamovible en Docker Hub |
| **Despliegue** | Log impreso en el job `deploy` con SHA, rama, actor y timestamp UTC |

Para rastrear cualquier versión en producción: buscar el SHA en Docker Hub y cruzarlo con el run de GitHub Actions del mismo SHA.

---

### 🔒 Seguridad

#### Dependabot (`.github/dependabot.yml`)
Revisa automáticamente cada lunes:
- **Dependencias Maven** (`pom.xml`) — abre PRs para actualizar librerías con CVEs conocidos
- **GitHub Actions** — mantiene los `uses:` en versiones no vulnerables

#### Snyk (job `security` en ci.yml)
- Requiere el secret `SNYK_TOKEN` (se obtiene en [snyk.io](https://app.snyk.io) → Account Settings → API Token)
- Falla el pipeline si detecta vulnerabilidades de severidad `high` o `critical`
- El flag `--severity-threshold=high` permite que pase con CVEs `low`/`medium`

#### GitHub Secrets necesarios

| Secret | Descripción |
|--------|-------------|
| `SNYK_TOKEN` | Token de la cuenta Snyk |
| `DOCKERHUB_USERNAME` | Usuario de Docker Hub |
| `DOCKERHUB_TOKEN` | Access Token de Docker Hub (no la contraseña) |
| `DB_URL` | URL JDBC de la base de datos de producción |
| `DB_USERNAME` | Usuario de la base de datos |
| `DB_PASSWORD` | Contraseña de la base de datos |

Configurar en: **Settings → Secrets and variables → Actions → New repository secret**

---

### 🐳 Correr localmente con Docker Compose

**Pre-requisitos:** Docker Desktop o Docker Engine + Compose V2 instalados.

```bash
# 1. Clonar el repositorio
git clone https://github.com/Axelito777/microservicio-devops.git
cd microservicio-devops

# 2. Crear el archivo de variables de entorno
cp .env.example .env
# Editar .env con los valores deseados

# 3. Levantar la app y la base de datos
docker compose up -d

# 4. Verificar que está corriendo
curl http://localhost:8083/api/inventario/productos

# 5. Ver logs en tiempo real
docker compose logs -f app

# 6. Apagar el entorno
docker compose down
```

> La base de datos persiste en el volumen `postgres_data`. Para borrarla junto con los contenedores usar `docker compose down -v`.

---

### 📁 Estructura de archivos EP2

```
microservicio-devops/
├── Dockerfile                          # Imagen multistage (IE1)
├── docker-compose.yml                  # Orquestación app + postgres (IE5)
├── .env.example                        # Variables de entorno de ejemplo
├── .github/
│   ├── dependabot.yml                  # Actualizaciones automáticas (IE3)
│   └── workflows/
│       └── ci.yml                      # Pipeline 4 jobs (IE1+IE2+IE3+IE4)
├── src/
│   ├── main/resources/
│   │   ├── application.properties      # Usa variables de entorno (IE3)
│   │   └── application-test.properties # H2 en memoria para tests (IE2)
│   └── test/java/.../
│       ├── MsInventarioApplicationTests.java
│       ├── service/ProductoServiceTest.java    # 5 tests unitarios (IE2)
│       └── controller/ProductoControllerTest.java # 5 tests MockMvc (IE2)
└── pom.xml                             # + dependencia H2 scope test

---

## Reflexiones Individuales

### Axel Subiabre

Durante el desarrollo de esta evaluación, el área que más
aprendizaje me generó fue la seguridad. Antes de este proyecto
nunca había utilizado herramientas como Dependabot o Snyk, y
desconocía completamente que existían bots capaces de analizar
automáticamente las dependencias de un proyecto en busca de
vulnerabilidades conocidas.

Lo que más me impactó fue darme cuenta de que en proyectos
anteriores estuve expuesto a posibles ataques sin saberlo,
simplemente por tener dependencias desactualizadas o por dejar
credenciales directamente en el código. Nunca dimensioné que
una librería desactualizada podía ser una puerta de entrada
para un atacante.

También aprendí la importancia de proteger información sensible
mediante variables de entorno y GitHub Secrets, algo que parece
simple pero que marca una gran diferencia en la seguridad real
de una aplicación.

Este aprendizaje me cambia la forma en que voy a escribir código
de ahora en adelante. En todos mis futuros proyectos voy a
incorporar estas prácticas desde el inicio, porque la seguridad
no es algo que se agrega al final, sino que debe estar presente
desde el primer commit.

Matias Molina

Durante esta evaluación, el mayor aprendizaje fue sobre seguridad. Descubrí herramientas como Dependabot y Snyk, y entendí lo importante que es mantener las dependencias actualizadas para evitar vulnerabilidades.

También comprendí el riesgo de exponer información sensible en el código y la importancia de usar variables de entorno y secretos. Esto cambió mi forma de desarrollar: ahora veo la seguridad como algo fundamental desde el inicio, no como un paso final.
```
