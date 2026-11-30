package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROCalendarioEliminarActividad extends AppCompatActivity {

    private TextView tvIconoPapeleraEvento, tvTituloEliminarEvento, tvMensajeEliminarEvento;
    private Button btnConfirmarEliminarEvento, btnCancelarEliminarEvento;

    private String nombreActividad = "Excursión al Planetario";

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

        // 2. Recibir el nombre del evento desde la pantalla anterior
        String actividadRecibida = getIntent().getStringExtra("NOMBRE_ACTIVIDAD");
        if (actividadRecibida != null && !actividadRecibida.isEmpty()) {
            nombreActividad = actividadRecibida;
            tvMensajeEliminarEvento.setText(
                    "Esta acción no se puede deshacer. Se\neliminará \"" + nombreActividad + "\"."
            );
        }

        // 3. Botón Sí, eliminar evento -> Confirma borrado y regresa a PROCalendarioVistaCalendario
        btnConfirmarEliminarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROCalendarioEliminarActividad.this,
                        "Evento \"" + nombreActividad + "\" eliminado", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROCalendarioEliminarActividad.this, PROCalendarioVistaCalendario.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });

        // 4. Botón Cancelar -> Cierra el modal y vuelve a la pantalla anterior
        btnCancelarEliminarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}