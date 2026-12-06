package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.responses.EventoApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaEventos;

/**
 * Calendario del perfil familia.
 *
 * Pide a la API los eventos del mes que se está viendo y, cuando se toca un día,
 * escribe en la tarjeta los eventos de ese día concreto.
 */
public class PMTCalendarioActivity extends AppCompatActivity {

    // Cliente para hablar con la API
    private ApiService api;

    // Texto que hay dentro de la tarjeta de eventos
    private TextView tvEventos;

    // Lista de eventos que nos ha devuelto la API para este mes
    private List<EventoApi> eventos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_08_calendario);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Preparamos el cliente de la API y los dos widgets que usamos
        api = new ApiService();
        tvEventos = findViewById(R.id.tvEventos);
        CalendarView calendario = findViewById(R.id.calendarView2);

        // Pedimos los eventos del mes actual en cuanto se abre la pantalla
        cargarEventos();

        // Cuando se toca un día del calendario, escribimos los eventos de ese día
        calendario.setOnDateChangeListener((view, anio, mes, dia) -> {
            // Ojo: el mes empieza en 0 (enero), pero mostrarEventosDelDia ya lo suma
            mostrarEventosDelDia(anio, mes, dia);
        });

        // Barra superior: el menú vuelve atrás y el muñeco lleva al perfil
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));
    }

    /**
     * Pide a la API los eventos del año actual.
     * Pedimos el año entero para que al cambiar de mes no haya que volver a llamar.
     */
    private void cargarEventos() {
        // Calendar nos dice en qué año estamos
        Calendar calendario = Calendar.getInstance();
        int anio = calendario.get(Calendar.YEAR);

        // La API espera fechas en formato AAAA-MM-DD
        String desde = anio + "-01-01";
        String hasta = anio + "-12-31";

        String ruta = "/api/eventos?desde=" + desde + "&hasta=" + hasta;

        // Petición en segundo plano; la respuesta llega ya en el hilo principal
        api.getAsync(ruta, RespuestaEventos.class, new ApiService.Callback<RespuestaEventos>() {
            @Override
            public void onSuccess(RespuestaEventos datos) {
                // Empezamos de cero por si había eventos de una carga anterior
                eventos.clear();

                // Si el servidor nos manda la lista, la guardamos
                if (datos != null && datos.eventos != null) {
                    eventos.addAll(datos.eventos);
                }

                // Al abrir la pantalla mostramos los eventos de hoy
                Calendar hoy = Calendar.getInstance();
                mostrarEventosDelDia(hoy.get(Calendar.YEAR),
                        hoy.get(Calendar.MONTH),
                        hoy.get(Calendar.DAY_OF_MONTH));
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Distinguimos entre fallo de red y error del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTCalendarioActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTCalendarioActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Escribe en la tarjeta los eventos que caen en el día indicado.
     *
     * @param anio año del día tocado
     * @param mes  mes del día tocado (0 = enero)
     * @param dia  día del mes
     */
    private void mostrarEventosDelDia(int anio, int mes, int dia) {
        // Fecha en el mismo formato que usa la API para que la comparación sea fácil
        String fecha = String.format("%04d-%02d-%02d", anio, mes + 1, dia);

        StringBuilder texto = new StringBuilder();

        // Recorremos todos los eventos del mes y nos quedamos con los de este día
        for (EventoApi evento : eventos) {
            // inicio viene como "2026-12-06T10:00:00", así que basta con mirar el principio
            if (evento.inicio != null && evento.inicio.startsWith(fecha)) {
                // Si es el segundo evento (o más), separamos con un salto de línea
                if (texto.length() > 0) {
                    texto.append("\n");
                }
                texto.append(evento.titulo);

                // Si el evento tiene lugar, lo añadimos detrás
                if (evento.lugar != null) {
                    texto.append(" · ").append(evento.lugar);
                }
            }
        }

        // Si no encontramos nada, avisamos de que ese día está libre
        if (texto.length() == 0) {
            tvEventos.setText(getString(R.string.calendar_empty_day, dia + "/" + (mes + 1) + "/" + anio));
        } else {
            tvEventos.setText(texto.toString());
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP para no dejar trabajo colgando
        if (api != null) {
            api.shutdown();
        }
    }
}
