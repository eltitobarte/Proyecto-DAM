package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PROUsuarioConfirmacionRegistro extends AppCompatActivity {

    private TextView tvIconoCheckUsuario, tvTituloConfirmacionUsuario, tvSubtituloConfirmacionUsuario;
    private Handler handler;
    private Runnable redireccionRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_22_usuario_confirmacion_registro);

        // 1. Enlazar vistas del XML
        tvIconoCheckUsuario = findViewById(R.id.tvIconoCheckUsuario);
        tvTituloConfirmacionUsuario = findViewById(R.id.tvTituloConfirmacionUsuario);
        tvSubtituloConfirmacionUsuario = findViewById(R.id.tvSubtituloConfirmacionUsuario);

        // 2. Redirección automática al Perfil tras 2.5 segundos
        handler = new Handler(Looper.getMainLooper());
        redireccionRunnable = new Runnable() {
            @Override
            public void run() {
                volverAlPerfil();
            }
        };
        handler.postDelayed(redireccionRunnable, 2500);

        // 3. Si el usuario toca cualquier parte de la pantalla antes, vuelve al instante
        findViewById(android.R.id.content).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handler.removeCallbacks(redireccionRunnable);
                volverAlPerfil();
            }
        });
    }

    private void volverAlPerfil() {
        Intent intent = new Intent(PROUsuarioConfirmacionRegistro.this, PROUsuarioPerfilEducador.class);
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