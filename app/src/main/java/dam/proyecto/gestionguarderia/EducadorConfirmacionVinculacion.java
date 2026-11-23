package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

public class EducadorConfirmacionVinculacion extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.educador_confirmacion_vinculacion);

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
        Intent intent = new Intent(EducadorConfirmacionVinculacion.this, EducadorDashboardEducador.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
