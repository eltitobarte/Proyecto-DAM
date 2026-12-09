package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

/**
 * Resumen final del evento. Si el educador confirma, se crea en la API con
 * POST /api/eventos y se vuelve al calendario.
 */
public class PROCalendarioConfirmarActividad extends AppCompatActivity {

    // Busca una hora del estilo 09:00 dentro del texto del horario
    private static final Pattern PATRON_HORA = Pattern.compile("(\\d{1,2}):(\\d{2})");

    private ApiService api;
    private ConfigApp config;

    private ImageView btnMenu, btnPerfil;
    private TextView btnEditarRapidoEvento;
    private TextView tvResumenTituloEvento, tvResumenFechaEvento, tvResumenHorarioEvento, tvResumenDescripcionEvento;
    private Button btnConfirmarGuardarEvento, btnVolverEditarEvento;
    private TextView btnCancelarConfirmarEvento;

    private String tituloEvento = "";
    private String fechaEvento = "";
    private String horarioEvento = "";
    private String descripcionEvento = "";
    private String diaEvento = "24";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_13_calendario_confirmar_actividad);

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnEditarRapidoEvento = findViewById(R.id.btnEditarRapidoEvento);

        tvResumenTituloEvento = findViewById(R.id.tvResumenTituloEvento);
        tvResumenFechaEvento = findViewById(R.id.tvResumenFechaEvento);
        tvResumenHorarioEvento = findViewById(R.id.tvResumenHorarioEvento);
        tvResumenDescripcionEvento = findViewById(R.id.tvResumenDescripcionEvento);

        btnConfirmarGuardarEvento = findViewById(R.id.btnConfirmarGuardarEvento);
        btnVolverEditarEvento = findViewById(R.id.btnVolverEditarEvento);
        btnCancelarConfirmarEvento = findViewById(R.id.btnCancelarConfirmarEvento);

        // 2. Cliente de la API y configuracion de la sesion
        api = new ApiService();
        config = new ConfigApp(this);

        // 3. Recibir datos enviados desde PROCalendarioCrearActividad
        Intent intentRecibido = getIntent();
        String titulo = intentRecibido.getStringExtra("TITULO_EVENTO");
        String fecha = intentRecibido.getStringExtra("FECHA_EVENTO");
        String horario = intentRecibido.getStringExtra("HORARIO_EVENTO");
        String descripcion = intentRecibido.getStringExtra("DESCRIPCION_EVENTO");
        String dia = intentRecibido.getStringExtra("DIA_EVENTO");

        if (titulo != null && !titulo.isEmpty()) {
            tituloEvento = titulo;
            tvResumenTituloEvento.setText(titulo);
        }
        if (fecha != null && !fecha.isEmpty()) {
            fechaEvento = fecha;
            tvResumenFechaEvento.setText(fecha);
        }
        if (horario != null && !horario.isEmpty()) {
            horarioEvento = horario;
            tvResumenHorarioEvento.setText(horario);
        }
        if (descripcion != null && !descripcion.isEmpty()) {
            descripcionEvento = descripcion;
            tvResumenDescripcionEvento.setText(descripcion);
        }
        if (dia != null && !dia.isEmpty()) {
            diaEvento = dia;
        }

        // 4. Barra superior: Menu (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioConfirmarActividad.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROCalendarioConfirmarActividad.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 5. Volver a editar y lapiz rapido
        View.OnClickListener volverAEditarListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        };
        btnEditarRapidoEvento.setOnClickListener(volverAEditarListener);
        btnVolverEditarEvento.setOnClickListener(volverAEditarListener);

        // 6. Confirmar y guardar -> POST /api/eventos
        btnConfirmarGuardarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                crearEvento();
            }
        });

        // 7. Cancelar -> cierra el resumen sin crear nada
        btnCancelarConfirmarEvento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /**
     * Valida la fecha, pide el aula del profesor y manda el evento a la API.
     */
    private void crearEvento() {
        final int userId = config.getUserId();
        if (userId == 0) {
            Toast.makeText(this, "No hay ninguna sesión iniciada", Toast.LENGTH_LONG).show();
            return;
        }

        final String fechaIso = pasarFechaIso(fechaEvento);
        if (fechaIso == null) {
            Toast.makeText(this, "La fecha no es válida. Usa DD/MM/AAAA", Toast.LENGTH_LONG).show();
            return;
        }

        // Mientras se envia no dejamos pulsar dos veces
        btnConfirmarGuardarEvento.setEnabled(false);

        api.getAsync("/api/usuarios/" + userId, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {
            @Override
            public void onSuccess(UsuarioApi usuario) {
                if (isFinishing()) {
                    return;
                }

                if (usuario == null || usuario.aula == null) {
                    Toast.makeText(PROCalendarioConfirmarActividad.this,
                            "Tu usuario no tiene un aula asignada", Toast.LENGTH_LONG).show();
                    btnConfirmarGuardarEvento.setEnabled(true);
                    return;
                }

                enviarEvento(usuario.aula.id, userId, fechaIso);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                if (isFinishing()) {
                    return;
                }
                avisarError(error);
                btnConfirmarGuardarEvento.setEnabled(true);
            }
        });
    }

    /**
     * Monta el cuerpo JSON y hace el POST.
     *
     * @param aulaId aula donde se apunta el evento
     * @param userId id del profesor que lo crea
     * @param fechaIso fecha ya convertida a AAAA-MM-DD
     */
    private void enviarEvento(int aulaId, int userId, String fechaIso) {
        // Sacamos la hora de inicio y la de fin del texto "09:00 - 15:00"
        Matcher matcher = PATRON_HORA.matcher(horarioEvento);
        int minutosInicio = -1;
        int minutosFin = -1;

        if (matcher.find()) {
            minutosInicio = minutosDe(matcher.group(1), matcher.group(2));
            if (matcher.find()) {
                minutosFin = minutosDe(matcher.group(1), matcher.group(2));
            }
        }

        boolean todoElDia = minutosInicio < 0;
        String inicio;
        String fin;

        if (todoElDia) {
            // Sin hora valida: el evento ocupa el dia completo
            inicio = fechaIso + "T00:00:00";
            fin = fechaIso + "T23:59:59";
        } else {
            inicio = fechaIso + "T" + textoHora(minutosInicio);

            // Si no hay hora de fin, o es anterior al inicio, ponemos una hora
            if (minutosFin <= minutosInicio) {
                minutosFin = minutosInicio + 60;
            }
            if (minutosFin > 23 * 60 + 59) {
                minutosFin = 23 * 60 + 59;
            }
            fin = fechaIso + "T" + textoHora(minutosFin);
        }

        // Cuerpo de la peticion tal y como lo espera el backend
        Map<String, Object> cuerpo = new HashMap<>();
        cuerpo.put("titulo", tituloEvento);
        cuerpo.put("descripcion", descripcionEvento);
        cuerpo.put("tipo", "general");
        cuerpo.put("todoElDia", todoElDia);
        cuerpo.put("inicio", inicio);
        cuerpo.put("fin", fin);
        cuerpo.put("aula", aulaId);
        cuerpo.put("creador", userId);

        api.postAsync("/api/eventos", cuerpo, String.class, new ApiService.Callback<String>() {
            @Override
            public void onSuccess(String datos) {
                if (isFinishing()) {
                    return;
                }

                Toast.makeText(PROCalendarioConfirmarActividad.this,
                        "Evento guardado en el calendario", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(PROCalendarioConfirmarActividad.this, PROCalendarioVistaCalendario.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.putExtra("NUEVO_EVENTO_TITULO", tituloEvento);
                intent.putExtra("DIA_EVENTO", diaEvento);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                if (isFinishing()) {
                    return;
                }

                avisarError(error);
                btnConfirmarGuardarEvento.setEnabled(true);
            }
        });
    }

    /**
     * Convierte "15/09/2026" o "2026-09-15" a "2026-09-15".
     * Devuelve null si el texto no es una fecha entendible.
     */
    private String pasarFechaIso(String fecha) {
        if (fecha == null) {
            return null;
        }

        String limpia = fecha.trim();
        if (limpia.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return limpia;
        }

        String[] partes = limpia.split("/");
        if (partes.length != 3) {
            return null;
        }

        try {
            int dia = Integer.parseInt(partes[0].trim());
            int mes = Integer.parseInt(partes[1].trim());
            int anio = Integer.parseInt(partes[2].trim());

            if (dia < 1 || dia > 31 || mes < 1 || mes > 12 || anio < 2000) {
                return null;
            }

            return String.format(Locale.US, "%04d-%02d-%02d", anio, mes, dia);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * Pasa dos trozos de texto ("09", "30") a minutos desde medianoche.
     * Devuelve -1 si la hora no existe.
     */
    private int minutosDe(String horas, String minutos) {
        try {
            int h = Integer.parseInt(horas);
            int m = Integer.parseInt(minutos);

            if (h < 0 || h > 23 || m < 0 || m > 59) {
                return -1;
            }

            return h * 60 + m;
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    /**
     * Minutos desde medianoche -> "HH:mm:00" para la API.
     */
    private String textoHora(int minutos) {
        return String.format(Locale.US, "%02d:%02d:00", minutos / 60, minutos % 60);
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
    protected void onDestroy() {
        super.onDestroy();
        // Cerramos los hilos del cliente HTTP
        if (api != null) {
            api.shutdown();
        }
    }
}
