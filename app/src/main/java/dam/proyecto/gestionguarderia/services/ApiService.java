package dam.proyecto.gestionguarderia.services;

import android.os.Handler;
import android.os.Looper;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dam.proyecto.gestionguarderia.services.interfaces.ApiTest;

/**
 * Wrapper para realizar peticiones API/REST contra el backend SERVER.
 *
 * <p>Esta clase usa {@link HttpURLConnection} y Gson, por lo que no necesita
 * ninguna dependencia adicional. Las respuestas se deserializan automaticamente
 * a la clase indicada:
 *
 * <pre>{@code
 * ApiService api = new ApiService(); // http://10.0.2.2:8000 en el emulador
 * api.setToken(config.getToken());
 *
 * UsuariosResponse[] usuarios = api.get("/api/usuarios", UsuariosResponse[].class);
 * UsuariosResponse creado = api.post("/api/usuarios", nuevoUsuario, UsuariosResponse.class);
 * }</pre>
 *
 * <p>Los metodos sincronos ({@code get}, {@code post}, ...) deben llamarse fuera
 * del hilo principal. Para peticiones desde una Activity se recomiendan las
 * variantes asincronas ({@code getAsync}, {@code postAsync}, ...), que entregan
 * el resultado en el hilo principal.
 */
public class ApiService implements ApiTest {

    /** Host del PC visto desde el emulador de Android. */
    public static final String DEFAULT_BASE_URL = "http://10.0.2.2:8000";

    private static final int DEFAULT_TIMEOUT_MS = 15000;
    private static final String CONTENT_TYPE_JSON = "application/json; charset=utf-8";

    private final Gson gson;
    private final Map<String, String> headers;

    private String baseUrl;
    private String token;
    private int timeoutMs;

    private ExecutorService executor;
    private Handler mainHandler;

    public ApiService() {
        this(DEFAULT_BASE_URL);
    }

    /**
     * @param baseUrl URL del backend, por ejemplo {@code http://10.0.2.2:8000}
     */
    public ApiService(String baseUrl) {
        this.gson = new Gson();
        this.headers = new LinkedHashMap<>();
        this.timeoutMs = DEFAULT_TIMEOUT_MS;
        this.setBaseUrl(baseUrl);
    }

    /**
     * Metodo API Test. Comprueba que el backend responde a la ruta raiz.
     *
     * @return true si el servidor responde con un codigo 2xx
     */
    @Override
    public boolean getTest() {
        try {
            this.request("GET", "/");
            return true;
        } catch (ApiException ex) {
            return false;
        }
    }

