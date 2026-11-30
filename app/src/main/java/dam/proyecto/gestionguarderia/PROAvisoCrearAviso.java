package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROAvisoCrearAviso extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private EditText etTituloAviso, etDescripcionAviso;
    private TextView btnNivelRojo, btnNivelAmarillo, btnNivelAzul;
    private Button btnPublicarAviso, btnCancelarAviso;

    private String nivelSeleccionado = "Amarillo · Aviso";
    private String iconoNivel = "🟡";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_07_aviso_crear_aviso);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        etTituloAviso = findViewById(R.id.etTituloAviso);
        etDescripcionAviso = findViewById(R.id.etDescripcionAviso);

        btnNivelRojo = findViewById(R.id.btnNivelRojo);
        btnNivelAmarillo = findViewById(R.id.btnNivelAmarillo);
        btnNivelAzul = findViewById(R.id.btnNivelAzul);

        btnPublicarAviso = findViewById(R.id.btnPublicarAviso);
        btnCancelarAviso = findViewById(R.id.btnCancelarAviso);

        // 2. Barra superior: Menú (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoCrearAviso.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoCrearAviso.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 3. Selector de nivel de aviso
        btnNivelRojo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarNivel("Rojo · Crítico", "🔴", btnNivelRojo);
            }
        });

        btnNivelAmarillo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarNivel("Amarillo · Aviso", "🟡", btnNivelAmarillo);
            }
        });

        btnNivelAzul.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarNivel("Azul · Recordatorio", "🔵", btnNivelAzul);
            }
        });

// 4. Botón Publicar aviso -> Navega a la pantalla de confirmación
        btnPublicarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String titulo = etTituloAviso.getText().toString().trim();
                String descripcion = etDescripcionAviso.getText().toString().trim();

                if (titulo.isEmpty()) {
                    Toast.makeText(PROAvisoCrearAviso.this, "Introduce un título para el aviso", Toast.LENGTH_SHORT).show();
                    return;
                }

                String tituloConIcono = iconoNivel + "  " + titulo;

                Intent intent = new Intent(PROAvisoCrearAviso.this, PROAvisoConfirmarAviso.class);
                intent.putExtra("TITULO_AVISO", tituloConIcono);
                intent.putExtra("NIVEL_AVISO", iconoNivel + " " + nivelSeleccionado);
                intent.putExtra("DESCRIPCION_AVISO", descripcion);
                startActivity(intent);
            }
        });

        // 5. Botón Cancelar -> Vuelve a AvisosListaAvisos sin publicar
        btnCancelarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void seleccionarNivel(String nivel, String icono, TextView botonActivo) {
        nivelSeleccionado = nivel;
        iconoNivel = icono;

        resetearBotonNivel(btnNivelRojo);
        resetearBotonNivel(btnNivelAmarillo);
        resetearBotonNivel(btnNivelAzul);

        botonActivo.setBackgroundColor(Color.parseColor("#A3C9A8"));
        botonActivo.setTextColor(Color.BLACK);
        botonActivo.setTypeface(null, Typeface.BOLD);
    }

    private void resetearBotonNivel(TextView tv) {
        tv.setBackgroundColor(Color.parseColor("#FAFAFA"));
        tv.setTextColor(Color.parseColor("#616161"));
        tv.setTypeface(null, Typeface.NORMAL);
    }
}