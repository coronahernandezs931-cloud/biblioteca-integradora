package bot;

import org.json.JSONArray;
import org.json.JSONObject;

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
            return "No entendi. Escribe menu para ver los comandos.";
        } catch (Exception e) {
            return "No pude conectar con la API. Revisa que el servicio este encendido e intenta de nuevo.";
        }
    }

    private String menu() {
        return "Hola, soy el bot de la biblioteca. Comandos:\n"
                + "- listar: ver todos los libros\n"
                + "- buscar 1: buscar un libro por su id\n"
                + "- autores: ver los autores con sus libros\n"
                + "- agregar Titulo, Seccion, AutorId, Anio: guardar un libro nuevo";
    }

    private String listar() throws Exception {
        String json = api.get("/api/libros");
        if (json == null) {
            return "No se encontro la ruta de libros en la API.";
        }

        JSONArray libros = new JSONArray(json);
        if (libros.isEmpty()) {
            return "No hay libros registrados todavia.";
        }

        StringBuilder sb = new StringBuilder("Libros:\n");
        for (int i = 0; i < libros.length(); i++) {
            JSONObject l = libros.getJSONObject(i);
            sb.append(l.getLong("id")).append(". ")
                    .append(l.getString("titulo"))
                    .append(" - ").append(l.optString("autorNombre", "Sin autor"))
                    .append(" - ").append(l.optString("seccion", "GENERAL"));

            if (l.has("multaPorDia") && !l.isNull("multaPorDia")) {
                sb.append(" - multa $").append(formatearMonto(l.getDouble("multaPorDia"))).append("/dia");
            }
            sb.append("\n");
        }
        return sb.toString().trim();
    }

    private String buscar(String texto) throws Exception {
        String[] partes = texto.split(" ");
        if (partes.length < 2) {
            return "Escribe el id del libro, por ejemplo: buscar 1";
        }

        long id;
        try {
            id = Long.parseLong(partes[1].trim());
        } catch (NumberFormatException e) {
            return "El id debe ser un numero, por ejemplo: buscar 1";
        }

        String json = api.get("/api/libros/" + id);
        if (json == null) {
            return "No se encontro ningun libro con el id " + id + ".";
        }

        JSONObject l = new JSONObject(json);
        StringBuilder sb = new StringBuilder();
        sb.append("Libro ").append(l.getLong("id")).append(": ").append(l.getString("titulo")).append("\n");
        sb.append("Autor: ").append(l.optString("autorNombre", "Sin autor")).append("\n");
        sb.append("Seccion: ").append(l.optString("seccion", "GENERAL")).append("\n");
        if (l.has("anioPublicacion") && !l.isNull("anioPublicacion")) {
            sb.append("Anio: ").append(l.getInt("anioPublicacion")).append("\n");
        }
        if (l.has("multaPorDia") && !l.isNull("multaPorDia")) {
            sb.append("Multa por dia: $").append(formatearMonto(l.getDouble("multaPorDia")));
        } else {
            sb.append("Multa por dia: no disponible");
        }
        return sb.toString().trim();
    }

    private String autores() throws Exception {
        String json = api.get("/api/autores");
        if (json == null) {
            return "No se encontro la ruta de autores en la API.";
        }

        JSONArray lista = new JSONArray(json);
        if (lista.isEmpty()) {
            return "No hay autores registrados todavia.";
        }

        StringBuilder sb = new StringBuilder("Autores:\n");
        for (int i = 0; i < lista.length(); i++) {
            JSONObject a = lista.getJSONObject(i);
            sb.append(a.getLong("id")).append(". ").append(a.getString("nombre")).append("\n");

            JSONArray libros = a.optJSONArray("libros");
            if (libros == null || libros.isEmpty()) {
                sb.append("  - Sin libros\n");
            } else {
                for (int j = 0; j < libros.length(); j++) {
                    JSONObject l = libros.getJSONObject(j);
                    sb.append("  - ").append(l.getString("titulo"))
                            .append(" - ").append(l.getString("seccion"));
                    if (l.has("multaPorDia") && !l.isNull("multaPorDia")) {
                        sb.append(" - multa $").append(formatearMonto(l.getDouble("multaPorDia"))).append("/dia");
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString().trim();
    }

    private String agregar(String texto) throws Exception {
        String resto = texto.substring("agregar".length()).trim();
        String[] datos = resto.split(",");
        if (resto.isEmpty() || datos.length < 3) {
            return "Usa el formato: agregar Titulo, Seccion, AutorId, Anio\nEjemplo: agregar Rayuela, LITERATURA, 1, 1963";
        }

        String titulo = datos[0].trim();
        String seccion = datos[1].trim().toUpperCase();
        long autorId;
        try {
            autorId = Long.parseLong(datos[2].trim());
        } catch (NumberFormatException e) {
            return "El autorId tiene que ser un numero. Usa autores para ver los ids.";
        }

        JSONObject json = new JSONObject();
        json.put("titulo", titulo);
        json.put("seccion", seccion);
        json.put("autorId", autorId);

        if (datos.length >= 4 && !datos[3].trim().isEmpty()) {
            try {
                json.put("anioPublicacion", Integer.parseInt(datos[3].trim()));
            } catch (NumberFormatException e) {
                return "El anio debe ser un numero, por ejemplo 1963.";
            }
        }

        int codigo = api.post("/api/libros", json.toString());
        if (codigo == 201) {
            return "Libro guardado: " + titulo;
        }
        if (codigo == 401) {
            return "Error 401: revisa tu archivo credenciales.txt.";
        }
        if (codigo == 404) {
            return "No existe un autor con el id " + autorId + ".";
        }
        if (codigo == 400) {
            return "Faltan datos para guardar el libro.";
        }
        return "La API respondio con error " + codigo + ".";
    }

    private String formatearMonto(double monto) {
        if (monto == (long) monto) {
            return String.valueOf((long) monto);
        }
        return String.valueOf(monto);
    }
}
