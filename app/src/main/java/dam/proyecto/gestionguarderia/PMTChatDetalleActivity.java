package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.ChatConversacionApi;
import dam.proyecto.gestionguarderia.services.responses.MensajeApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaMensaje;

/**
 * Conversación del chat con un profesor.
 *
 * Al abrir la pantalla pedimos a la API los mensajes de esta conversación
 * y los pintamos como burbujas. Al escribir uno nuevo se manda al servidor
 * y, cuando contesta, se añade abajo.
 * Las fotos siguen siendo solo decorativas por ahora.
 */
public class PMTChatDetalleActivity extends AppCompatActivity {

    // Cliente para hablar con la API
    private ApiService api;

    // Id del usuario logueado y de la otra persona
    private int miId;
    private int interlocutorId;

    // Widgets de la pantalla
    private LinearLayout listaMensajes;
    private ScrollView scrollMensajes;
    private EditText etMessage;
    private View btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Leemos lo que nos manda la pantalla de la lista
        interlocutorId = getIntent().getIntExtra("interlocutorId", 0);

        // Sin interlocutor no hay conversación que abrir
        if (interlocutorId == 0) {
            Toast.makeText(this, R.string.chat_interlocutor_invalido, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_04_chat_detalle);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listaMensajes = findViewById(R.id.listaMensajes);
        scrollMensajes = findViewById(R.id.scrollMensajes);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);

        // Preparamos el cliente de la API y averiguamos quién está logueado
        api = new ApiService();
        miId = new ConfigApp(this).getUserId();

        btnSend.setOnClickListener(v -> enviarMensaje());

        // Este botón todavía no hace nada
        findViewById(R.id.btnImage).setOnClickListener(v -> avisoProximamente());

        // Barra superior: la flecha vuelve atrás y el muñeco va al perfil
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));

        // Cargamos los mensajes y marcamos la conversación como leída
        cargarMensajes();
        marcarLeidos();
    }

    /**
     * Pide a la API los últimos mensajes de esta conversación y los pinta.
     */
    private void cargarMensajes() {
        if (miId == 0) {
            Toast.makeText(this, R.string.chat_sin_sesion, Toast.LENGTH_LONG).show();
            return;
        }

        String ruta = "/api/chat/" + miId + "/conversacion/" + interlocutorId + "?limite=50";

        api.getAsync(ruta, ChatConversacionApi.class, new ApiService.Callback<ChatConversacionApi>() {
            @Override
            public void onSuccess(ChatConversacionApi datos) {
                if (isFinishing()) {
                    return;
                }

                // Vaciamos lo que hubiera (incluidas las burbujas de ejemplo)
                listaMensajes.removeAllViews();

                if (datos != null && datos.mensajes != null) {
                    // La API los manda del más antiguo al más nuevo, así que
                    // los añadimos en ese mismo orden
                    for (MensajeApi mensaje : datos.mensajes) {
                        pintarMensaje(mensaje.remitente, mensaje.mensaje);
                    }
                }

                bajarScroll();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                if (isFinishing()) {
                    return;
                }
                avisarError(error);
            }
        });
    }

    /**
     * Marca como leídos los mensajes de esta conversación.
     * No nos importa la respuesta, solo que la llamada se haga.
     */
    private void marcarLeidos() {
        if (miId == 0) {
            return;
        }

        String ruta = "/api/chat/" + miId + "/conversacion/" + interlocutorId + "/leidos";

        api.postAsync(ruta, null, RespuestaMensaje.class, new ApiService.Callback<RespuestaMensaje>() {
            @Override
            public void onSuccess(RespuestaMensaje datos) {
                // No hacemos nada: solo queríamos marcarlos como leídos
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Tampoco hacemos nada: no es grave que falle
            }
        });
    }

    /**
     * Coge lo que hay escrito, lo manda a la API y, si va bien,
     * añade la burbuja al final.
     */
    private void enviarMensaje() {
        String texto = etMessage.getText().toString().trim();

        if (texto.isEmpty()) {
            Toast.makeText(this, R.string.chat_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        if (miId == 0) {
            Toast.makeText(this, R.string.chat_sin_sesion, Toast.LENGTH_LONG).show();
            return;
        }

        // Mientras se manda, el botón no se puede volver a tocar
        btnSend.setEnabled(false);

        // Cuerpo de la petición: quién lo manda, para quién y el texto
        NuevoMensaje cuerpo = new NuevoMensaje(miId, interlocutorId, texto);

        api.postAsync("/api/chat", cuerpo, MensajeApi.class, new ApiService.Callback<MensajeApi>() {
            @Override
            public void onSuccess(MensajeApi datos) {
                if (isFinishing()) {
                    return;
                }

                // El servidor nos devuelve el mensaje ya guardado
                String textoGuardado = (datos != null && datos.mensaje != null) ? datos.mensaje : texto;
                pintarMensaje(miId, textoGuardado);

                // Limpiamos el campo y bajamos hasta el último mensaje
                etMessage.setText("");
                bajarScroll();

                btnSend.setEnabled(true);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                if (isFinishing()) {
                    return;
                }

                // Si falla, dejamos el texto escrito para poder reintentar
                avisarError(error);
                btnSend.setEnabled(true);
            }
        });
    }

    /**
     * Añade una burbuja a la lista de mensajes.
     * Si el mensaje lo he mandado yo, va a la derecha; si no, a la izquierda.
     *
     * @param remitente id del usuario que escribió el mensaje
     * @param texto     lo que dice el mensaje
     */
    private void pintarMensaje(int remitente, String texto) {
        int layout = (remitente == miId) ? R.layout.burbuja_enviada : R.layout.burbuja_recibida;

        TextView burbuja = (TextView) getLayoutInflater().inflate(layout, listaMensajes, false);
        burbuja.setText(texto);
        listaMensajes.addView(burbuja);
    }

    /**
     * Baja el scroll hasta el último mensaje.
     * Se hace con post porque hay que esperar a que Android coloque las vistas nuevas.
     */
    private void bajarScroll() {
        scrollMensajes.post(() -> scrollMensajes.fullScroll(View.FOCUS_DOWN));
    }

    /**
     * Muestra el aviso de error que corresponda.
     */
    private void avisarError(ApiService.ApiException error) {
        if (error.isNetworkError()) {
            Toast.makeText(this, R.string.error_conexion, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, R.string.error_generico, Toast.LENGTH_LONG).show();
        }
    }

    private void avisoProximamente() {
        Toast.makeText(this, R.string.comun_proximamente, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP para no dejar trabajo colgando
        if (api != null) {
            api.shutdown();
        }
    }

    /**
     * Cuerpo que se manda a POST /api/chat.
     * Es una clase pequeña solo para que Gson lo convierta a JSON.
     */
    public static class NuevoMensaje {

        public int remitente;
        public int destinatario;
        public String mensaje;

        public NuevoMensaje(int remitente, int destinatario, String mensaje) {
            this.remitente = remitente;
            this.destinatario = destinatario;
            this.mensaje = mensaje;
        }
    }
}
