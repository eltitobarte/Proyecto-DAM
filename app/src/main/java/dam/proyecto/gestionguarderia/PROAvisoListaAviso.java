package dam.proyecto.gestionguarderia;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROAvisoListaAviso extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView tvTituloAviso1, tvTituloAviso2, tvTituloAviso3;
    private TextView btnBorrarAviso1, btnBorrarAviso2, btnBorrarAviso3;
    private Button btnNuevoAviso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_06_aviso_lista_aviso);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        tvTituloAviso1 = findViewById(R.id.tvTituloAviso1);
        tvTituloAviso2 = findViewById(R.id.tvTituloAviso2);
        tvTituloAviso3 = findViewById(R.id.tvTituloAviso3);

        btnBorrarAviso1 = findViewById(R.id.btnBorrarAviso1);
        btnBorrarAviso2 = findViewById(R.id.btnBorrarAviso2);
        btnBorrarAviso3 = findViewById(R.id.btnBorrarAviso3);

        btnNuevoAviso = findViewById(R.id.btnNuevoAviso);

        // Si volvemos de publicar un aviso nuevo, lo mostramos en pantalla
        Intent intentRecibido = getIntent();
        if (intentRecibido.hasExtra("NUEVO_AVISO_TITULO")) {
            String tituloNuevo = intentRecibido.getStringExtra("NUEVO_AVISO_TITULO");
            if (tituloNuevo != null && !tituloNuevo.isEmpty()) {
                tvTituloAviso3.setText(tituloNuevo);
            }
        }

        // 2. Barra superior: Menú (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoListaAviso.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoListaAviso.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 3. Papeleras de borrado -> Abren AvisosEliminarAviso con el título del aviso pulsado
        btnBorrarAviso1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConfirmacionBorrar(tvTituloAviso1.getText().toString());
            }
        });

        btnBorrarAviso2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConfirmacionBorrar(tvTituloAviso2.getText().toString());
            }
        });

        btnBorrarAviso3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConfirmacionBorrar(tvTituloAviso3.getText().toString());
            }
        });

        // 4. Botón flotante + Nuevo Aviso -> Navega a AvisosCrearAviso
        btnNuevoAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoListaAviso.this, PROAvisoCrearAviso.class);
                startActivity(intent);
                Toast.makeText(PROAvisoListaAviso.this, "Abriendo formulario de nuevo aviso...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void abrirConfirmacionBorrar(String tituloAviso) {
        Intent intent = new Intent(this, PROAvisoEliminarAviso.class);
        intent.putExtra("TITULO_AVISO", tituloAviso);
        startActivity(intent);
    }
}