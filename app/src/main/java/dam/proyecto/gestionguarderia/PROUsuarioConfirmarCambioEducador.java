package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROUsuarioConfirmarCambioEducador extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView tvResumenUsuario, tvResumenCorreo, tvEstadoSeguridad;
    private Button btnConfirmarActualizar, btnVolverEditarClave;
    private TextView btnCancelarConfirmarClave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_21_usuario_confirmar_cambio_educador);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        tvResumenUsuario = findViewById(R.id.tvResumenUsuario);
        tvResumenCorreo = findViewById(R.id.tvResumenCorreo);
        tvEstadoSeguridad = findViewById(R.id.tvEstadoSeguridad);

        btnConfirmarActualizar = findViewById(R.id.btnConfirmarActualizar);
        btnVolverEditarClave = findViewById(R.id.btnVolverEditarClave);
        btnCancelarConfirmarClave = findViewById(R.id.btnCancelarConfirmarClave);

        // 2. Recibir datos del usuario desde la pantalla anterior
        Intent intentRecibido = getIntent();
        String nombre = intentRecibido.getStringExtra("NOMBRE_USUARIO");
        String correo = intentRecibido.getStringExtra("CORREO_USUARIO");

        if (nombre != null && !nombre.isEmpty()) {
            tvResumenUsuario.setText(nombre);
        }
        if (correo != null && !correo.isEmpty()) {
            tvResumenCorreo.setText(correo);
        }

        // 3. Barra superior: Menú y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROUsuarioPerfilEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        // 4. Botón Confirmar y actualizar -> Va a la pantalla final de éxito
        btnConfirmarActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROUsuarioConfirmacionRegistro.class);
                startActivity(intent);
                Toast.makeText(PROUsuarioConfirmarCambioEducador.this, "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show();
            }
        });

        // 5. Botón Volver a editar -> Regresa al formulario de contraseña
        btnVolverEditarClave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 6. Botón Cancelar -> Vuelve directo al Perfil descartando el cambio
        btnCancelarConfirmarClave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(PROUsuarioConfirmarCambioEducador.this, "Cambio de contraseña cancelado", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(PROUsuarioConfirmarCambioEducador.this, PROUsuarioPerfilEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }
        });
    }
}