package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.responses.RespuestaMensaje;

public class AuthRecuperarActivity extends AppCompatActivity {

    // Cliente para hablar con el servidor y los dos controles de la pantalla
    private ApiService api;
    private TextInputEditText etEmail;
    private MaterialButton btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_auth_02_recuperar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Creamos el cliente HTTP y buscamos los controles del layout
        api = new ApiService();
        etEmail = findViewById(R.id.etEmail);
        btnSend = findViewById(R.id.btnSend);

        btnSend.setOnClickListener(v -> enviarCorreo());
    }

    // Comprueba el correo y pide al servidor que mande el enlace de recuperación
    private void enviarCorreo() {
        String email = "";
        if (etEmail.getText() != null) {
            // Quitamos espacios para no mandar un correo con huecos
            email = etEmail.getText().toString().trim();
        }

        // Si está vacío no llamamos al servidor, solo avisamos
        if (email.isEmpty()) {
            Toast.makeText(this, R.string.forgot_error_mail, Toast.LENGTH_SHORT).show();
            return;
        }

        // Apagamos el botón para que no se pueda pulsar dos veces mientras espera
        btnSend.setEnabled(false);

        // El servidor espera un JSON con el campo "email"
        Map<String, String> cuerpo = new HashMap<>();
        cuerpo.put("email", email);

        // Llamada asíncrona: la respuesta llega en el hilo principal
        api.postAsync("/api/password/forgot", cuerpo, RespuestaMensaje.class,
                new ApiService.Callback<RespuestaMensaje>() {
                    @Override
                    public void onSuccess(RespuestaMensaje datos) {
                        // Todo ha ido bien: avisamos y pasamos a la pantalla de "correo enviado"
                        Toast.makeText(AuthRecuperarActivity.this,
                                R.string.forgot_enviado, Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(AuthRecuperarActivity.this,
                                AuthEmailEnviadoActivity.class));

                        // Volvemos a dejar el botón activo por si el usuario vuelve atrás
                        btnSend.setEnabled(true);
                    }

                    @Override
                    public void onError(ApiService.ApiException error) {
                        // Si no hubo conexión lo decimos claro; si no, mensaje genérico
                        int mensaje;
                        if (error.isNetworkError()) {
                            mensaje = R.string.error_conexion;
                        } else {
                            mensaje = R.string.error_generico;
                        }
                        Toast.makeText(AuthRecuperarActivity.this,
                                mensaje, Toast.LENGTH_SHORT).show();

                        btnSend.setEnabled(true);
                    }
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP cuando la pantalla se destruye
        api.shutdown();
    }
}
