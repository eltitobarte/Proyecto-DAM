package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// Pantalla de exito: se muestra cuando el registro diario se ha guardado.
// Si recibe el nombre del alumno lo ensena; luego vuelve sola al dashboard.
public class PROEducadorConfirmacionVinculacion extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_05_educador_confirmacion_vinculacion);

        // Nombre del alumno que nos manda la pantalla de confirmar
        String nombreAlumno = getIntent().getStringExtra("NOMBRE_ALUMNO");
        TextView tvTitulo = findViewById(R.id.tvTituloConfirmacion);
        TextView tvSubtitulo = findViewById(R.id.tvSubtituloConfirmacion);

        if (nombreAlumno != null && !nombreAlumno.isEmpty()) {
            tvTitulo.setText("Se ha guardado el registro de\n" + nombreAlumno + ".");
            tvSubtitulo.setText("El resumen ya está disponible en la app para la familia.");
        }

        // Redirección automática al Dashboard tras 2.5 segundos
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                volverAlDashboard();
            }
        }, 2500);

        // Si el usuario toca la pantalla antes, vuelve inmediatamente
        findViewById(android.R.id.content).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                volverAlDashboard();
            }
        });
    }

    private void volverAlDashboard() {
        Intent intent = new Intent(PROEducadorConfirmacionVinculacion.this, PROEducadorDashboardEducador.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
