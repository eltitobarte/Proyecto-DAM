package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROAvisoEliminarAviso extends AppCompatActivity {

    private TextView tvIconoPapeleraAviso, tvTituloEliminarAviso, tvMensajeEliminarAviso;
    private Button btnConfirmarEliminarAviso, btnCancelarEliminarAviso;

    private String tituloAviso = "Excursión clase CEBRA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_09_aviso_eliminar_aviso);

        // 1. Enlazar vistas del XML
        tvIconoPapeleraAviso = findViewById(R.id.tvIconoPapeleraAviso);
        tvTituloEliminarAviso = findViewById(R.id.tvTituloEliminarAviso);
        tvMensajeEliminarAviso = findViewById(R.id.tvMensajeEliminarAviso);

        btnConfirmarEliminarAviso = findViewById(R.id.btnConfirmarEliminarAviso);
        btnCancelarEliminarAviso = findViewById(R.id.btnCancelarEliminarAviso);

        // 2. Recibir el título del aviso desde AvisosListaAvisos
        String avisoRecibido = getIntent().getStringExtra("TITULO_AVISO");
        if (avisoRecibido != null && !avisoRecibido.isEmpty()) {
            tituloAviso = avisoRecibido;
            tvMensajeEliminarAviso.setText(
                    "Esta acción eliminará la notificación\n\"" + tituloAviso + "\" para todas las familias."
            );
        }

        // 3. Botón Sí, eliminar aviso -> Confirma el borrado y regresa a AvisosListaAvisos
        btnConfirmarEliminarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROAvisoEliminarAviso.this,
                        "Aviso \"" + tituloAviso + "\" eliminado", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROAvisoEliminarAviso.this, PROAvisoListaAviso.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });

        // 4. Botón Cancelar -> Cierra el modal y regresa al listado
        btnCancelarEliminarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}