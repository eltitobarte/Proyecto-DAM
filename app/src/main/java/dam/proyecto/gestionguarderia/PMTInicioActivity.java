package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.AlumnoApi;
import dam.proyecto.gestionguarderia.services.responses.NotificacionesResumenApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaTutorAlumnos;

// Pantalla de inicio del perfil familia.
// Desde aquí se llega a todo: las seis tarjetas de la rejilla y los iconos de arriba.
// La tarjeta del niño se rellena con el primer hijo que devuelve la API.
public class PMTInicioActivity extends AppCompatActivity {

    // Cliente HTTP para hablar con el servidor (lo cerramos en onDestroy)
    private ApiService api;

    // Las tres vistas de la tarjeta del niño
    private TextView tvChildInitial;
    private TextView tvChildName;
    private TextView tvChildClass;

    // Círculo rojo con el número de avisos sin leer.
    // Solo se ve si la API dice que hay alguno pendiente.
    private TextView tvBadgeNotices;

    // Id del primer niño que trae la API. Empieza en 0 porque todavía no lo sabemos.
    // Se usa para saber qué ficha abrir al pulsar la tarjeta.
    private int primerAlumnoId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_01_inicio);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Creamos el cliente HTTP nada más entrar
        api = new ApiService();

        // Buscamos las tres vistas de la tarjeta del niño
        tvChildInitial = findViewById(R.id.tvChildInitial);
        tvChildName = findViewById(R.id.tvChildName);
        tvChildClass = findViewById(R.id.tvChildClass);

        // Badge de avisos sin leer (empieza oculto en el layout)
        tvBadgeNotices = findViewById(R.id.tvBadgeNotices);

        // --- Barra superior ---
        // TODO: el menú lateral todavía no está hecho, así que el icono no hace nada
        findViewById(R.id.ivProfile).setOnClickListener(v -> abrir(PMTPerfilActivity.class));

        // --- Tarjeta del niño: lleva a su ficha pasándole el id del primer hijo ---
        findViewById(R.id.cardChild).setOnClickListener(v -> {
            Intent intent = new Intent(this, PMTFichaMenorActivity.class);
            intent.putExtra("alumnoId", primerAlumnoId);
            startActivity(intent);
        });

        // --- Rejilla de accesos ---
        findViewById(R.id.cardBaby).setOnClickListener(v -> abrir(PMTMenoresActivity.class));
        findViewById(R.id.cardChat).setOnClickListener(v -> abrir(PMTChatListaActivity.class));
        findViewById(R.id.cardNotices).setOnClickListener(v -> abrir(PMTTablonActivity.class));
        findViewById(R.id.cardProfile).setOnClickListener(v -> abrir(PMTPerfilActivity.class));

        // Calendario y comedor ya tienen su pantalla
        findViewById(R.id.cardCalendar).setOnClickListener(v -> abrir(PMTCalendarioActivity.class));
        findViewById(R.id.cardFood).setOnClickListener(v -> abrir(PMTComedorActivity.class));

        // Por último, pedimos los datos del niño para pintar la tarjeta
        cargarNino();

        // Y también cuántos avisos tiene sin leer, para el badge
        cargarNoLeidos();
    }

    // Pide a la API los niños activos del tutor legal que ha iniciado sesión
    // y pinta el primero en la tarjeta.
    private void cargarNino() {
        // El id del tutor se guardó en la sesión local al hacer login
        int tutorId = new ConfigApp(this).getUserId();

        if (tutorId == 0) {
            // Sin id no hay sesión: no tiene sentido llamar al servidor
            return;
        }

        // Ruta del contrato: los alumnos activos de ese tutor
        String ruta = "/api/tutor_legal/" + tutorId + "/alumnos?activos=1";

        // La petición va en segundo plano y el resultado llega al hilo principal,
        // así que dentro del callback ya podemos tocar la pantalla.
        api.getAsync(ruta, RespuestaTutorAlumnos.class, new ApiService.Callback<RespuestaTutorAlumnos>() {

            @Override
            public void onSuccess(RespuestaTutorAlumnos datos) {
                // Si no hay lista o está vacía, dejamos los textos de ejemplo del layout
                if (datos == null || datos.alumnos == null || datos.alumnos.isEmpty()) {
                    return;
                }

                // Nos quedamos con el primer niño
                AlumnoApi alumno = datos.alumnos.get(0);

                // Guardamos su id para poder abrir su ficha al pulsar la tarjeta
                primerAlumnoId = alumno.id;

                // Nombre y apellidos juntos
                tvChildName.setText(alumno.nombre + " " + alumno.apellidos);

                // El aula puede no venir; en ese caso dejamos el texto vacío
                if (alumno.aula != null) {
                    tvChildClass.setText(alumno.aula.aulaNombre);
                } else {
                    tvChildClass.setText("");
                }

                // La inicial del nombre en mayúscula para el círculo del avatar
                String inicial = "";
                if (alumno.nombre != null && !alumno.nombre.isEmpty()) {
                    inicial = alumno.nombre.substring(0, 1).toUpperCase();
                }
                tvChildInitial.setText(inicial);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si no hubo conexión es un fallo de red; el resto son fallos del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTInicioActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTInicioActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    // Pide a la API el resumen de notificaciones del usuario y pinta el badge.
    // Si falla o no hay red no hacemos nada: en Inicio no queremos molestar
    // con un Toast por algo que es solo informativo.
    private void cargarNoLeidos() {
        int usuarioId = new ConfigApp(this).getUserId();

        if (usuarioId == 0) {
            // Sin sesión no hay nada que consultar
            return;
        }

        String ruta = "/api/notificaciones/" + usuarioId + "/resumen";

        api.getAsync(ruta, NotificacionesResumenApi.class, new ApiService.Callback<NotificacionesResumenApi>() {

            @Override
            public void onSuccess(NotificacionesResumenApi datos) {
                // Si el servidor no manda resumen, dejamos el badge oculto
                if (datos == null || datos.noLeidas <= 0) {
                    tvBadgeNotices.setVisibility(TextView.GONE);
                    return;
                }

                // Si hay alguna sin leer, enseñamos el número dentro del círculo
                tvBadgeNotices.setText(String.valueOf(datos.noLeidas));
                tvBadgeNotices.setVisibility(TextView.VISIBLE);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Fallo de red o del servidor: ocultamos el badge y no avisamos
                tvBadgeNotices.setVisibility(TextView.GONE);
            }
        });
    }

    // Abre otra pantalla
    private void abrir(Class<?> destino) {
        startActivity(new Intent(this, destino));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP cuando la pantalla se destruye
        if (api != null) {
            api.shutdown();
        }
    }
}
