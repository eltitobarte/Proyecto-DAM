package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.ChatConversacionesApi;
import dam.proyecto.gestionguarderia.services.responses.ConversacionApi;

// Listado de conversaciones del chat.
// Al abrir la pantalla pedimos a la API las conversaciones del usuario
// logueado y las pintamos con el adaptador.
public class PMTChatListaActivity extends AppCompatActivity {

    // Cliente para hablar con la API
    private ApiService api;

    // Id del usuario que ha iniciado sesión (0 si no hay nadie)
    private int miId;

    // Lista que pinta el RecyclerView
    private List<Conversacion> conversaciones = new ArrayList<>();

    private ChatsAdapter adaptador;

    // Para no repetir el aviso de "no hay conversaciones" cada vez que se vuelve
    private boolean avisadoVacio = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_03_chat_lista);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));

        // Preparamos el cliente de la API y averiguamos quién está logueado
        api = new ApiService();
        miId = new ConfigApp(this).getUserId();

        // El RecyclerView se queda vacío hasta que llegue la respuesta
        RecyclerView lista = findViewById(R.id.listaChats);
        lista.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new ChatsAdapter(conversaciones, conversacion -> abrirConversacion(conversacion));
        lista.setAdapter(adaptador);

    }

    /**
     * Cada vez que volvemos a esta pantalla (por ejemplo, al salir del detalle)
     * volvemos a pedir la lista, para refrescar el puntito de "sin leer".
     */
    @Override
    protected void onResume() {
        super.onResume();
        cargarConversaciones();
    }

    /**
     * Pide a la API la lista de conversaciones del usuario logueado.
     * Si no hay usuario en la sesión, avisamos y no llamamos.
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
                // Empezamos de cero por si ya había algo pintado
                conversaciones.clear();

                if (datos != null && datos.conversaciones != null) {
                    for (ConversacionApi conversacionApi : datos.conversaciones) {
                        conversaciones.add(convertir(conversacionApi));
                    }
                }

                // Avisamos al adaptador de que la lista ha cambiado
                adaptador.notifyDataSetChanged();

                // Si no hay ninguna conversación, lo decimos con un Toast
                if (conversaciones.isEmpty() && !avisadoVacio) {
                    avisadoVacio = true;
                    Toast.makeText(PMTChatListaActivity.this, R.string.chat_lista_vacia, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Distinguimos entre fallo de red y error del servidor
                if (error.isNetworkError()) {
                    Toast.makeText(PMTChatListaActivity.this, R.string.error_conexion, Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(PMTChatListaActivity.this, R.string.error_generico, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Pasa una conversación de la API a la clase sencilla que usa la lista.
     *
     * @param conversacionApi conversación tal como viene del servidor
     * @return la misma conversación preparada para pintar
     */
    private Conversacion convertir(ConversacionApi conversacionApi) {
        // La API puede mandar null en el interlocutor o en el último mensaje,
        // así que lo comprobamos antes de leer nada
        int interlocutorId = 0;
        String nombre = "";

        if (conversacionApi.interlocutor != null) {
            interlocutorId = conversacionApi.interlocutor.id;
            nombre = nombreCompleto(conversacionApi.interlocutor.nombre, conversacionApi.interlocutor.apellidos);
        }

        String ultimoMensaje = getString(R.string.chat_sin_mensajes);
        if (conversacionApi.ultimoMensaje != null && conversacionApi.ultimoMensaje.mensaje != null) {
            ultimoMensaje = conversacionApi.ultimoMensaje.mensaje;
        }

        return new Conversacion(interlocutorId, nombre, ultimoMensaje, conversacionApi.noLeidos);
    }

    /**
     * Junta el nombre y los apellidos sin dejar espacios de más.
     */
    private String nombreCompleto(String nombre, String apellidos) {
        String texto = (nombre == null ? "" : nombre) + " " + (apellidos == null ? "" : apellidos);
        return texto.trim();
    }

    /**
     * Abre el detalle de la conversación que se ha tocado.
     * Le pasamos el id y el nombre del interlocutor.
     */
    private void abrirConversacion(Conversacion conversacion) {
        Intent intent = new Intent(this, PMTChatDetalleActivity.class);
        intent.putExtra("interlocutorId", conversacion.interlocutorId);
        intent.putExtra("interlocutorNombre", conversacion.nombre);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP para no dejar trabajo colgando
        if (api != null) {
            api.shutdown();
        }
    }
}
