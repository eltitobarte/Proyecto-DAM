package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.ChatConversacionApi;
import dam.proyecto.gestionguarderia.services.responses.ChatConversacionesApi;
import dam.proyecto.gestionguarderia.services.responses.ConversacionApi;
import dam.proyecto.gestionguarderia.services.responses.MensajeApi;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

// Listado de conversaciones del chat del educador.
// Pide las conversaciones reales a la API y las pinta en las 6 tarjetas del XML.
public class PROChatListaMensajes extends AppCompatActivity {

    // Numero de tarjetas que tiene el XML
    private static final int MAX_TARJETAS = 6;

    private ImageView btnMenu, btnPerfil;
    private EditText etBuscarConversacion;
    private TextView btnFiltroTodas, btnFiltroFamilias, btnFiltroEducadores;

    private LinearLayout cardChat1, cardChat2, cardChat3, cardChat4, cardChat5, cardChat6;
    private TextView tvNombreChat1, tvNombreChat2, tvNombreChat3, tvNombreChat4, tvNombreChat5, tvNombreChat6;
    private TextView tvUltimoMensaje1, tvUltimoMensaje2, tvUltimoMensaje3, tvUltimoMensaje4, tvUltimoMensaje5, tvUltimoMensaje6;

    // Cliente para hablar con la API
    private ApiService api;

    // Id del usuario logueado (0 si no hay sesion)
    private int miId;

    // Arrays con las 6 tarjetas, para recorrerlas sin repetir codigo
    private final LinearLayout[] tarjetas = new LinearLayout[MAX_TARJETAS];
    private final TextView[] tvNombres = new TextView[MAX_TARJETAS];
    private final TextView[] tvUltimos = new TextView[MAX_TARJETAS];

    // Datos reales de cada tarjeta
    private final int[] interlocutorIds = new int[MAX_TARJETAS];
    private final String[] nombresChats = new String[MAX_TARJETAS];
    private final boolean[] esFamilia = new boolean[MAX_TARJETAS];
    private final boolean[] tieneConversacion = new boolean[MAX_TARJETAS];

