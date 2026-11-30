package dam.proyecto.gestionguarderia;
import android.content.DialogInterface;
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

public class PROChatListaMensajes extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private EditText etBuscarConversacion;
    private TextView btnFiltroTodas, btnFiltroFamilias, btnFiltroEducadores;

    private LinearLayout cardChat1, cardChat2, cardChat3, cardChat4, cardChat5, cardChat6;
    private TextView tvUltimoMensaje1, tvUltimoMensaje2, tvUltimoMensaje3, tvUltimoMensaje4, tvUltimoMensaje5, tvUltimoMensaje6;

    // 0 = Todas, 1 = Familias, 2 = Educadores
    private int filtroActivo = 0;

    private final String[] nombresChats = {
            "Ana García (Lucas)",
            "Carlos López (María)",
            "Equipo Educador",
            "Laura Fernández (Hugo)",
            "Pedro Martínez (Sofía)",
            "Dirección"
    };
    private final boolean[] esFamilia = {true, true, false, true, true, false};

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

        tvUltimoMensaje1 = findViewById(R.id.tvUltimoMensaje1);
        tvUltimoMensaje2 = findViewById(R.id.tvUltimoMensaje2);
        tvUltimoMensaje3 = findViewById(R.id.tvUltimoMensaje3);
        tvUltimoMensaje4 = findViewById(R.id.tvUltimoMensaje4);
        tvUltimoMensaje5 = findViewById(R.id.tvUltimoMensaje5);
        tvUltimoMensaje6 = findViewById(R.id.tvUltimoMensaje6);

        // 2. Barra superior: Menú (Dashboard) y Perfil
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

        // 3. Filtros por categoría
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

        // 4. Buscador en tiempo real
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

        // 5. Clic en cada conversación -> Abre ventana de chat interactiva
        configurarClicChat(cardChat1, 0, tvUltimoMensaje1);
        configurarClicChat(cardChat2, 1, tvUltimoMensaje2);
        configurarClicChat(cardChat3, 2, tvUltimoMensaje3);
        configurarClicChat(cardChat4, 3, tvUltimoMensaje4);
        configurarClicChat(cardChat5, 4, tvUltimoMensaje5);
        configurarClicChat(cardChat6, 5, tvUltimoMensaje6);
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

    private void aplicarFiltrosYBusqueda() {
        String consulta = etBuscarConversacion.getText().toString().toLowerCase().trim();
        LinearLayout[] tarjetas = {cardChat1, cardChat2, cardChat3, cardChat4, cardChat5, cardChat6};

        for (int i = 0; i < tarjetas.length; i++) {
            boolean cumpleCategoria = (filtroActivo == 0)
                    || (filtroActivo == 1 && esFamilia[i])
                    || (filtroActivo == 2 && !esFamilia[i]);

            boolean cumpleBusqueda = consulta.isEmpty()
                    || nombresChats[i].toLowerCase().contains(consulta);

            tarjetas[i].setVisibility(cumpleCategoria && cumpleBusqueda ? View.VISIBLE : View.GONE);
        }
    }

    private void configurarClicChat(LinearLayout tarjeta, final int indice, final TextView tvUltimoMensaje) {
        tarjeta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirConversacionDialogo(nombresChats[indice], tvUltimoMensaje);
            }
        });
    }

    private void abrirConversacionDialogo(final String destinatario, final TextView tvUltimoMensaje) {
        LinearLayout layoutDialogo = new LinearLayout(this);
        layoutDialogo.setOrientation(LinearLayout.VERTICAL);
        layoutDialogo.setPadding(48, 24, 48, 12);

        TextView tvHistorial = new TextView(this);
        tvHistorial.setText(destinatario + ":\n" + tvUltimoMensaje.getText().toString() + "\n");
        tvHistorial.setTextColor(Color.DKGRAY);
        layoutDialogo.addView(tvHistorial);

        final EditText etNuevoMensaje = new EditText(this);
        etNuevoMensaje.setHint("Escribe tu respuesta...");
        layoutDialogo.addView(etNuevoMensaje);

        new AlertDialog.Builder(this)
                .setTitle("Chat · " + destinatario)
                .setView(layoutDialogo)
                .setPositiveButton("Enviar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String texto = etNuevoMensaje.getText().toString().trim();
                        if (!texto.isEmpty()) {
                            tvUltimoMensaje.setText("Tú: " + texto);
                            tvUltimoMensaje.setTextColor(Color.parseColor("#6C4AB6"));
                            Toast.makeText(PROChatListaMensajes.this, "Mensaje enviado", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }
}