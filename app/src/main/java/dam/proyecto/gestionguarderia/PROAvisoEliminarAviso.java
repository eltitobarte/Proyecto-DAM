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
 * Confirmacion para borrar un aviso.
 *
 * <p>Recibe el id del aviso desde el listado y, al confirmar, lo borra en la
 * API con un DELETE. Si todo va bien vuelve al listado, que se recarga solo.</p>
 */
public class PROAvisoEliminarAviso extends AppCompatActivity {

    // Cliente HTTP
    private ApiService api;

    private TextView tvIconoPapeleraAviso, tvTituloEliminarAviso, tvMensajeEliminarAviso;
    private Button btnConfirmarEliminarAviso, btnCancelarEliminarAviso;

    // Datos del aviso que vamos a borrar
    private String tituloAviso = "";
    private int avisoId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_09_aviso_eliminar_aviso);

        // Preparamos el cliente de la API
        api = new ApiService();

        // 1. Enlazar vistas del XML
        tvIconoPapeleraAviso = findViewById(R.id.tvIconoPapeleraAviso);
        tvTituloEliminarAviso = findViewById(R.id.tvTituloEliminarAviso);
        tvMensajeEliminarAviso = findViewById(R.id.tvMensajeEliminarAviso);

        btnConfirmarEliminarAviso = findViewById(R.id.btnConfirmarEliminarAviso);
        btnCancelarEliminarAviso = findViewById(R.id.btnCancelarEliminarAviso);

        // 2. Recibir el titulo y el id del aviso desde el listado
        Intent intentRecibido = getIntent();

        String titulo = intentRecibido.getStringExtra("TITULO_AVISO");
        if (titulo != null && !titulo.isEmpty()) {
            tituloAviso = titulo;
            tvMensajeEliminarAviso.setText(
                    "Esta acción eliminará la notificación\n\"" + tituloAviso + "\" para todas las familias."
            );
        }

        avisoId = intentRecibido.getIntExtra("AVISO_ID", 0);

        // 3. Boton Si, eliminar aviso -> lo borra en la API
        btnConfirmarEliminarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                borrarAviso();
            }
        });

        // 4. Boton Cancelar -> cierra la pantalla y vuelve al listado
        btnCancelarEliminarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // DELETE /api/eventos/{id}
    private void borrarAviso() {
        if (avisoId == 0) {
            Toast.makeText(this, "No se ha podido identificar el aviso", Toast.LENGTH_LONG).show();
            return;
        }

        // Evitamos que se pulse dos veces mientras se borra
        btnConfirmarEliminarAviso.setEnabled(false);
        btnConfirmarEliminarAviso.setText("Eliminando...");

        api.deleteAsync("/api/eventos/" + avisoId, Void.class, new ApiService.Callback<Void>() {

            @Override
            public void onSuccess(Void datos) {
                Toast.makeText(PROAvisoEliminarAviso.this,
                        "Aviso eliminado", Toast.LENGTH_SHORT).show();

                // Volvemos al listado: al pasar por onResume se recarga solo
                Intent intent = new Intent(PROAvisoEliminarAviso.this, PROAvisoListaAviso.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                int mensaje = error.isNetworkError() ? R.string.error_conexion : R.string.error_generico;
                Toast.makeText(PROAvisoEliminarAviso.this, mensaje, Toast.LENGTH_LONG).show();

                // Dejamos el boton como estaba para poder reintentar
                btnConfirmarEliminarAviso.setEnabled(true);
                btnConfirmarEliminarAviso.setText("Sí, eliminar aviso");
            }
        });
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
