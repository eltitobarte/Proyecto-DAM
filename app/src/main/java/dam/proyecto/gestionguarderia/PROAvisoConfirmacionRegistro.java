package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PROAvisoConfirmacionRegistro extends AppCompatActivity {

    private TextView tvIconoCheckAviso, tvTituloConfirmacionAviso, tvSubtituloConfirmacionAviso;
    private Handler handler;
    private Runnable redireccionRunnable;

    private String nuevoAvisoTitulo = "";
    private String nuevoAvisoDesc = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_10_aviso_confirmacion_registro);

        // 1. Enlazar vistas del XML
        tvIconoCheckAviso = findViewById(R.id.tvIconoCheckAviso);
        tvTituloConfirmacionAviso = findViewById(R.id.tvTituloConfirmacionAviso);
        tvSubtituloConfirmacionAviso = findViewById(R.id.tvSubtituloConfirmacionAviso);

        // 2. Recibir los datos del aviso confirmado para pasarlos al listado principal
        Intent intentRecibido = getIntent();
        if (intentRecibido.hasExtra("NUEVO_AVISO_TITULO")) {
            nuevoAvisoTitulo = intentRecibido.getStringExtra("NUEVO_AVISO_TITULO");
        }
        if (intentRecibido.hasExtra("NUEVO_AVISO_DESC")) {
            nuevoAvisoDesc = intentRecibido.getStringExtra("NUEVO_AVISO_DESC");
        }

        // 3. Redirección automática al listado de avisos tras 2.5 segundos
        handler = new Handler(Looper.getMainLooper());
        redireccionRunnable = new Runnable() {
            @Override
            public void run() {
                volverAListaAvisos();
            }
        };
        handler.postDelayed(redireccionRunnable, 2500);

        // 4. Si se toca cualquier parte de la pantalla antes, redirige al instante
        findViewById(android.R.id.content).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handler.removeCallbacks(redireccionRunnable);
                volverAListaAvisos();
            }
        });
    }

    private void volverAListaAvisos() {

        Intent intent = new Intent(PROAvisoConfirmacionRegistro.this, PROAvisoListaAviso.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        if (!nuevoAvisoTitulo.isEmpty()) {
            intent.putExtra("NUEVO_AVISO_TITULO", nuevoAvisoTitulo);
            intent.putExtra("NUEVO_AVISO_DESC", nuevoAvisoDesc);
        }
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