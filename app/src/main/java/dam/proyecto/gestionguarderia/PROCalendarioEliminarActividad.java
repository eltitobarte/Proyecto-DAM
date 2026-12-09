package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import dam.proyecto.gestionguarderia.services.ApiService;

/**
 * Confirmacion para borrar un evento del calendario.
 * Si el educador acepta, se manda DELETE /api/eventos/{id}.
 */
public class PROCalendarioEliminarActividad extends AppCompatActivity {

    private ApiService api;

    private TextView tvIconoPapeleraEvento, tvTituloEliminarEvento, tvMensajeEliminarEvento;
    private Button btnConfirmarEliminarEvento, btnCancelarEliminarEvento;

    private String nombreActividad = "";
    private int eventoId = 0;
    private String diaEvento = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_14_calendario_eliminar_actividad);

        // 1. Enlazar vistas del XML
        tvIconoPapeleraEvento = findViewById(R.id.tvIconoPapeleraEvento);
        tvTituloEliminarEvento = findViewById(R.id.tvTituloEliminarEvento);
        tvMensajeEliminarEvento = findViewById(R.id.tvMensajeEliminarEvento);

        btnConfirmarEliminarEvento = findViewById(R.id.btnConfirmarEliminarEvento);
        btnCancelarEliminarEvento = findViewById(R.id.btnCancelarEliminarEvento);

        // 2. Cliente de la API
        api = new ApiService();

        // 3. Recibir el evento elegido en el calendario
        String actividadRecibida = getIntent().getStringExtra("NOMBRE_ACTIVIDAD");
        eventoId = getIntent().getIntExtra("EVENTO_ID", 0);
        String diaRecibido = getIntent().getStringExtra("DIA_EVENTO");

        if (diaRecibido != null && !diaRecibido.isEmpty()) {
            diaEvento = diaRecibido;
        }

        if (actividadRecibida != null && !actividadRecibida.isEmpty()) {
            nombreActividad = actividadRecibida;
            tvMensajeEliminarEvento.setText(
                    "Esta acción no se puede deshacer. Se eliminará \"" + nombreActividad + "\"."
            );
        }

        if (eventoId == 0) {
            // Sin id no hay nada que borrar: lo avisamos nada mas abrir
            Toast.makeText(this, "No se ha seleccionado ningún evento", Toast.LENGTH_LONG).show();
        }

        // 4. Si, eliminar evento -> DELETE /api/eventos/{id}
        btnConfirmarEliminarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                borrarEvento();
            }
        });

        // 5. Cancelar -> cierra el dialogo y vuelve atras
        btnCancelarEliminarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /**
     * Manda el DELETE del evento. Si no tenemos id, no llamamos a la API.
     */
    private void borrarEvento() {
        if (eventoId == 0) {
            Toast.makeText(this, "No se ha seleccionado ningún evento", Toast.LENGTH_LONG).show();
            return;
        }

        // Evitamos que se pueda pulsar dos veces mientras borra
        btnConfirmarEliminarEvento.setEnabled(false);

        api.deleteAsync("/api/eventos/" + eventoId, Void.class, new ApiService.Callback<Void>() {
            @Override
            public void onSuccess(Void datos) {
                if (isFinishing()) {
                    return;
                }

                Toast.makeText(PROCalendarioEliminarActividad.this,
                        "Evento eliminado", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROCalendarioEliminarActividad.this, PROCalendarioVistaCalendario.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                if (!diaEvento.isEmpty()) {
                    intent.putExtra("DIA_EVENTO", diaEvento);
                }
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                if (isFinishing()) {
                    return;
                }

                avisarError(error);
                btnConfirmarEliminarEvento.setEnabled(true);
            }
        });
    }

    /**
     * Toast comun para los errores de la API.
     */
    private void avisarError(ApiService.ApiException error) {
        int mensaje = (error != null && error.isNetworkError())
                ? R.string.error_conexion
                : R.string.error_generico;
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP
        if (api != null) {
            api.shutdown();
        }
    }
}
