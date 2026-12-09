package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.EventoApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaEventos;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

/**
 * Listado de avisos del educador.
 *
 * <p>La pantalla hace tres pasos: pide el usuario logueado para saber su aula,
 * pide los eventos de tipo "aviso" de esa aula y reparte los tres primeros en
 * las tres tarjetas. Las tarjetas que sobran se ocultan.</p>
 */
public class PROAvisoListaAviso extends AppCompatActivity {

    // Cliente HTTP y sesion guardada
    private ApiService api;
    private ConfigApp config;

    private ImageView btnMenu, btnPerfil;
    private Button btnNuevoAviso;
    private TextView tvContadorAvisos;

    // Las tres tarjetas con su titulo, su descripcion y su papelera
    private LinearLayout cardAviso1, cardAviso2, cardAviso3;
    private TextView tvTituloAviso1, tvTituloAviso2, tvTituloAviso3;
    private TextView tvDescAviso1, tvDescAviso2, tvDescAviso3;
    private TextView btnBorrarAviso1, btnBorrarAviso2, btnBorrarAviso3;

    // Los mismos datos en arrays: asi recorremos las tres tarjetas con un bucle
    private LinearLayout[] tarjetas;
    private TextView[] titulos;
    private TextView[] descripciones;
    private TextView[] papeleras;

