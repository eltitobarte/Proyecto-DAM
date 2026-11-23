package dam.proyecto.gestionguarderia;


import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class UsuarioPerfilEducador extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView tvAvatarUsuario, tvNombreUsuarioCabecera, tvRolUsuarioCabecera;
    private TextView tvNombrePerfil, tvRolPerfil, tvCentroPerfil, tvCorreoPerfil;
    private Button btnCambiarContrasena;
    private TextView btnCerrarSesion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.usuario_perfil_educador);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        tvAvatarUsuario = findViewById(R.id.tvAvatarUsuario);
        tvNombreUsuarioCabecera = findViewById(R.id.tvNombreUsuarioCabecera);
        tvRolUsuarioCabecera = findViewById(R.id.tvRolUsuarioCabecera);

        tvNombrePerfil = findViewById(R.id.tvNombrePerfil);
        tvRolPerfil = findViewById(R.id.tvRolPerfil);
        tvCentroPerfil = findViewById(R.id.tvCentroPerfil);
        tvCorreoPerfil = findViewById(R.id.tvCorreoPerfil);

        btnCambiarContrasena = findViewById(R.id.btnCambiarContrasena);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        // 2. Barra superior: volver al Dashboard desde el menú
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(UsuarioPerfilEducador.this, EducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(UsuarioPerfilEducador.this, "Ya estás en tu perfil", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. Botón Cambiar contraseña -> Navega a UsuarioCambiarContrasenaEducador
        btnCambiarContrasena.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre = tvNombrePerfil.getText().toString();
                String correo = tvCorreoPerfil.getText().toString();

                // Descomenta estas líneas en cuanto creemos UsuarioCambiarContrasenaEducador.java:
                // Intent intent = new Intent(UsuarioPerfilEducador.this, UsuarioCambiarContrasenaEducador.class);
                // intent.putExtra("NOMBRE_USUARIO", nombre);
                // intent.putExtra("CORREO_USUARIO", correo);
                // startActivity(intent);
                Toast.makeText(UsuarioPerfilEducador.this, "Abriendo cambio de contraseña...", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. Botón Cerrar sesión
        btnCerrarSesion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(UsuarioPerfilEducador.this)
                        .setTitle("Cerrar sesión")
                        .setMessage("¿Seguro que quieres cerrar tu sesión actual?")
                        .setPositiveButton("Sí, salir", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                Toast.makeText(UsuarioPerfilEducador.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(UsuarioPerfilEducador.this, EducadorDashboardEducador.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                startActivity(intent);
                                finish();
                            }
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
    }
}