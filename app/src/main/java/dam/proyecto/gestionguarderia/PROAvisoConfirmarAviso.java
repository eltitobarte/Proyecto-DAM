package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROAvisoConfirmarAviso extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView btnEditarRapidoAviso;
    private TextView tvResumenTituloAviso, tvResumenNivelAviso, tvResumenDescripcionAviso;
    private Button btnConfirmarPublicar, btnVolverEditarAviso;
    private TextView btnCancelarConfirmarAviso;

    private String tituloAviso = "🟡  Excursión al Planetario de Madrid";
    private String descripcionAviso = "La excursión será el 24 de septiembre de 09:00 a 15:00. Autorización firmada por las familias antes del 22.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_08_aviso_confirmar_aviso);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnEditarRapidoAviso = findViewById(R.id.btnEditarRapidoAviso);

        tvResumenTituloAviso = findViewById(R.id.tvResumenTituloAviso);
        tvResumenNivelAviso = findViewById(R.id.tvResumenNivelAviso);
        tvResumenDescripcionAviso = findViewById(R.id.tvResumenDescripcionAviso);

        btnConfirmarPublicar = findViewById(R.id.btnConfirmarPublicar);
        btnVolverEditarAviso = findViewById(R.id.btnVolverEditarAviso);
        btnCancelarConfirmarAviso = findViewById(R.id.btnCancelarConfirmarAviso);

        // 2. Recibir datos enviados desde AvisosCrearAviso
        Intent intentRecibido = getIntent();
        String titulo = intentRecibido.getStringExtra("TITULO_AVISO");
        String nivel = intentRecibido.getStringExtra("NIVEL_AVISO");
        String descripcion = intentRecibido.getStringExtra("DESCRIPCION_AVISO");

        if (titulo != null && !titulo.isEmpty()) {
            tituloAviso = titulo;
            tvResumenTituloAviso.setText(titulo);
        }
        if (nivel != null && !nivel.isEmpty()) {
            tvResumenNivelAviso.setText(nivel);
        }
        if (descripcion != null && !descripcion.isEmpty()) {
            descripcionAviso = descripcion;
            tvResumenDescripcionAviso.setText(descripcion);
        }

        // 3. Barra superior: Menú (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 4. Botón Volver a editar y lápiz rápido -> Regresan al formulario
        View.OnClickListener volverAEditarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnEditarRapidoAviso.setOnClickListener(volverAEditarListener);
        btnVolverEditarAviso.setOnClickListener(volverAEditarListener);

        // 5. Botón Confirmar y publicar -> Publica y vuelve a AvisosListaAvisos mostrando el aviso nuevo
        btnConfirmarPublicar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROAvisoConfirmacionRegistro.class);
                intent.putExtra("NUEVO_AVISO_TITULO", tituloAviso);
                intent.putExtra("NUEVO_AVISO_DESC", descripcionAviso);
                startActivity(intent);
                finish();
            }
        });

        // 6. Botón Cancelar -> Descarta el aviso y vuelve directo a AvisosListaAvisos
        btnCancelarConfirmarAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROAvisoConfirmarAviso.this,
                        "Publicación cancelada", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROAvisoConfirmarAviso.this, PROAvisoListaAviso.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }
}