    // 0 = Todas, 1 = Familias, 2 = Educadores
    private int filtroActivo = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_18_chat_lista_mensajes);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        etBuscarConversacion = findViewById(R.id.etBuscarConversacion);

        btnFiltroTodas = findViewById(R.id.btnFiltroTodas);
        btnFiltroFamilias = findViewById(R.id.btnFiltroFamilias);
        btnFiltroEducadores = findViewById(R.id.btnFiltroEducadores);

        cardChat1 = findViewById(R.id.cardChat1);
        cardChat2 = findViewById(R.id.cardChat2);
        cardChat3 = findViewById(R.id.cardChat3);
        cardChat4 = findViewById(R.id.cardChat4);
        cardChat5 = findViewById(R.id.cardChat5);
        cardChat6 = findViewById(R.id.cardChat6);

        tvNombreChat1 = findViewById(R.id.tvNombreChat1);
        tvNombreChat2 = findViewById(R.id.tvNombreChat2);
        tvNombreChat3 = findViewById(R.id.tvNombreChat3);
        tvNombreChat4 = findViewById(R.id.tvNombreChat4);
        tvNombreChat5 = findViewById(R.id.tvNombreChat5);
        tvNombreChat6 = findViewById(R.id.tvNombreChat6);

        tvUltimoMensaje1 = findViewById(R.id.tvUltimoMensaje1);
        tvUltimoMensaje2 = findViewById(R.id.tvUltimoMensaje2);
        tvUltimoMensaje3 = findViewById(R.id.tvUltimoMensaje3);
        tvUltimoMensaje4 = findViewById(R.id.tvUltimoMensaje4);
        tvUltimoMensaje5 = findViewById(R.id.tvUltimoMensaje5);
        tvUltimoMensaje6 = findViewById(R.id.tvUltimoMensaje6);

        // 2. Guardamos las vistas en arrays para recorrerlas comodamente
        tarjetas[0] = cardChat1;
        tarjetas[1] = cardChat2;
        tarjetas[2] = cardChat3;
        tarjetas[3] = cardChat4;
        tarjetas[4] = cardChat5;
        tarjetas[5] = cardChat6;

        tvNombres[0] = tvNombreChat1;
        tvNombres[1] = tvNombreChat2;
        tvNombres[2] = tvNombreChat3;
        tvNombres[3] = tvNombreChat4;
        tvNombres[4] = tvNombreChat5;
        tvNombres[5] = tvNombreChat6;

        tvUltimos[0] = tvUltimoMensaje1;
        tvUltimos[1] = tvUltimoMensaje2;
        tvUltimos[2] = tvUltimoMensaje3;
        tvUltimos[3] = tvUltimoMensaje4;
        tvUltimos[4] = tvUltimoMensaje5;
        tvUltimos[5] = tvUltimoMensaje6;

        // De momento todas las tarjetas empiezan vacias y ocultas
        for (int i = 0; i < MAX_TARJETAS; i++) {
            interlocutorIds[i] = 0;
            nombresChats[i] = "";
            esFamilia[i] = false;
            tieneConversacion[i] = false;
            tarjetas[i].setVisibility(View.GONE);
        }

        // 3. Cliente de la API y usuario logueado
        api = new ApiService();
        ConfigApp config = new ConfigApp(this);
        api.setToken(config.getToken());
        miId = config.getUserId();

        // 4. Barra superior: Menu (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROChatListaMensajes.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROChatListaMensajes.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 5. Filtros por categoria
        btnFiltroTodas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activarFiltro(0, btnFiltroTodas);
            }
        });

        btnFiltroFamilias.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activarFiltro(1, btnFiltroFamilias);
            }
        });

        btnFiltroEducadores.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activarFiltro(2, btnFiltroEducadores);
            }
        });

        // 6. Buscador en tiempo real
        etBuscarConversacion.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                aplicarFiltrosYBusqueda();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 7. Clic en cada conversacion -> Abre la ventana de chat
        for (int i = 0; i < MAX_TARJETAS; i++) {
            configurarClicChat(i);
        }
    }

    /**
     * Cada vez que volvemos a la pantalla (por ejemplo al salir del perfil)
     * volvemos a pedir las conversaciones para tener los datos frescos.
     */
    @Override
    protected void onResume() {
        super.onResume();
        cargarConversaciones();
    }

    /**
     * Pide a la API las conversaciones del usuario logueado.
     */
    private void cargarConversaciones() {
        if (miId == 0) {
            Toast.makeText(this, R.string.chat_sin_sesion, Toast.LENGTH_LONG).show();
            return;
        }

        String ruta = "/api/chat/" + miId + "/conversaciones";

        api.getAsync(ruta, ChatConversacionesApi.class, new ApiService.Callback<ChatConversacionesApi>() {
            @Override
            public void onSuccess(ChatConversacionesApi datos) {
                pintarConversaciones(datos);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    /**
     * Rellena las tarjetas con las conversaciones recibidas (hasta 6).
     */
    private void pintarConversaciones(ChatConversacionesApi datos) {
        int colocadas = 0;
        List<ConversacionApi> lista = (datos == null) ? null : datos.conversaciones;

        if (lista != null) {
            for (int i = 0; i < lista.size() && colocadas < MAX_TARJETAS; i++) {
                ConversacionApi conversacion = lista.get(i);

                // Si el interlocutor viene null no podemos pintar la tarjeta
                if (conversacion == null || conversacion.interlocutor == null) {
                    continue;
                }

                UsuarioApi interlocutor = conversacion.interlocutor;

                interlocutorIds[colocadas] = interlocutor.id;
                nombresChats[colocadas] = nombreCompleto(interlocutor.nombre, interlocutor.apellidos);
                esFamilia[colocadas] = tieneRol(interlocutor, "ROLE_TUTOR_LEGAL");
                tieneConversacion[colocadas] = true;

                tvNombres[colocadas].setText(nombresChats[colocadas]);

                // El ultimo mensaje puede venir null si todavia no hay mensajes
                String ultimo = getString(R.string.chat_sin_mensajes);
                if (conversacion.ultimoMensaje != null && conversacion.ultimoMensaje.mensaje != null) {
                    ultimo = conversacion.ultimoMensaje.mensaje;
                }
                tvUltimos[colocadas].setText(ultimo);
                tvUltimos[colocadas].setTextColor(Color.parseColor("#9E9E9E"));

                colocadas++;
            }
        }

        // Las tarjetas sobrantes se quedan ocultas y vacias
        for (int i = colocadas; i < MAX_TARJETAS; i++) {
            interlocutorIds[i] = 0;
            nombresChats[i] = "";
            esFamilia[i] = false;
            tieneConversacion[i] = false;
            tvNombres[i].setText("");
            tvUltimos[i].setText("");
        }

        aplicarFiltrosYBusqueda();
    }

    /**
     * Junta nombre y apellidos sin dejar espacios de mas.
     */
    private String nombreCompleto(String nombre, String apellidos) {
        String texto = (nombre == null ? "" : nombre) + " " + (apellidos == null ? "" : apellidos);
        return texto.trim();
    }

    /**
     * Comprueba si un usuario tiene un rol concreto.
     */
    private boolean tieneRol(UsuarioApi usuario, String rol) {
        if (usuario == null || usuario.roles == null) {
            return false;
        }
        for (String suyo : usuario.roles) {
            if (suyo != null && suyo.equalsIgnoreCase(rol)) {
                return true;
            }
        }
        return false;
    }

    private void activarFiltro(int nuevoFiltro, TextView botonActivo) {
        filtroActivo = nuevoFiltro;

        resetearBotonFiltro(btnFiltroTodas);
        resetearBotonFiltro(btnFiltroFamilias);
        resetearBotonFiltro(btnFiltroEducadores);

        botonActivo.setBackgroundColor(Color.parseColor("#6C4AB6"));
        botonActivo.setTextColor(Color.WHITE);
        botonActivo.setTypeface(null, Typeface.BOLD);

        aplicarFiltrosYBusqueda();
    }

    private void resetearBotonFiltro(TextView tv) {
        tv.setBackgroundColor(Color.WHITE);
        tv.setTextColor(Color.BLACK);
        tv.setTypeface(null, Typeface.NORMAL);
    }

    /**
     * Aplica el filtro de categoria y el texto del buscador a las tarjetas.
     */
    private void aplicarFiltrosYBusqueda() {
        String consulta = etBuscarConversacion.getText().toString().toLowerCase().trim();

        for (int i = 0; i < MAX_TARJETAS; i++) {
            boolean cumpleCategoria = (filtroActivo == 0)
                    || (filtroActivo == 1 && esFamilia[i])
                    || (filtroActivo == 2 && !esFamilia[i]);

            boolean cumpleBusqueda = consulta.isEmpty()
                    || nombresChats[i].toLowerCase().contains(consulta);

            boolean mostrar = tieneConversacion[i] && cumpleCategoria && cumpleBusqueda;
            tarjetas[i].setVisibility(mostrar ? View.VISIBLE : View.GONE);
        }
    }

    private void configurarClicChat(final int indice) {
        tarjetas[indice].setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConversacionDialogo(indice);
            }
        });
    }

    /**
     * Abre el dialogo de chat y carga el historial real de la conversacion.
     */
    private void abrirConversacionDialogo(final int indice) {
        if (miId == 0) {
            Toast.makeText(this, R.string.chat_sin_sesion, Toast.LENGTH_LONG).show();
            return;
        }

        final int interlocutorId = interlocutorIds[indice];
        if (interlocutorId == 0) {
            return;
        }

        final String destinatario = nombresChats[indice];

        LinearLayout layoutDialogo = new LinearLayout(this);
        layoutDialogo.setOrientation(LinearLayout.VERTICAL);
        layoutDialogo.setPadding(48, 24, 48, 12);

        final TextView tvHistorial = new TextView(this);
        tvHistorial.setText("Cargando mensajes...");
        tvHistorial.setTextColor(Color.DKGRAY);
        layoutDialogo.addView(tvHistorial);

        final EditText etNuevoMensaje = new EditText(this);
        etNuevoMensaje.setHint("Escribe tu respuesta...");
        layoutDialogo.addView(etNuevoMensaje);

        final AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle("Chat · " + destinatario)
                .setView(layoutDialogo)
                .setPositiveButton("Enviar", null)
                .setNegativeButton("Cerrar", null)
                .create();

        dialogo.show();

        // El boton Enviar se configura a mano para que el dialogo no se cierre solo
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String texto = etNuevoMensaje.getText().toString().trim();
                if (texto.isEmpty()) {
                    Toast.makeText(PROChatListaMensajes.this, "Escribe un mensaje primero", Toast.LENGTH_SHORT).show();
                    return;
                }
                etNuevoMensaje.setText("");
                enviarMensaje(indice, interlocutorId, texto, tvHistorial);
            }
        });

        cargarHistorial(interlocutorId, destinatario, tvHistorial);
    }

    /**
     * Pide el historial de la conversacion y lo pinta en el dialogo.
     */
    private void cargarHistorial(final int interlocutorId, final String destinatario, final TextView tvHistorial) {
        String ruta = "/api/chat/" + miId + "/conversacion/" + interlocutorId;

        api.getAsync(ruta, ChatConversacionApi.class, new ApiService.Callback<ChatConversacionApi>() {
            @Override
            public void onSuccess(ChatConversacionApi datos) {
                tvHistorial.setText(textoHistorial(datos, destinatario));
            }

            @Override
            public void onError(ApiService.ApiException error) {
                tvHistorial.setText("No se pudo cargar el historial.");
                mostrarError(error);
            }
        });
    }

    /**
     * Convierte los mensajes de la API en un texto para el dialogo.
     */
    private String textoHistorial(ChatConversacionApi datos, String destinatario) {
        if (datos == null || datos.mensajes == null || datos.mensajes.isEmpty()) {
            return "Todavia no hay mensajes con " + destinatario + ".";
        }

        StringBuilder texto = new StringBuilder();
        for (MensajeApi mensaje : datos.mensajes) {
            if (mensaje == null) {
                continue;
            }
            String autor = (mensaje.remitente == miId) ? "Tu" : destinatario;
            texto.append(autor).append(": ").append(mensaje.mensaje).append("\n");
        }
        return texto.toString().trim();
    }

    /**
     * Envia un mensaje a la API y, si va bien, actualiza el historial y la tarjeta.
     */
    private void enviarMensaje(final int indice, int interlocutorId, final String texto, final TextView tvHistorial) {
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("remitente", miId);
        cuerpo.put("destinatario", interlocutorId);
        cuerpo.put("mensaje", texto);

        api.postAsync("/api/chat", cuerpo, MensajeApi.class, new ApiService.Callback<MensajeApi>() {
            @Override
            public void onSuccess(MensajeApi mensaje) {
                Toast.makeText(PROChatListaMensajes.this, "Mensaje enviado", Toast.LENGTH_SHORT).show();

                // Actualizamos la tarjeta con lo que acabamos de enviar
                tvUltimos[indice].setText("Tu: " + texto);
                tvUltimos[indice].setTextColor(Color.parseColor("#6C4AB6"));

                // Y recargamos el historial del dialogo
                cargarHistorial(interlocutorIds[indice], nombresChats[indice], tvHistorial);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    /**
     * Muestra el error adecuado segun sea de red o del servidor.
     */
    private void mostrarError(ApiService.ApiException error) {
        if (error.isNetworkError()) {
            Toast.makeText(this, R.string.error_conexion, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, R.string.error_generico, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP
        if (api != null) {
            api.shutdown();
        }
    }
}
