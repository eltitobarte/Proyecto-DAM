package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PROUsuarioCambiarContrasenaEducador extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private EditText etContrasenaActual, etNuevaContrasena, etConfirmarNuevaContrasena;
    private TextView btnMostrarContrasena;

    private TextView chkReqLongitud, tvReqLongitud;
    private TextView chkReqNumero, tvReqNumero;
    private TextView chkReqMayuscula, tvReqMayuscula;
    private TextView chkReqSimbolo, tvReqSimbolo;

    private Button btnActualizarContrasena, btnCancelarCambioContrasena;

    private boolean contrasenaVisible = false;
    private boolean requisitosCumplidos = false;
    private String nombreUsuario, correoUsuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_20_usuario_cambiar_contrasena_educador);

        // 1. Recibir datos del usuario desde el Perfil
        nombreUsuario = getIntent().getStringExtra("NOMBRE_USUARIO");
        correoUsuario = getIntent().getStringExtra("CORREO_USUARIO");

        // 2. Enlazar vistas
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        etContrasenaActual = findViewById(R.id.etContrasenaActual);
        btnMostrarContrasena = findViewById(R.id.btnMostrarContrasena);
        etNuevaContrasena = findViewById(R.id.etNuevaContrasena);
        etConfirmarNuevaContrasena = findViewById(R.id.etConfirmarNuevaContrasena);

        chkReqLongitud = findViewById(R.id.chkReqLongitud);
        tvReqLongitud = findViewById(R.id.tvReqLongitud);
        chkReqNumero = findViewById(R.id.chkReqNumero);
        tvReqNumero = findViewById(R.id.tvReqNumero);
        chkReqMayuscula = findViewById(R.id.chkReqMayuscula);
        tvReqMayuscula = findViewById(R.id.tvReqMayuscula);
        chkReqSimbolo = findViewById(R.id.chkReqSimbolo);
        tvReqSimbolo = findViewById(R.id.tvReqSimbolo);

        btnActualizarContrasena = findViewById(R.id.btnActualizarContrasena);
        btnCancelarCambioContrasena = findViewById(R.id.btnCancelarCambioContrasena);

        // 3. Barra superior
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROUsuarioCambiarContrasenaEducador.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Vuelve al perfil
            }
        });

        // 4. Botón Mostrar / Ocultar contraseña actual
        btnMostrarContrasena.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (contrasenaVisible) {
                    etContrasenaActual.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    btnMostrarContrasena.setText("Mostrar");
                    contrasenaVisible = false;
                } else {
                    etContrasenaActual.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    btnMostrarContrasena.setText("Ocultar");
                    contrasenaVisible = true;
                }
                etContrasenaActual.setSelection(etContrasenaActual.getText().length());
            }
        });

        // 5. Validación en tiempo real al escribir la nueva contraseña
        TextWatcher validadorWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validarContrasenaEnTiempoReal();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etNuevaContrasena.addTextChangedListener(validadorWatcher);
        etConfirmarNuevaContrasena.addTextChangedListener(validadorWatcher);

        // 6. Botón Actualizar Contraseña
        btnActualizarContrasena.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nueva = etNuevaContrasena.getText().toString();
                String confirmar = etConfirmarNuevaContrasena.getText().toString();

                if (!requisitosCumplidos) {
                    Toast.makeText(PROUsuarioCambiarContrasenaEducador.this,
                            "Cumple todos los requisitos de seguridad primero", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!nueva.equals(confirmar)) {
                    Toast.makeText(PROUsuarioCambiarContrasenaEducador.this,
                            "Las contraseñas nuevas no coinciden", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(PROUsuarioCambiarContrasenaEducador.this, PROUsuarioConfirmarCambioEducador.class);
                intent.putExtra("NOMBRE_USUARIO", nombreUsuario);
                intent.putExtra("CORREO_USUARIO", correoUsuario);
                // La contrasena nueva viaja hasta la pantalla de confirmacion,
                // que es la que llama a la API
                intent.putExtra("CONTRASENA_NUEVA", nueva);
                startActivity(intent);
                Toast.makeText(PROUsuarioCambiarContrasenaEducador.this, "Contraseña válida. Pasando a confirmar...", Toast.LENGTH_SHORT).show();
            }
        });

        // 7. Botón Cancelar
        btnCancelarCambioContrasena.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void validarContrasenaEnTiempoReal() {
        String pass = etNuevaContrasena.getText().toString();
        String confirm = etConfirmarNuevaContrasena.getText().toString();

        boolean tiene8 = pass.length() >= 8;
        boolean tieneNumero = pass.matches(".*\\d.*");
        boolean tieneMayuscula = pass.matches(".*[A-Z].*");
        boolean tieneSimbolo = pass.matches(".*[^a-zA-Z0-9].*");

        actualizarIndicador(chkReqLongitud, tvReqLongitud, tiene8);
        actualizarIndicador(chkReqNumero, tvReqNumero, tieneNumero);
        actualizarIndicador(chkReqMayuscula, tvReqMayuscula, tieneMayuscula);
        actualizarIndicador(chkReqSimbolo, tvReqSimbolo, tieneSimbolo);

        requisitosCumplidos = tiene8 && tieneNumero && tieneMayuscula && tieneSimbolo;
        boolean todoListo = requisitosCumplidos && !confirm.isEmpty() && pass.equals(confirm);

        if (todoListo) {
            btnActualizarContrasena.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#A3C9A8")));
            btnActualizarContrasena.setTextColor(Color.BLACK);
        } else {
            btnActualizarContrasena.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#CCCCCC")));
            btnActualizarContrasena.setTextColor(Color.parseColor("#757575"));
        }
    }

    private void actualizarIndicador(TextView checkBox, TextView texto, boolean cumplido) {
        if (cumplido) {
            checkBox.setBackgroundColor(Color.parseColor("#22C55E"));
            checkBox.setText("✓");
            texto.setTextColor(Color.BLACK);
        } else {
            checkBox.setBackgroundColor(Color.parseColor("#E0E0E0"));
            checkBox.setText("");
            texto.setTextColor(Color.parseColor("#757575"));
        }
    }
}