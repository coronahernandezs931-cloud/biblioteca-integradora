# Proyecto Integrador - Biblioteca (Spring Boot + MySQL + Telegram Bot)

Aplicacion distribuida compuesta por tres servicios que se comunican por HTTP:

1. **`bot-telegram/`**: Bot de Telegram en Java (corre localmente) que consulta y registra libros en el servicio principal.
2. **`servicio-principal/`**: API REST en Spring Boot + MySQL con relacion 1 a muchos (`Autor -> Libros`), `GET` publicos y escrituras (`POST`) protegidas con Basic Auth.
3. **`servicio-auxiliar/`**: API REST en Spring Boot sin base de datos que calcula las multas por atraso segun la seccion del libro y los dias de atraso.

---

## Datos del despliegue (Oracle Cloud)

- **Repositorio GitHub:** `https://github.com/coronahernandezs931-cloud/biblioteca-integradora`
- **URL Servicio Principal:** `http://129.146.58.0:8080/biblioteca`
- **URL Servicio Auxiliar:** `http://129.146.58.0:8080/multas`
- **Username del Bot de Telegram:** `@Proyecto_EthanCorona_bot`
- **Credenciales de prueba (Basic Auth):**
  - Usuario (`API_USER`): `admin`
  - Contrasena (`API_PASS`): `biblioteca123`

---

## Tarifas de multa por seccion (`servicio-auxiliar`)

| Seccion | Multa por dia (MXN) |
| --- | --- |
| `INFANTIL` | $5.00 |
| `GENERAL` | $10.00 |
| `LITERATURA` | $12.00 |
| `CIENCIA` | $15.00 |
| `NOVEDADES` | $20.00 |
| `REFERENCIA` | $25.00 |
| Otra seccion (default) | $10.00 |

### Endpoints del Servicio Auxiliar
- `GET /api/multas?seccion=NOVEDADES&dias=3` → regresa `seccion`, `diasAtraso`, `multaPorDia` y `multaTotal`.
- `GET /api/multas/tarifas` → regresa el catalogo de tarifas por seccion.

---

## Endpoints del Servicio Principal

| Metodo | Ruta | Auth | Respuestas |
| --- | --- | --- | --- |
| `GET` | `/api/libros` | Publico | `200` lista de libros (con `multaPorDia` del auxiliar) |
| `GET` | `/api/libros/{id}` | Publico | `200` libro, o `404` si no existe |
| `GET` | `/api/autores` | Publico | `200` lista de autores con sus libros |
| `GET` | `/api/autores/{id}/libros` | Publico | `200` libros del autor, o `404` si no existe |
| `POST` | `/api/libros` | Basic Auth | `201` creado, `400` datos incompletos, `401` sin/malas credenciales |
| `POST` | `/api/autores` | Basic Auth | `201` creado, `400` datos incompletos, `401` sin/malas credenciales |

> **Tolerancia a fallos:** Si el servicio auxiliar se encuentra caido o no responde, el servicio principal atrapa el error y responde los libros sin el campo `multaPorDia`, sin interrumpir el servicio.

### Variables de entorno del Servicio Principal (servidor en la nube)
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS` (conexion a MySQL 8)
- `API_USER` y `API_PASS` (usuario unico de Basic Auth)
- `AUX_URL` (URL del servicio auxiliar, sin `/` al final)
- `PORT` (puerto interno del servicio, expuesto via Nginx en `:8080/biblioteca`)

---

## Como correr el Bot de Telegram localmente

1. Crea tu bot con `@BotFather` en Telegram (`/newbot`) y copia el token.
2. En la carpeta `bot-telegram/` (junto a su `pom.xml`), crea estos dos archivos locales (**NO se suben a GitHub**, ya estan en `.gitignore`):
   - `token.txt`: pega el token de BotFather en una sola linea.
   - `credenciales.txt`: escribe `usuario:contrasena` en una sola linea (los mismos de `API_USER` y `API_PASS`).
3. En `bot-telegram/src/main/java/bot/ConexionBot.java`, coloca el username de tu bot (sin `@`).
4. En `bot-telegram/src/main/java/bot/ClienteApi.java`, coloca en `URL_BASE` la URL publica de tu servicio principal.
5. Abre `bot-telegram` en IntelliJ IDEA y ejecuta la clase `bot.Main` (o `bot.ModoConsola` para probar en terminal).

### Comandos del bot
- `menu` → muestra la ayuda
- `listar` → lista todos los libros y su multa por dia
- `buscar <id>` → consulta un libro por ID (ej. `buscar 1`)
- `autores` → muestra los autores junto con sus libros
- `agregar <titulo>, <seccion>, <autorId> [, <anio>]` → registra un nuevo libro usando Basic Auth
