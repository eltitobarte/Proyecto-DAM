package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.EventoApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaEventos;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

/**
 * Calendario del educador.
 *
 * Pide el aula del profesor y los eventos de ese mes a la API. Al tocar uno de
 * los dias resaltados (15, 21 o 24) se pintan los eventos reales de ese dia.
 */
public class PROCalendarioVistaCalendario extends AppCompatActivity {

    // Cliente HTTP y preferencias guardadas (sesion)
    private ApiService api;
    private ConfigApp config;

    private ImageView btnMenu, btnPerfil;
    private TextView tvDia15, tvDia21, tvDia24;
    private TextView tvTituloEventosDia, tvNombreEvento1, tvNombreEvento2;
    private Button btnAnadirEvento;

    // Aula del profesor. 0 significa que todavia no la hemos pedido
    private int aulaId = 0;

    // Eventos del mes que nos ha devuelto la API
    private List<EventoApi> eventos = new ArrayList<>();

    // Id de los eventos que se estan viendo, para poder borrarlos
    private int idEvento1 = 0;
    private int idEvento2 = 0;

    private String diaSeleccionado = "15";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_11_calendario_vista_calendario);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        tvDia15 = findViewById(R.id.tvDia15);
        tvDia21 = findViewById(R.id.tvDia21);
        tvDia24 = findViewById(R.id.tvDia24);

        tvTituloEventosDia = findViewById(R.id.tvTituloEventosDia);
        tvNombreEvento1 = findViewById(R.id.tvNombreEvento1);
        tvNombreEvento2 = findViewById(R.id.tvNombreEvento2);

        btnAnadirEvento = findViewById(R.id.btnAnadirEvento);

        // 2. Preparamos el cliente de la API y la configuracion
        api = new ApiService();
        config = new ConfigApp(this);

        // 3. Barra superior: Menu (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 4. Seleccion de dias resaltados del calendario
        tvDia15.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diaSeleccionado = "15";
                mostrarEventosDelDia();
            }
        });

        tvDia21.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diaSeleccionado = "21";
                mostrarEventosDelDia();
            }
        });

        tvDia24.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                diaSeleccionado = "24";
                mostrarEventosDelDia();
            }
        });

        // 5. Al pulsar sobre un evento se abre la pantalla de eliminar
        tvNombreEvento1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirEliminar(idEvento1, tvNombreEvento1.getText().toString());
            }
        });

        tvNombreEvento2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                abrirEliminar(idEvento2, tvNombreEvento2.getText().toString());
            }
        });

        // 6. Boton + Anadir evento -> formulario de creacion
        btnAnadirEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROCalendarioCrearActividad.class);
                intent.putExtra("DIA_EVENTO", diaSeleccionado);
                startActivity(intent);
            }
        });
    }

    /**
     * Cada vez que la pantalla vuelve a primer plano recargamos los eventos.
     * Asi, al guardar o borrar una actividad, el calendario se ve al dia.
     */
    @Override
    protected void onResume() {
        super.onResume();

        // Si venimos de confirmar o de eliminar, nos llega el dia que hay que abrir
        String dia = getIntent().getStringExtra("DIA_EVENTO");
        if (dia != null && !dia.isEmpty()) {
            diaSeleccionado = dia;
        }

        cargar();
    }

    /**
     * Si ya sabemos el aula pedimos los eventos; si no, primero preguntamos
     * al servidor cual es el aula del profesor.
     */
    private void cargar() {
        if (aulaId > 0) {
            cargarEventosMes();
        } else {
            cargarAula();
        }
    }

    /**
     * Pide el usuario logueado para sacar el id de su aula.
     */
    private void cargarAula() {
        int userId = config.getUserId();
        if (userId == 0) {
            Toast.makeText(this, "No hay ninguna sesión iniciada", Toast.LENGTH_LONG).show();
            return;
        }

        api.getAsync("/api/usuarios/" + userId, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {
            @Override
            public void onSuccess(UsuarioApi usuario) {
                if (isFinishing()) {
                    return;
                }

                // Un usuario sin aula no puede tener calendario de grupo
                if (usuario == null || usuario.aula == null) {
                    Toast.makeText(PROCalendarioVistaCalendario.this,
                            "Tu usuario no tiene un aula asignada", Toast.LENGTH_LONG).show();
                    return;
                }

                aulaId = usuario.aula.id;
                cargarEventosMes();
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
     * Pide los eventos del mes actual para el aula del profesor.
     */
    private void cargarEventosMes() {
        // Calculamos el primer y el ultimo dia del mes en formato AAAA-MM-DD
        Calendar hoy = Calendar.getInstance();
        String mes = String.format(Locale.US, "%04d-%02d", hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH) + 1);
        String desde = mes + "-01";
        // Ultimo dia real del mes (febrero no tiene 31)
        int ultimoDia = hoy.getActualMaximum(Calendar.DAY_OF_MONTH);
        String hasta = mes + "-" + String.format(Locale.US, "%02d", ultimoDia);

        String ruta = "/api/eventos?desde=" + desde + "&hasta=" + hasta + "&aula=" + aulaId;

        api.getAsync(ruta, RespuestaEventos.class, new ApiService.Callback<RespuestaEventos>() {
            @Override
            public void onSuccess(RespuestaEventos datos) {
                if (isFinishing()) {
                    return;
                }

                eventos.clear();
                if (datos != null && datos.eventos != null) {
                    eventos.addAll(datos.eventos);
                }

                mostrarEventosDelDia();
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
     * Pinta en la tarjeta los eventos del dia seleccionado (como mucho dos).
     */
    private void mostrarEventosDelDia() {
        tvTituloEventosDia.setText("Eventos del día · " + diaSeleccionado);
        // El primer hueco siempre se ve; el segundo se oculta si no hay evento
        tvNombreEvento1.setVisibility(View.VISIBLE);

        // Fecha del dia seleccionado en el mismo formato que usa la API
        Calendar hoy = Calendar.getInstance();
        String prefijo = String.format(Locale.US, "%04d-%02d-%02d",
                hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH) + 1, diaNumero());

        // Nos quedamos solo con los eventos que empiezan ese dia
        List<EventoApi> delDia = new ArrayList<>();
        for (EventoApi evento : eventos) {
            if (evento != null && evento.inicio != null && evento.inicio.startsWith(prefijo)) {
                delDia.add(evento);
            }
        }

        idEvento1 = 0;
        idEvento2 = 0;

        if (delDia.isEmpty()) {
            // Ningun evento: lo decimos en el primer hueco y escondemos el segundo
            tvNombreEvento1.setText("Sin eventos");
            tvNombreEvento2.setText("");
            tvNombreEvento2.setVisibility(View.GONE);
            return;
        }

        EventoApi primero = delDia.get(0);
        idEvento1 = primero.id;
        tvNombreEvento1.setText(primero.titulo != null ? primero.titulo : "Evento");
        tvNombreEvento1.setVisibility(View.VISIBLE);

        if (delDia.size() > 1) {
            EventoApi segundo = delDia.get(1);
            idEvento2 = segundo.id;
            tvNombreEvento2.setText(segundo.titulo != null ? segundo.titulo : "Evento");
            tvNombreEvento2.setVisibility(View.VISIBLE);
        } else {
            tvNombreEvento2.setText("");
            tvNombreEvento2.setVisibility(View.GONE);
        }
    }

    /**
     * Convierte el dia seleccionado a numero. Si viniera algo raro, usamos el 1.
     */
    private int diaNumero() {
        try {
            int dia = Integer.parseInt(diaSeleccionado.trim());
            if (dia >= 1 && dia <= 31) {
                return dia;
            }
        } catch (NumberFormatException ex) {
            // Lo dejamos caer en el return de abajo
        }
        return 1;
    }

    /**
     * Abre la pantalla de eliminar con el evento elegido.
     */
    private void abrirEliminar(int idEvento, String titulo) {
        if (idEvento == 0) {
            // Es el texto "Sin eventos", no hay nada que borrar
            return;
        }

        Intent intent = new Intent(PROCalendarioVistaCalendario.this, PROCalendarioEliminarActividad.class);
        intent.putExtra("NOMBRE_ACTIVIDAD", titulo);
        intent.putExtra("EVENTO_ID", idEvento);
        intent.putExtra("DIA_EVENTO", diaSeleccionado);
        startActivity(intent);
    }

    /**
     * Toast comun para los errores de la API.
     */
    private void avisarError(ApiService.ApiException error) {
        int mensaje = (error != null && error.isNetworkError())
                ? R.string.error_conexion
                : R.string.error_generico;
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // CLEAR_TOP reutiliza esta pantalla: guardamos el intent nuevo
        setIntent(intent);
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
