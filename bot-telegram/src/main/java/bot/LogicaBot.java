package bot;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.file.NoSuchFileException;

public class LogicaBot {

    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje == null ? "" : mensaje.trim();
        if (texto.startsWith("/")) {
            texto = texto.substring(1).trim();
        }
        String minusculas = texto.toLowerCase();

        try {
            if (minusculas.equals("hola") || minusculas.equals("menu") || minusculas.equals("start")) {
                return menu();
            }
            if (minusculas.equals("listar")) {
                return listar();
            }
            if (minusculas.startsWith("buscar")) {
                return buscar(texto);
            }
            if (minusculas.equals("autores")) {
                return autores();
            }
            if (minusculas.startsWith("agregar")) {
                return agregar(texto);
            }
            return "No entendi ese comando.\nEscribe 'menu' para ver las opciones disponibles.";
        } catch (NoSuchFileException e) {
            return "No se encontro el archivo credenciales.txt en la carpeta bot-telegram.\n"
                    + "Crealo con el formato usuario:contrasena para poder agregar libros.";
        } catch (Exception e) {
            return "No pude conectar con la API de la biblioteca.\n"
                    + "Verifica que el servicio principal este en linea e intentalo de nuevo.";
        }
    }

    private String menu() {
        return "Biblioteca Bot - Comandos disponibles:\n\n"
                + "- listar\n  Ver todos los libros y su multa por dia\n\n"
                + "- buscar <id>\n  Ejemplo: buscar 1\n\n"
                + "- autores\n  Ver todos los autores con sus libros\n\n"
                + "- agregar <titulo>, <seccion>, <autorId> [, <anio>]\n"
                + "  Ejemplo: agregar El Principito, INFANTIL, 1, 1943\n"
                + "  Secciones: INFANTIL, GENERAL, LITERATURA, CIENCIA, NOVEDADES, REFERENCIA";
    }

    private String listar() throws Exception {
        String json = api.get("/api/libros");
        if (json == null) {
            return "No se encontro la ruta /api/libros en la API.";
        }

        JSONArray libros = new JSONArray(json);
        if (libros.isEmpty()) {
            return "Todavia no hay libros registrados en la biblioteca.";
        }

        StringBuilder sb = new StringBuilder("Catalogo de libros:\n\n");
        for (int i = 0; i < libros.length(); i++) {
            JSONObject libro = libros.getJSONObject(i);
            sb.append(formatearLibro(libro)).append("\n");
        }
        return sb.toString().trim();
    }

    private String buscar(String texto) throws Exception {
        String[] partes = texto.split("\\s+");
        if (partes.length < 2) {
            return "Indica el ID del libro. Ejemplo: buscar 1";
        }

        long id;
        try {
            id = Long.parseLong(partes[1]);
        } catch (NumberFormatException e) {
            return "El ID debe ser un numero entero. Ejemplo: buscar 1";
        }

        String json = api.get("/api/libros/" + id);
        if (json == null) {
            return "No existe ningun libro con el ID " + id + ".";
        }

        JSONObject libro = new JSONObject(json);
        return "Libro encontrado:\n\n" + formatearLibro(libro);
    }

    private String autores() throws Exception {
        String json = api.get("/api/autores");
        if (json == null) {
            return "No se encontro la ruta /api/autores en la API.";
        }

        JSONArray listaAutores = new JSONArray(json);
        if (listaAutores.isEmpty()) {
            return "Todavia no hay autores registrados.";
        }

        StringBuilder sb = new StringBuilder("Autores y sus libros:\n\n");
        for (int i = 0; i < listaAutores.length(); i++) {
            JSONObject autor = listaAutores.getJSONObject(i);
            sb.append("#").append(autor.getLong("id")).append(" - ")
                    .append(autor.getString("nombre"));
            if (autor.has("nacionalidad") && !autor.isNull("nacionalidad")) {
                sb.append(" (").append(autor.getString("nacionalidad")).append(")");
            }
            sb.append("\n");

            JSONArray libros = autor.optJSONArray("libros");
            if (libros == null || libros.isEmpty()) {
                sb.append("   Sin libros registrados\n");
            } else {
                for (int j = 0; j < libros.length(); j++) {
                    JSONObject libro = libros.getJSONObject(j);
                    sb.append("   - [").append(libro.getLong("id")).append("] ")
                            .append(libro.getString("titulo"))
                            .append(" (").append(libro.getString("seccion")).append(")");
                    if (libro.has("multaPorDia") && !libro.isNull("multaPorDia")) {
                        sb.append(" | Multa/dia: $").append(libro.getDouble("multaPorDia"));
                    }
                    sb.append("\n");
                }
            }
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    private String agregar(String texto) throws Exception {
        String resto = texto.substring("agregar".length()).trim();
        if (resto.isEmpty()) {
            return "Formato correcto:\nagregar Titulo, Seccion, AutorId [, Anio]\n"
                    + "Ejemplo: agregar El Principito, INFANTIL, 1, 1943";
        }

        String[] datos = resto.split(",");
        if (datos.length < 3) {
            return "Faltan datos. Usa comas para separar:\n"
                    + "agregar Titulo, Seccion, AutorId [, Anio]\n"
                    + "Ejemplo: agregar El Principito, INFANTIL, 1, 1943";
        }

        String titulo = datos[0].trim();
        String seccion = datos[1].trim().toUpperCase();
        long autorId;
        try {
            autorId = Long.parseLong(datos[2].trim());
        } catch (NumberFormatException e) {
            return "El autorId debe ser un numero. Usa el comando 'autores' para ver los IDs.";
        }

        JSONObject json = new JSONObject();
        json.put("titulo", titulo);
        json.put("seccion", seccion);
        json.put("autorId", autorId);

        if (datos.length >= 4 && !datos[3].trim().isEmpty()) {
            try {
                json.put("anioPublicacion", Integer.parseInt(datos[3].trim()));
            } catch (NumberFormatException e) {
                return "El anio de publicacion debe ser un numero entero (ej. 1985).";
            }
        }

        int status = api.post("/api/libros", json.toString());
        if (status == 201) {
            return "Libro '" + titulo + "' creado correctamente en la seccion " + seccion + ".";
        }
        if (status == 401) {
            return "Error 401: credenciales incorrectas en credenciales.txt.";
        }
        if (status == 404) {
            return "Error 404: no existe un autor con el ID " + autorId
                    + ". Escribe 'autores' para consultar los IDs validos.";
        }
        if (status == 400) {
            return "Error 400: faltan datos obligatorios o tienen formato invalido.";
        }
        return "La API respondio con codigo " + status + ".";
    }

    private String formatearLibro(JSONObject libro) {
        StringBuilder sb = new StringBuilder();
        sb.append("#").append(libro.getLong("id")).append(" - ")
                .append(libro.getString("titulo")).append("\n");
        sb.append("   Autor: ").append(libro.optString("autorNombre", "Desconocido"))
                .append(" (ID ").append(libro.optLong("autorId", 0)).append(")\n");
        sb.append("   Seccion: ").append(libro.optString("seccion", "GENERAL"));
        if (libro.has("anioPublicacion") && !libro.isNull("anioPublicacion")) {
            sb.append(" | Anio: ").append(libro.getInt("anioPublicacion"));
        }
        sb.append("\n");
        if (libro.has("multaPorDia") && !libro.isNull("multaPorDia")) {
            sb.append("   Multa por atraso: $").append(libro.getDouble("multaPorDia")).append(" / dia\n");
        } else {
            sb.append("   Multa por atraso: no disponible por el momento\n");
        }
        return sb.toString();
    }
}
