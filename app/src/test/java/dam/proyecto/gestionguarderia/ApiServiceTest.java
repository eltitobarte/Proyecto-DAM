package dam.proyecto.gestionguarderia;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.responses.AlumnosResponse;

/**
 * Pruebas del wrapper ApiService contra un servidor HTTP local embebido.
 * No necesita tener el backend SERVER levantado.
 */
public class ApiServiceTest {

    private ServerSocket serverSocket;
    private Thread serverThread;
    private volatile boolean running;
    private ApiService api;

    private final AtomicReference<String> authorization = new AtomicReference<>();
    private final AtomicReference<String> requestBody = new AtomicReference<>();
    private final AtomicReference<String> requestMethod = new AtomicReference<>();

    @Before
    public void setUp() throws IOException {
        serverSocket = new ServerSocket(0, 0, InetAddress.getByName("127.0.0.1"));
        running = true;

        serverThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (running) {
                    try (Socket socket = serverSocket.accept()) {
                        handle(socket);
                    } catch (IOException ex) {
                        if (running) {
                            ex.printStackTrace();
                        }
                    }
                }
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        api = new ApiService("http://127.0.0.1:" + serverSocket.getLocalPort() + "/");
        api.setToken("token-de-prueba");
    }

    @After
    public void tearDown() throws IOException {
        if (api != null) {
            api.shutdown();
        }
        running = false;
        if (serverSocket != null) {
            serverSocket.close();
        }
    }

    @Test
    public void getDeserializaLaRespuesta() throws Exception {
        AlumnosResponse alumno = api.get("/api/alumnos/1", AlumnosResponse.class);

        assertNotNull(alumno);
        assertEquals(1, alumno.codigo);
        assertEquals("Alvaro", alumno.nombre);
        assertEquals("Pulido Torres", alumno.apellidos);
        assertEquals("15/03/2025", alumno.fechaNacimiento);
        assertEquals(2, alumno.codigoAula);
        assertEquals("GET", requestMethod.get());
    }

    @Test
    public void postEnviaJsonYToken() throws Exception {
        AlumnosResponse alumno = new AlumnosResponse();
        alumno.codigo = 7;
        alumno.nombre = "Cristina";

        AlumnosResponse respuesta = api.post("/api/alumnos/1", alumno, AlumnosResponse.class);

        assertNotNull(respuesta);
        assertEquals("POST", requestMethod.get());
        assertEquals("Bearer token-de-prueba", authorization.get());
        assertTrue(requestBody.get().contains("\"nombre\":\"Cristina\""));
    }

    @Test
    public void errorHttpLanzaApiExceptionConMensajeDelServidor() {
        try {
            api.get("/api/error", AlumnosResponse.class);
            fail("Debe lanzar ApiException");
        } catch (ApiService.ApiException ex) {
            assertEquals(401, ex.getStatusCode());
            assertEquals("Credenciales invalidas", ex.getMessage());
            assertFalse(ex.isNetworkError());
        }
    }

    @Test
    public void respuestaVaciaDevuelveNull() throws Exception {
        assertNull(api.get("/api/vacio", AlumnosResponse.class));
    }

    @Test
    public void getTestCompruebaLaConectividad() {
        assertTrue(api.getTest());
    }

    @Test
    public void errorDeRedLanzaApiException() {
        ApiService caido = new ApiService("http://127.0.0.1:1");
        caido.setTimeout(1000);
        try {
            caido.get("/", String.class);
            fail("Debe lanzar ApiException");
        } catch (ApiService.ApiException ex) {
            assertEquals(0, ex.getStatusCode());
            assertTrue(ex.isNetworkError());
        } finally {
            caido.shutdown();
        }
    }


    private void handle(Socket socket) throws IOException {
        InputStream entrada = socket.getInputStream();
        String lineaPeticion = readLine(entrada);
        if (lineaPeticion == null || lineaPeticion.isEmpty()) {
            return;
        }

        String[] partes = lineaPeticion.split(" ");
        String method = partes.length > 0 ? partes[0] : "";
        String path = partes.length > 1 ? partes[1] : "/";

        Map<String, String> cabeceras = new HashMap<>();
        String linea;
        while ((linea = readLine(entrada)) != null && !linea.isEmpty()) {
            int separador = linea.indexOf(':');
            if (separador > 0) {
                cabeceras.put(linea.substring(0, separador).trim().toLowerCase(Locale.ROOT),
                        linea.substring(separador + 1).trim());
            }
        }

        int longitud = 0;
        String contentLength = cabeceras.get("content-length");
        if (contentLength != null) {
            try {
                longitud = Integer.parseInt(contentLength);
            } catch (NumberFormatException ignored) {
                longitud = 0;
            }
        }

        byte[] cuerpo = new byte[longitud];
        int leidos = 0;
        while (leidos < longitud) {
            int n = entrada.read(cuerpo, leidos, longitud - leidos);
            if (n == -1) {
                break;
            }
            leidos += n;
        }

        requestMethod.set(method);
        authorization.set(cabeceras.get("authorization"));
        requestBody.set(new String(cuerpo, 0, leidos, StandardCharsets.UTF_8));

        if (path.equals("/api/error")) {
            respond(socket, 401, "{\"message\":\"Credenciales invalidas\"}");
        } else if (path.equals("/api/vacio")) {
            respond(socket, 204, "");
        } else if (path.startsWith("/api/alumnos/1")) {
            respond(socket, 200,
                    "{\"codigo\":1,\"nombre\":\"Alvaro\",\"apellidos\":\"Pulido Torres\","
                            + "\"fechaNacimiento\":\"15/03/2025\",\"codigoAula\":2}");
        } else if (path.equals("/")) {
            respond(socket, 200, "[]");
        } else {
            respond(socket, 404, "{\"message\":\"No encontrado\"}");
        }
    }

    private static void respond(Socket socket, int code, String body) throws IOException {
        byte[] datos = body.getBytes(StandardCharsets.UTF_8);
        String estado;
        if (code == 200) {
            estado = "OK";
        } else if (code == 204) {
            estado = "No Content";
        } else if (code == 401) {
            estado = "Unauthorized";
        } else {
            estado = "Not Found";
        }

        String cabecera = "HTTP/1.1 " + code + " " + estado + "\r\n"
                + "Content-Type: application/json; charset=utf-8\r\n"
                + "Content-Length: " + (code == 204 ? 0 : datos.length) + "\r\n"
                + "Connection: close\r\n\r\n";

        OutputStream salida = socket.getOutputStream();
        salida.write(cabecera.getBytes(StandardCharsets.US_ASCII));
        if (code != 204) {
            salida.write(datos);
        }
        salida.flush();
    }

    private static String readLine(InputStream entrada) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        int b;
        boolean leido = false;

        while ((b = entrada.read()) != -1) {
            leido = true;
            if (b == '\n') {
                break;
            }
            if (b != '\r') {
                salida.write(b);
            }
        }

        if (!leido) {
            return null;
        }
        return new String(salida.toByteArray(), StandardCharsets.US_ASCII);
    }
}