    public String getBaseUrl() {
        return this.baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("La URL base no puede estar vacia");
        }
        String limpia = baseUrl.trim();
        while (limpia.endsWith("/")) {
            limpia = limpia.substring(0, limpia.length() - 1);
        }
        this.baseUrl = limpia;
    }

    public String getToken() {
        return this.token;
    }

    /**
     * Establece el token que se enviara en la cabecera {@code Authorization}.
     *
     * @param token Token JWT o cadena vacia/null para no enviar autenticacion
     */
    public void setToken(String token) {
        this.token = (token == null || token.trim().isEmpty()) ? null : token.trim();
    }

    public void setHeader(String name, String value) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la cabecera no puede estar vacio");
        }
        if (value == null) {
            this.headers.remove(name);
        } else {
            this.headers.put(name, value);
        }
    }

    public void removeHeader(String name) {
        if (name != null) {
            this.headers.remove(name);
        }
    }

    public void clearHeaders() {
        this.headers.clear();
    }

    public int getTimeout() {
        return this.timeoutMs;
    }

    /**
     * Tiempo maximo de conexion y lectura, en milisegundos.
     */
    public void setTimeout(int timeoutMs) {
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("El timeout debe ser mayor que cero");
        }
        this.timeoutMs = timeoutMs;
    }

    // ------------------------------------------------------------------
    // Peticiones sincronas
    // ------------------------------------------------------------------

    /**
     * Ejecuta una peticion y devuelve el cuerpo de la respuesta sin procesar.
     */
    public String request(String method, String path) throws ApiException {
        return this.request(method, path, null, String.class, null);
    }

    /**
     * Ejecuta una peticion con cuerpo JSON y devuelve la respuesta sin procesar.
     */
    public String request(String method, String path, Object body) throws ApiException {
        return this.request(method, path, body, String.class, null);
    }

    /**
     * Ejecuta una peticion y deserializa la respuesta JSON al tipo indicado.
     */
    public <T> T request(String method, String path, Class<T> responseType) throws ApiException {
        return this.request(method, path, null, responseType, null);
    }

    /**
     * Ejecuta una peticion con cuerpo JSON y deserializa la respuesta.
     */
    public <T> T request(String method, String path, Object body, Class<T> responseType) throws ApiException {
        return this.request(method, path, body, responseType, null);
    }

    /**
     * Metodo generico del wrapper.
     *
     * @param method       Verbo HTTP (GET, POST, PUT, DELETE)
     * @param path         Ruta relativa a la URL base o URL absoluta
     * @param body         Objeto que Gson serializara como JSON (si se pasa un String se envia tal cual)
     * @param responseType Clase de destino; {@code String.class} devuelve el JSON en bruto
     * @param query        Parametros de consulta (puede ser null)
     * @return Respuesta deserializada, o null si el cuerpo esta vacio
     * @throws ApiException Si hay un error de red o el servidor responde 4xx/5xx
     */
    public <T> T request(String method, String path, Object body, Class<T> responseType,
                         Map<String, String> query) throws ApiException {
        if (method == null || method.trim().isEmpty()) {
            throw new IllegalArgumentException("El metodo HTTP no puede estar vacio");
        }
        if (responseType == null) {
            throw new IllegalArgumentException("El tipo de respuesta no puede ser null");
        }

        String jsonBody = this.toJson(body);
        String respuesta = this.execute(method, path, query, jsonBody);
        return this.fromJson(respuesta, responseType);
    }

    public String get(String path) throws ApiException {
        return this.request("GET", path);
    }

    public <T> T get(String path, Class<T> responseType) throws ApiException {
        return this.request("GET", path, responseType);
    }

    public <T> T get(String path, Map<String, String> query, Class<T> responseType) throws ApiException {
        return this.request("GET", path, null, responseType, query);
    }

    public String post(String path, Object body) throws ApiException {
        return this.request("POST", path, body);
    }

    public <T> T post(String path, Object body, Class<T> responseType) throws ApiException {
        return this.request("POST", path, body, responseType);
    }

    public <T> T post(String path, Class<T> responseType) throws ApiException {
        return this.request("POST", path, null, responseType);
    }

    public String put(String path, Object body) throws ApiException {
        return this.request("PUT", path, body);
    }

    public <T> T put(String path, Object body, Class<T> responseType) throws ApiException {
        return this.request("PUT", path, body, responseType);
    }

    public String delete(String path) throws ApiException {
        return this.request("DELETE", path);
    }

    public <T> T delete(String path, Class<T> responseType) throws ApiException {
        return this.request("DELETE", path, responseType);
    }

    // ------------------------------------------------------------------
    // Peticiones asincronas (resultado en el hilo principal)
    // ------------------------------------------------------------------

    /**
     * Ejecuta una peticion en segundo plano y entrega el resultado en el hilo principal.
     */
    public <T> void requestAsync(final String method, final String path, final Object body,
                                 final Class<T> responseType, final Callback<T> callback) {
        this.runAsync(new Task<T>() {
            @Override
            public T run() throws ApiException {
                return request(method, path, body, responseType);
            }
        }, callback);
    }

    public <T> void getAsync(String path, Class<T> responseType, Callback<T> callback) {
        this.requestAsync("GET", path, null, responseType, callback);
    }

    public <T> void postAsync(String path, Object body, Class<T> responseType, Callback<T> callback) {
        this.requestAsync("POST", path, body, responseType, callback);
    }

    public <T> void putAsync(String path, Object body, Class<T> responseType, Callback<T> callback) {
        this.requestAsync("PUT", path, body, responseType, callback);
    }

    public <T> void deleteAsync(String path, Class<T> responseType, Callback<T> callback) {
        this.requestAsync("DELETE", path, null, responseType, callback);
    }

    /**
     * PATCH: cambia solo los campos que se mandan en el cuerpo.
     * Lo usamos para guardar la ficha del menor, el perfil y la contrasena.
     */
    public <T> void patchAsync(String path, Object body, Class<T> responseType, Callback<T> callback) {
        this.requestAsync("PATCH", path, body, responseType, callback);
    }

    /**
     * Libera el pool de hilos usado por las peticiones asincronas.
     */
    public void shutdown() {
        if (this.executor != null) {
            this.executor.shutdownNow();
            this.executor = null;
        }
    }

    /**
     * Callback de las peticiones asincronas. Se ejecuta siempre en el hilo principal.
     */
    public interface Callback<T> {
        void onSuccess(T data);

        void onError(ApiException error);
    }

    private interface Task<T> {
        T run() throws ApiException;
    }

    private <T> void runAsync(final Task<T> task, final Callback<T> callback) {
        if (callback == null) {
            throw new IllegalArgumentException("El callback no puede ser null");
        }

        this.executor().execute(new Runnable() {
            @Override
            public void run() {
                try {
                    final T data = task.run();
                    runOnMain(new Runnable() {
                        @Override
                        public void run() {
                            callback.onSuccess(data);
                        }
                    });
                } catch (final ApiException ex) {
                    runOnMain(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(ex);
                        }
                    });
                } catch (final RuntimeException ex) {
                    runOnMain(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(new ApiException(0,
                                    "Error inesperado: " + ex.getMessage(), null, ex));
                        }
                    });
                }
            }
        });
    }

    private synchronized ExecutorService executor() {
        if (this.executor == null) {
            this.executor = Executors.newSingleThreadExecutor();
        }
        return this.executor;
    }

    private synchronized Handler mainHandler() {
        if (this.mainHandler == null) {
            this.mainHandler = new Handler(Looper.getMainLooper());
        }
        return this.mainHandler;
    }

    private void runOnMain(Runnable action) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run();
        } else {
            this.mainHandler().post(action);
        }
    }

    // ------------------------------------------------------------------
    // Implementacion interna
    // ------------------------------------------------------------------

    private String execute(String method, String path, Map<String, String> query, String jsonBody)
            throws ApiException {
        HttpURLConnection conexion = null;

        try {
            URL url = this.buildUrl(path, query);
            conexion = (HttpURLConnection) url.openConnection();
            conexion.setRequestMethod(method.trim().toUpperCase(Locale.ROOT));
            conexion.setConnectTimeout(this.timeoutMs);
            conexion.setReadTimeout(this.timeoutMs);
            conexion.setRequestProperty("Accept", "application/json");

            for (Map.Entry<String, String> header : this.headers.entrySet()) {
                conexion.setRequestProperty(header.getKey(), header.getValue());
            }
            if (this.token != null && !this.hasHeader("Authorization")) {
                conexion.setRequestProperty("Authorization", "Bearer " + this.token);
            }

            if (jsonBody != null) {
                byte[] datos = jsonBody.getBytes(StandardCharsets.UTF_8);
                conexion.setDoOutput(true);
                conexion.setRequestProperty("Content-Type", CONTENT_TYPE_JSON);
                conexion.setFixedLengthStreamingMode(datos.length);
                OutputStream salida = conexion.getOutputStream();
                try {
                    salida.write(datos);
                    salida.flush();
                } finally {
                    salida.close();
                }
            }

            int codigo = conexion.getResponseCode();
            InputStream entrada = (codigo >= 400)
                    ? conexion.getErrorStream()
                    : conexion.getInputStream();
            String respuesta = this.readBody(entrada);

            if (codigo < 200 || codigo >= 300) {
                String mensaje = this.extractMessage(respuesta);
                if (mensaje == null || mensaje.isEmpty()) {
                    mensaje = "Error HTTP " + codigo + " ("
                            + method.trim().toUpperCase(Locale.ROOT) + " " + path + ")";
                }
                throw new ApiException(codigo, mensaje, respuesta);
            }

            return respuesta;
        } catch (IOException ex) {
            throw new ApiException(0, "No se pudo conectar con el servidor: " + ex.getMessage(), null, ex);
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }
    }

    private URL buildUrl(String path, Map<String, String> query) throws IOException {
        String ruta = (path == null) ? "" : path.trim();
        String url;

        if (ruta.startsWith("http://") || ruta.startsWith("https://")) {
            url = ruta;
        } else {
            if (ruta.startsWith("/")) {
                ruta = ruta.substring(1);
            }
            url = this.baseUrl + "/" + ruta;
        }

        if (query != null && !query.isEmpty()) {
            StringBuilder builder = new StringBuilder(url);
            builder.append(url.contains("?") ? '&' : '?');

            boolean primero = true;
            for (Map.Entry<String, String> parametro : query.entrySet()) {
                if (!primero) {
                    builder.append('&');
                }
                builder.append(URLEncoder.encode(parametro.getKey(), "UTF-8"));
                builder.append('=');
                String valor = parametro.getValue();
                builder.append(URLEncoder.encode(valor == null ? "" : valor, "UTF-8"));
                primero = false;
            }
            url = builder.toString();
        }

        return new URL(url);
    }

    private String readBody(InputStream entrada) throws IOException {
        if (entrada == null) {
            return "";
        }

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int leidos;

        try {
            while ((leidos = entrada.read(buffer)) != -1) {
                salida.write(buffer, 0, leidos);
            }
            return new String(salida.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            entrada.close();
        }
    }

    private boolean hasHeader(String nombre) {
        for (String clave : this.headers.keySet()) {
            if (clave.equalsIgnoreCase(nombre)) {
                return true;
            }
        }
        return false;
    }

    private String toJson(Object body) {
        if (body == null) {
            return null;
        }
        if (body instanceof String) {
            return (String) body;
        }
        if (body instanceof JsonElement) {
            return body.toString();
        }
        return this.gson.toJson(body);
    }

    private <T> T fromJson(String json, Class<T> responseType) throws ApiException {
        if (json == null || json.trim().isEmpty() || responseType == Void.class) {
            return null;
        }
        if (responseType == String.class) {
            return responseType.cast(json);
        }
        try {
            return this.gson.fromJson(json, responseType);
        } catch (JsonSyntaxException ex) {
            throw new ApiException(0,
                    "La respuesta del servidor no es un JSON valido: " + ex.getMessage(), json, ex);
        }
    }

    /**
     * Intenta extraer un mensaje legible de una respuesta de error JSON
     * (por ejemplo el campo "message" que devuelve Symfony).
     */
    private String extractMessage(String json) {
        if (json == null || json.trim().isEmpty()) {
            return "";
        }

        try {
            JsonElement elemento = JsonParser.parseString(json);
            if (elemento.isJsonObject()) {
                JsonObject objeto = elemento.getAsJsonObject();
                String[] claves = {"message", "mensaje", "error", "detail"};
                for (String clave : claves) {
                    JsonElement valor = objeto.get(clave);
                    if (valor != null && !valor.isJsonNull()) {
                        return valor.isJsonPrimitive() ? valor.getAsString() : valor.toString();
                    }
                }
                return json.trim();
            }
            return elemento.isJsonPrimitive() ? elemento.getAsString() : json.trim();
        } catch (RuntimeException ex) {
            return json.trim();
        }
    }

    /**
     * Error producido durante una peticion API/REST.
     *
     * <p>Si {@link #getStatusCode()} devuelve 0 significa que no se pudo
     * establecer la conexion (red, DNS, timeout...). Para el resto de codigos
     * {@link #getResponseBody()} contiene el cuerpo devuelto por el servidor.
     */
    public static class ApiException extends Exception {

        private final int statusCode;
        private final String responseBody;

        public ApiException(int statusCode, String message, String responseBody) {
            super(message);
            this.statusCode = statusCode;
            this.responseBody = responseBody;
        }

        public ApiException(int statusCode, String message, String responseBody, Throwable cause) {
            super(message, cause);
            this.statusCode = statusCode;
            this.responseBody = responseBody;
        }

        public int getStatusCode() {
            return this.statusCode;
        }

        public String getResponseBody() {
            return this.responseBody;
        }

        public boolean isNetworkError() {
            return this.statusCode == 0;
        }
    }
}
