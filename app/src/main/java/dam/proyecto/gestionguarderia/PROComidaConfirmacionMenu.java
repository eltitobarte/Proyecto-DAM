package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PROComidaConfirmacionMenu extends AppCompatActivity {

    private TextView tvIconoCheckComida, tvTituloConfirmacionComida, tvSubtituloConfirmacionComida;
    private Handler handler;
    private Runnable redireccionRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_17_comida_confirmacion_menu);

        // 1. Enlazar vistas del XML
        tvIconoCheckComida = findViewById(R.id.tvIconoCheckComida);
        tvTituloConfirmacionComida = findViewById(R.id.tvTituloConfirmacionComida);
        tvSubtituloConfirmacionComida = findViewById(R.id.tvSubtituloConfirmacionComida);

        // 2. Personalizar el texto si recibimos el aula desde PROComidaMenuSemanal
        String aula = getIntent().getStringExtra("AULA");
        if (aula != null && !aula.isEmpty()) {
            tvSubtituloConfirmacionComida.setText(
                    "El menú quedará visible para las familias de la clase " + aula +
                            ". Espere unos segundos y será redirigido a la pantalla principal."
            );
        }

        // 3. Redirección automática a la pantalla principal tras 2.5 segundos
        handler = new Handler(Looper.getMainLooper());
        redireccionRunnable = new Runnable() {
            @Override
            public void run() {
                volverAPantallaPrincipal();
            }
        };
        handler.postDelayed(redireccionRunnable, 2500);

        // 4. Si se toca la pantalla antes, redirige al instante
        findViewById(android.R.id.content).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handler.removeCallbacks(redireccionRunnable);
                volverAPantallaPrincipal();
            }
        });
    }

    private void volverAPantallaPrincipal() {
        Intent intent = new Intent(PROComidaConfirmacionMenu.this, PROEducadorDashboardEducador.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && redireccionRunnable != null) {
            handler.removeCallbacks(redireccionRunnable);
        }
    }
}