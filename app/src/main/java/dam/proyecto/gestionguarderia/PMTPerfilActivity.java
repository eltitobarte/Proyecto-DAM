package dam.proyecto.gestionguarderia;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

// Perfil del usuario de familia.
// Aquí están los menores, la salud, la seguridad y el cierre de sesión.
public class PMTPerfilActivity extends AppCompatActivity {

    // Cliente para hablar con la API (lo apagamos en onDestroy)
    private ApiService api;

    // Acceso a la sesión guardada en el móvil (id, nombre, correo...)
    private ConfigApp config;

    // Textos de la tarjeta de cuenta que rellenamos con los datos del servidor
    private TextView tvAccountName;
    private TextView tvAccountEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_11_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Preparamos la sesión local y el cliente HTTP
        config = new ConfigApp(this);
        api = new ApiService();

        // Los dos textos del diseño donde enseñamos el nombre y el correo
        tvAccountName = findViewById(R.id.tvAccountName);
        tvAccountEmail = findViewById(R.id.tvAccountEmail);

        // El icono de menú vuelve atrás; el del muñeco no hace nada porque ya estamos en el perfil
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // Botón "Editar perfil": abre el diálogo para cambiar nombre, apellidos y correo
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> abrirEditarPerfil());

        // Menores: lleva al listado de niños
        findViewById(R.id.cardMinors).setOnClickListener(v -> startActivity(new Intent(this, PMTMenoresActivity.class)));
        findViewById(R.id.rowChild1).setOnClickListener(v -> startActivity(new Intent(this, PMTMenoresActivity.class)));
        findViewById(R.id.rowChild2).setOnClickListener(v -> startActivity(new Intent(this, PMTMenoresActivity.class)));

        // Salud y contraseña ya tienen su pantalla
        findViewById(R.id.cardHealth).setOnClickListener(v -> startActivity(new Intent(this, PMTSaludActivity.class)));
        findViewById(R.id.cardSecurity).setOnClickListener(v -> startActivity(new Intent(this, PMTCambiarContrasenaActivity.class)));
        findViewById(R.id.btnChangePassword).setOnClickListener(v -> startActivity(new Intent(this, PMTCambiarContrasenaActivity.class)));

        // Cierre de sesión: primero preguntamos con el diálogo del diseño
        findViewById(R.id.btnLogout).setOnClickListener(v -> preguntarCerrarSesion());

        // Por último pedimos los datos del usuario a la API para rellenar la tarjeta
        cargarPerfil();
    }

    // Pide a la API los datos del usuario que ha iniciado sesión.
    // Usamos el id que guardamos en la sesión local al hacer login.
    private void cargarPerfil() {
        int id = config.getUserId();

        if (id == 0) {
            // Sin id no hay sesión: no llamamos al servidor y dejamos un texto neutro
            tvAccountName.setText(R.string.profile_account_empty);
            tvAccountEmail.setText("");
            return;
        }

        // Ruta del contrato: los datos de un usuario concreto
        String ruta = "/api/usuarios/" + id;

        // La petición va en segundo plano y el resultado llega al hilo principal,
        // así que dentro del callback ya podemos tocar los TextView sin problema.
        api.getAsync(ruta, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {

            @Override
            public void onSuccess(UsuarioApi usuario) {
                // Puede llegar null si el cuerpo venía vacío; lo tratamos como error
                if (usuario == null) {
                    mostrarDatosGuardados();
                    return;
                }

                // Juntamos nombre y apellidos para que se lea como una sola línea
                String nombreCompleto = (usuario.nombre == null ? "" : usuario.nombre)
                        + " " + (usuario.apellidos == null ? "" : usuario.apellidos);
                tvAccountName.setText(nombreCompleto.trim());

                // El correo puede venir null; en ese caso dejamos el texto vacío
                tvAccountEmail.setText(usuario.correoElectronico == null ? "" : usuario.correoElectronico);

                // Guardamos los datos en la sesión local para no tener que
                // volver a pedirlos cada vez que se abra el perfil
                // Si algún campo viene null guardamos cadena vacía, para que
                // la sesión local no se quede con valores raros
                config.setUserName(usuario.nombre == null ? "" : usuario.nombre);
                config.setUserSurname(usuario.apellidos == null ? "" : usuario.apellidos);
                config.setUserEmail(usuario.correoElectronico == null ? "" : usuario.correoElectronico);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si no hubo conexión es un fallo de red; el resto son fallos del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTPerfilActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTPerfilActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }

                // Aunque falle la red, si ya teníamos datos guardados los enseñamos
                mostrarDatosGuardados();
            }
        });
    }

    // Si la API no responde, tiramos de lo que guardamos en el último login.
    // Así la pantalla no se queda en blanco.
    private void mostrarDatosGuardados() {
        String nombre = config.getUserName();
        String apellidos = config.getUserSurname();
        String correo = config.getUserEmail();

        if (nombre == null || nombre.trim().isEmpty()) {
            // No hay nada guardado: dejamos el texto de "sin datos"
            tvAccountName.setText(R.string.profile_account_empty);
        } else {
            tvAccountName.setText((nombre + " " + apellidos).trim());
        }

        tvAccountEmail.setText(correo == null ? "" : correo);
    }

    // Abre el diálogo para editar los datos de la cuenta.
    // Usamos un AlertDialog con un diseño propio (dialog_editar_perfil).
    private void abrirEditarPerfil() {
        final int id = config.getUserId();

        if (id == 0) {
            // Sin id no se puede actualizar nada en el servidor
            Toast.makeText(this, R.string.perfil_sin_sesion, Toast.LENGTH_LONG).show();
            return;
        }

        // Inflamos el diseño nuevo del diálogo
        final View vista = getLayoutInflater().inflate(R.layout.dialog_editar_perfil, null);
        final AlertDialog dialogo = new AlertDialog.Builder(this).setView(vista).create();

        // Buscamos los tres campos y el botón de guardar dentro del diálogo
        final EditText etNombre = vista.findViewById(R.id.etNombre);
        final EditText etApellidos = vista.findViewById(R.id.etApellidos);
        final EditText etCorreo = vista.findViewById(R.id.etCorreo);
        final TextView btnGuardar = vista.findViewById(R.id.btnPerfilGuardar);

        // Rellenamos los campos con lo que ya tenemos guardado en la sesión
        etNombre.setText(config.getUserName());
        etApellidos.setText(config.getUserSurname());
        etCorreo.setText(config.getUserEmail());

        // Cancelar: solo cierra el diálogo
        vista.findViewById(R.id.btnPerfilCancelar).setOnClickListener(v -> dialogo.dismiss());

        // Guardar: primero valida y luego manda el PATCH
        btnGuardar.setOnClickListener(v ->
                guardarPerfil(id, dialogo, etNombre, etApellidos, etCorreo, btnGuardar));

        dialogo.show();
    }

    // Valida los campos y manda PATCH /api/usuarios/{id} con los tres datos.
    private void guardarPerfil(int id, final AlertDialog dialogo,
                               final EditText etNombre, final EditText etApellidos,
                               final EditText etCorreo, final TextView btnGuardar) {

        final String nombre = etNombre.getText().toString().trim();
        final String apellidos = etApellidos.getText().toString().trim();
        final String correo = etCorreo.getText().toString().trim();

        // Validaciones sencillas: nada de expresiones regulares complicadas
        boolean correcto = true;

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError(getString(R.string.perfil_error_nombre_vacio));
            correcto = false;
        }
        if (TextUtils.isEmpty(apellidos)) {
            etApellidos.setError(getString(R.string.perfil_error_apellidos_vacio));
            correcto = false;
        }
        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError(getString(R.string.perfil_error_correo_vacio));
            correcto = false;
        } else if (!correo.contains("@")) {
            etCorreo.setError(getString(R.string.perfil_error_correo_formato));
            correcto = false;
        }

        // Si algo está mal, no seguimos
        if (!correcto) {
            return;
        }

        // Mientras el servidor responde, el botón no se puede volver a pulsar
        btnGuardar.setEnabled(false);

        // Cuerpo del PATCH con los mismos nombres que espera el servidor
        CuerpoActualizarUsuario cuerpo = new CuerpoActualizarUsuario(nombre, apellidos, correo);

        api.patchAsync("/api/usuarios/" + id, cuerpo, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {

            @Override
            public void onSuccess(UsuarioApi usuario) {
                // Si el servidor devuelve el usuario, usamos sus datos;
                // si no, lo que el usuario acababa de escribir
                String nombreFinal = (usuario != null && usuario.nombre != null) ? usuario.nombre : nombre;
                String apellidosFinal = (usuario != null && usuario.apellidos != null) ? usuario.apellidos : apellidos;
                String correoFinal = (usuario != null && usuario.correoElectronico != null) ? usuario.correoElectronico : correo;

                // Refrescamos la tarjeta de la pantalla
                tvAccountName.setText((nombreFinal + " " + apellidosFinal).trim());
                tvAccountEmail.setText(correoFinal);

                // Y dejamos la sesión local al día
                config.setUserName(nombreFinal);
                config.setUserSurname(apellidosFinal);
                config.setUserEmail(correoFinal);

                // Cerramos el diálogo y avisamos
                dialogo.dismiss();
                Toast.makeText(PMTPerfilActivity.this, R.string.perfil_guardado, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Volvemos a activar el botón para poder reintentar
                btnGuardar.setEnabled(true);

                if (error.getStatusCode() == 409) {
                    // El servidor dice que ese correo ya está registrado
                    Toast.makeText(PMTPerfilActivity.this, R.string.perfil_error_correo_en_uso, Toast.LENGTH_LONG).show();
                } else if (error.getStatusCode() == 400) {
                    // El servidor ha rechazado los datos
                    Toast.makeText(PMTPerfilActivity.this, R.string.perfil_error_revisa_datos, Toast.LENGTH_LONG).show();
                } else if (error.isNetworkError()) {
                    Toast.makeText(PMTPerfilActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTPerfilActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    // Saca el diálogo de "¿seguro que quieres cerrar sesión?".
    // El diseño ya estaba hecho (dialog_pmt_cerrar_sesion), así que lo usamos tal cual.
    private void preguntarCerrarSesion() {
        Dialog dialogo = new Dialog(this);
        dialogo.setContentView(R.layout.dialog_pmt_cerrar_sesion);

        // Ojo: sin esto el diálogo sale muy estrecho y se cortan los botones.
        // Le decimos que ocupe el ancho de la pantalla y le quitamos el fondo,
        // que ya lo pone la tarjeta del layout.
        if (dialogo.getWindow() != null) {
            dialogo.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialogo.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Cancelar: solo cierra el diálogo y nos quedamos donde estamos
        dialogo.findViewById(R.id.btnCancel).setOnClickListener(v -> dialogo.dismiss());

        // Cerrar sesión: borramos lo que teníamos guardado y volvemos al login
        dialogo.findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            dialogo.dismiss();
            cerrarSesion();
        });

        dialogo.show();
    }

    // Borra la sesión y vuelve al login, para que "atrás" no nos devuelva aquí
    private void cerrarSesion() {
        ConfigApp config = new ConfigApp(this);
        config.setToken("");
        config.setRole("GUEST");
        config.setUserId(0);
        config.setUserName("");
        config.setUserSurname("");
        config.setUserEmail("");

        Intent login = new Intent(this, AuthLoginActivity.class);
        login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(login);
        finish();
    }

    // Cuerpo que se manda al servidor en el PATCH /api/usuarios/{id}.
    // Los nombres de los campos tienen que coincidir con el contrato.
    private static class CuerpoActualizarUsuario {
        String nombre;
        String apellidos;
        String correoElectronico;

        CuerpoActualizarUsuario(String nombre, String apellidos, String correoElectronico) {
            this.nombre = nombre;
            this.apellidos = apellidos;
            this.correoElectronico = correoElectronico;
        }
    }

    // Al cerrar la pantalla apagamos el hilo que usa el cliente HTTP
    @Override
    protected void onDestroy() {
        super.onDestroy();
        api.shutdown();
    }
}