    // Id real de cada aviso en la API (0 = esa tarjeta no tiene aviso)
    private int[] idsAviso = new int[3];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_06_aviso_lista_aviso);

        // Preparamos el cliente de la API y la sesion
        api = new ApiService();
        config = new ConfigApp(this);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnNuevoAviso = findViewById(R.id.btnNuevoAviso);
        tvContadorAvisos = findViewById(R.id.tvContadorAvisos);

        cardAviso1 = findViewById(R.id.cardAviso1);
        cardAviso2 = findViewById(R.id.cardAviso2);
        cardAviso3 = findViewById(R.id.cardAviso3);

        tvTituloAviso1 = findViewById(R.id.tvTituloAviso1);
        tvTituloAviso2 = findViewById(R.id.tvTituloAviso2);
        tvTituloAviso3 = findViewById(R.id.tvTituloAviso3);

        tvDescAviso1 = findViewById(R.id.tvDescAviso1);
        tvDescAviso2 = findViewById(R.id.tvDescAviso2);
        tvDescAviso3 = findViewById(R.id.tvDescAviso3);

        btnBorrarAviso1 = findViewById(R.id.btnBorrarAviso1);
        btnBorrarAviso2 = findViewById(R.id.btnBorrarAviso2);
        btnBorrarAviso3 = findViewById(R.id.btnBorrarAviso3);

        tarjetas = new LinearLayout[]{cardAviso1, cardAviso2, cardAviso3};
        titulos = new TextView[]{tvTituloAviso1, tvTituloAviso2, tvTituloAviso3};
        descripciones = new TextView[]{tvDescAviso1, tvDescAviso2, tvDescAviso3};
        papeleras = new TextView[]{btnBorrarAviso1, btnBorrarAviso2, btnBorrarAviso3};

        // 2. Barra superior: Menu (Dashboard) y Perfil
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

        // 3. Cada papelera abre la pantalla de borrado con SU aviso
        for (int i = 0; i < papeleras.length; i++) {
            final int posicion = i;
            papeleras[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    abrirConfirmacionBorrar(posicion);
                }
            });
        }

        // 4. Boton flotante + Nuevo Aviso
        btnNuevoAviso.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROAvisoListaAviso.this, PROAvisoCrearAviso.class);
                startActivity(intent);
            }
        });
    }

    /**
     * Cada vez que volvemos a esta pantalla pedimos los avisos otra vez.
     * Asi, si acabamos de crear o borrar uno, se ve al momento.
     */
    @Override
    protected void onResume() {
        super.onResume();
        cargarAvisos();
    }

    // ------------------------------------------------------------------
    // Llamadas a la API
    // ------------------------------------------------------------------

    // Paso 1: el usuario logueado (de ahi sacamos su aula)
    private void cargarAvisos() {
        int usuarioId = config.getUserId();

        if (usuarioId == 0) {
            // Sin sesion no hay nada que pedir
            ocultarTarjetas();
            Toast.makeText(this, "No hay sesión iniciada", Toast.LENGTH_LONG).show();
            return;
        }

        api.getAsync("/api/usuarios/" + usuarioId, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {

            @Override
            public void onSuccess(UsuarioApi usuario) {
                if (usuario == null || usuario.aula == null || usuario.aula.id == 0) {
                    ocultarTarjetas();
                    Toast.makeText(PROAvisoListaAviso.this,
                            "Tu usuario no tiene un aula asignada", Toast.LENGTH_LONG).show();
                    return;
                }

                cargarEventosAula(usuario.aula.id);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    // Paso 2: los eventos de tipo aviso de esa aula
    private void cargarEventosAula(int aulaId) {
        String ruta = "/api/eventos?tipo=aviso&aula=" + aulaId;

        api.getAsync(ruta, RespuestaEventos.class, new ApiService.Callback<RespuestaEventos>() {

            @Override
            public void onSuccess(RespuestaEventos datos) {
                List<EventoApi> eventos = (datos == null) ? null : datos.eventos;
                pintarAvisos(eventos);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    // ------------------------------------------------------------------
    // Pintado
    // ------------------------------------------------------------------

    // Pinta como mucho tres avisos; el resto no cabe en la pantalla
    private void pintarAvisos(List<EventoApi> eventos) {
        ocultarTarjetas();

        int total = (eventos == null) ? 0 : eventos.size();
        int cuantos = Math.min(3, total);

        for (int i = 0; i < cuantos; i++) {
            EventoApi aviso = eventos.get(i);
            if (aviso == null) {
                continue;
            }

            // Guardamos el id para poder borrarlo despues
            idsAviso[i] = aviso.id;

            // Titulo limpio (la API no trae iconos)
            titulos[i].setText(aviso.titulo == null ? "" : aviso.titulo);

            // Descripcion sin el prefijo de nivel que ponemos al publicar
            String texto = descripcionLimpia(aviso.descripcion);
            if (texto.isEmpty()) {
                descripciones[i].setVisibility(View.GONE);
            } else {
                descripciones[i].setText(texto);
                descripciones[i].setVisibility(View.VISIBLE);
            }

            // Sacamos la tarjeta
            tarjetas[i].setVisibility(View.VISIBLE);
        }

        // Contador de avisos publicados
        if (total == 1) {
            tvContadorAvisos.setText("1 publicado");
        } else {
            tvContadorAvisos.setText(total + " publicados");
        }

        if (total == 0) {
            Toast.makeText(this, "Todavía no hay avisos publicados", Toast.LENGTH_LONG).show();
        }
    }

    // Esconde las tres tarjetas y olvida sus ids
    private void ocultarTarjetas() {
        for (int i = 0; i < tarjetas.length; i++) {
            tarjetas[i].setVisibility(View.GONE);
            idsAviso[i] = 0;
        }
    }

    /**
     * Al publicar metemos el nivel dentro de la descripcion ("[Nivel rojo] ...").
     * Aqui lo quitamos para que la tarjeta se lea limpia.
     */
    private String descripcionLimpia(String descripcion) {
        if (descripcion == null) {
            return "";
        }

        String limpia = descripcion;
        if (limpia.startsWith("[Nivel ")) {
            int cierre = limpia.indexOf("] ");
            if (cierre != -1) {
                limpia = limpia.substring(cierre + 2);
            }
        }
        return limpia.trim();
    }

    // ------------------------------------------------------------------

    // Abre la pantalla de eliminar con el aviso de esa posicion
    private void abrirConfirmacionBorrar(int posicion) {
        int id = idsAviso[posicion];

        // Una tarjeta oculta no tiene aviso: no hacemos nada
        if (id == 0) {
            return;
        }

        Intent intent = new Intent(this, PROAvisoEliminarAviso.class);
        intent.putExtra("TITULO_AVISO", titulos[posicion].getText().toString());
        intent.putExtra("AVISO_ID", id);
        startActivity(intent);
    }

    private void mostrarError(ApiService.ApiException error) {
        int mensaje = error.isNetworkError() ? R.string.error_conexion : R.string.error_generico;
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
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
