package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.responses.EventoApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaEventos;

/**
 * Tablón de avisos del centro.
 *
 * <p>Pide a la API los avisos y reparte los tres primeros en las tres tarjetas
 * de la pantalla: aviso crítico, aviso normal y recordatorio. Las tarjetas que
 * no se llegan a usar se quedan ocultas.</p>
 */
public class PMTTablonActivity extends AppCompatActivity {

    // Cliente para hablar con la API
    private ApiService api;

    // Las tres tarjetas del tablón
    private MaterialCardView cardCritical;
    private MaterialCardView cardWarning;
    private MaterialCardView cardReminder;

    // Fecha, título y cuerpo de la tarjeta crítica
    private TextView tvCriticalDate;
    private TextView tvCriticalTitle;
    private TextView tvCriticalBody;

    // Fecha, título y cuerpo de la tarjeta de aviso normal
    private TextView tvWarningDate;
    private TextView tvWarningTitle;
    private TextView tvWarningBody;

    // Fecha, título y cuerpo de la tarjeta de recordatorio
    private TextView tvReminderDate;
    private TextView tvReminderTitle;
    private TextView tvReminderBody;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_05_tablon);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Preparamos el cliente de la API
        api = new ApiService();

        // Buscamos las tres tarjetas en el layout
        cardCritical = findViewById(R.id.cardCritical);
        cardWarning = findViewById(R.id.cardWarning);
        cardReminder = findViewById(R.id.cardReminder);

        // Y los textos que van dentro de cada una
        tvCriticalDate = findViewById(R.id.tvCriticalDate);
        tvCriticalTitle = findViewById(R.id.tvCriticalTitle);
        tvCriticalBody = findViewById(R.id.tvCriticalBody);

        tvWarningDate = findViewById(R.id.tvWarningDate);
        tvWarningTitle = findViewById(R.id.tvWarningTitle);
        tvWarningBody = findViewById(R.id.tvWarningBody);

        tvReminderDate = findViewById(R.id.tvReminderDate);
        tvReminderTitle = findViewById(R.id.tvReminderTitle);
        tvReminderBody = findViewById(R.id.tvReminderBody);

        // Pedimos los avisos en cuanto se abre la pantalla
        cargarAvisos();

        // Barra superior: el menú vuelve atrás y el muñeco lleva al perfil
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));
    }

    /**
     * Pide a la API los eventos que son avisos y los pinta en el tablón.
     */
    private void cargarAvisos() {
        // Petición en segundo plano; la respuesta llega ya en el hilo principal
        api.getAsync("/api/eventos?tipo=aviso", RespuestaEventos.class, new ApiService.Callback<RespuestaEventos>() {
            @Override
            public void onSuccess(RespuestaEventos datos) {
                // De entrada ocultamos las tres tarjetas: solo se verán las que tengan aviso
                cardCritical.setVisibility(View.GONE);
                cardWarning.setVisibility(View.GONE);
                cardReminder.setVisibility(View.GONE);

                // Si la API no trae avisos (o no trae lista), lo decimos con un aviso corto
                if (datos == null || datos.eventos == null || datos.eventos.isEmpty()) {
                    Toast.makeText(PMTTablonActivity.this, R.string.tablon_empty, Toast.LENGTH_LONG).show();
                    return;
                }

                // Como mucho pintamos tres avisos, uno por tarjeta
                int cuantos = Math.min(3, datos.eventos.size());
                for (int i = 0; i < cuantos; i++) {
                    EventoApi evento = datos.eventos.get(i);

                    if (i == 0) {
                        // El primero va a la tarjeta crítica
                        mostrarAviso(evento, cardCritical, tvCriticalDate, tvCriticalTitle, tvCriticalBody);
                    } else if (i == 1) {
                        // El segundo, a la tarjeta de aviso normal
                        mostrarAviso(evento, cardWarning, tvWarningDate, tvWarningTitle, tvWarningBody);
                    } else {
                        // El tercero, a la tarjeta de recordatorio
                        mostrarAviso(evento, cardReminder, tvReminderDate, tvReminderTitle, tvReminderBody);
                    }
                }
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Distinguimos entre fallo de red y error del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTTablonActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTTablonActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Escribe un evento dentro de una tarjeta y la hace visible.
     *
     * @param evento  aviso que queremos mostrar
     * @param tarjeta tarjeta donde va el aviso
     * @param fecha   TextView de la fecha
     * @param titulo  TextView del título
     * @param cuerpo  TextView de la descripción
     */
    private void mostrarAviso(EventoApi evento, MaterialCardView tarjeta,
                              TextView fecha, TextView titulo, TextView cuerpo) {
        // La fecha viene completa en la API; la dejamos en dd/MM/aaaa
        fecha.setText(fechaBonita(evento.inicio));
        titulo.setText(evento.titulo);
        cuerpo.setText(evento.descripcion);

        // Y sacamos la tarjeta para que se vea
        tarjeta.setVisibility(View.VISIBLE);
    }

    /**
     * Convierte una fecha de la API ("2026-12-06T10:00:00") en "06/12/2026".
     *
     * @param iso fecha tal cual llega de la API
     * @return fecha corta, o "" si no viene
     */
    private String fechaBonita(String iso) {
        // Si no hay fecha o es demasiado corta, no podemos sacar nada
        if (iso == null || iso.length() < 10) {
            return "";
        }

        // Los diez primeros caracteres son AAAA-MM-DD
        String soloFecha = iso.substring(0, 10);
        String anio = soloFecha.substring(0, 4);
        String mes = soloFecha.substring(5, 7);
        String dia = soloFecha.substring(8, 10);

        return dia + "/" + mes + "/" + anio;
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
