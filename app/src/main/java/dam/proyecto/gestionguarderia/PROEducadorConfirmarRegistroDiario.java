package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROEducadorConfirmarRegistroDiario extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView btnEditarRapido, tvSubtituloAlumno;
    private TextView tvResumenSueno, tvResumenAlimentacion, tvResumenPanal, tvResumenObservaciones;
    private Button btnConfirmarEnviar, btnVolverEditar;
    private TextView btnCancelar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_03_educador_confirmar_registro_diario);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnEditarRapido = findViewById(R.id.btnEditarRapido);
        tvSubtituloAlumno = findViewById(R.id.tvSubtituloAlumno);

        tvResumenSueno = findViewById(R.id.tvResumenSueno);
        tvResumenAlimentacion = findViewById(R.id.tvResumenAlimentacion);
        tvResumenPanal = findViewById(R.id.tvResumenPanal);
        tvResumenObservaciones = findViewById(R.id.tvResumenObservaciones);

        btnConfirmarEnviar = findViewById(R.id.btnConfirmarEnviar);
        btnVolverEditar = findViewById(R.id.btnVolverEditar);
        btnCancelar = findViewById(R.id.btnCancelar);

        // 2. Recibir datos enviados desde PROEducadorFichaAlumnoRegistro
        Intent intentRecibido = getIntent();
        final String nombreAlumno = intentRecibido.getStringExtra("NOMBRE_ALUMNO");
        String siesta = intentRecibido.getStringExtra("SIESTA");
        String alimentacion = intentRecibido.getStringExtra("ALIMENTACION");
        String panal = intentRecibido.getStringExtra("PANAL");
        String observaciones = intentRecibido.getStringExtra("OBSERVACIONES");

        if (nombreAlumno != null && !nombreAlumno.isEmpty()) {
            tvSubtituloAlumno.setText("Alumno: " + nombreAlumno + " · Aula La Ranita");
        }
        if (siesta != null && !siesta.isEmpty()) {
            tvResumenSueno.setText("⏱ " + siesta);
        }
        if (alimentacion != null && !alimentacion.isEmpty()) {
            tvResumenAlimentacion.setText("🍼 " + alimentacion);
        }
        if (panal != null && !panal.isEmpty()) {
            tvResumenPanal.setText(panal);
        }
        if (observaciones != null && !observaciones.isEmpty()) {
            tvResumenObservaciones.setText(observaciones);
        }

        // 3. Volver a editar
        View.OnClickListener volverAEditarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnEditarRapido.setOnClickListener(volverAEditarListener);
        btnVolverEditar.setOnClickListener(volverAEditarListener);

        // 4. Cancelar -> Abre modal de confirmación de borrado (PROEducadorEliminarRegistro)
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROEducadorConfirmarRegistroDiario.this, PROEducadorEliminarRegistro.class);
                intent.putExtra("NOMBRE_ALUMNO", nombreAlumno != null ? nombreAlumno : "Lucas García");
                startActivity(intent);
            }
        });

        // 5. Confirmar y enviar -> Abre pantalla de éxito (PROEducadorConfirmacionVinculacion)
        btnConfirmarEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROEducadorConfirmarRegistroDiario.this, PROEducadorConfirmacionVinculacion.class);
                startActivity(intent);
            }
        });
    }
}