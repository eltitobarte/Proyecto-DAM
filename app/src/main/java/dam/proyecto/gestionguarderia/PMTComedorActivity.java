package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.responses.AlumnoApi;
import dam.proyecto.gestionguarderia.services.responses.MenuSemanaApi;
import dam.proyecto.gestionguarderia.services.responses.RespuestaTutorAlumnos;

/**
 * Pantalla del comedor (menú semanal).
 *
 * <p>Muestra el menú real que devuelve la API. Primero se pide el tutor legal
 * logueado (guardamos su id en la sesión), de ahí salen sus alumnos y con el
 * PRIMER alumno se pide el menú de la semana elegida.
 */
public class PMTComedorActivity extends AppCompatActivity {

    // Nombres de los meses para la cabecera
    private final String[] meses = {
            "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
            "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    // Fecha de hoy: la usamos para arrancar en el mes y la semana actuales
    private final Calendar hoy = Calendar.getInstance();

    private int mesActual = this.hoy.get(Calendar.MONTH);
    private int anioActual = this.hoy.get(Calendar.YEAR);

    private TextView tvMonth;
    private LinearLayout listaDias;

    // Cliente HTTP (se apaga en onDestroy)
    private ApiService api;

    // Id del primer alumno del tutor (0 = todavía no lo sabemos)
    private int alumnoId = 0;

    // Lunes de la semana que hay que pedir ahora mismo
    private Calendar lunesPedido;

    // Ids de los 4 botones de semana, para no repetirlos
    private int[] semanas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pmt_09_comedor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        api = new ApiService();

        tvMonth = findViewById(R.id.tvMonth);
        listaDias = findViewById(R.id.listaDias);

        // Flechas para pasar de mes
        findViewById(R.id.btnPrevMonth).setOnClickListener(v -> cambiarMes(-1));
        findViewById(R.id.btnNextMonth).setOnClickListener(v -> cambiarMes(1));

        // Las 4 semanas. Guardamos los ids en un array para no repetir el mismo código
        semanas = new int[]{R.id.btnWeek1, R.id.btnWeek2, R.id.btnWeek3, R.id.btnWeek4};
        for (int i = 0; i < semanas.length; i++) {
            int posicion = i;
            findViewById(semanas[i]).setOnClickListener(v -> {
                marcarSemana(posicion, semanas);
                // Semana 1 = lunes de la semana que contiene el día 1 del mes
                pedirSemana(lunesDeSemanaDelMes(anioActual, mesActual, posicion + 1));
            });
        }

        // Barra superior
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.ivProfile).setOnClickListener(v -> startActivity(new Intent(this, PMTPerfilActivity.class)));

        // Pintamos el mes actual y marcamos en qué semana del mes estamos
        tvMonth.setText(getString(R.string.food_month_format, meses[mesActual]));
        marcarSemana(semanaDeFecha(hoy) - 1, semanas);

        // Y pedimos el menú de la semana en la que estamos hoy
        pedirSemana(lunesDeLaSemanaActual());
    }

    /**
     * Cambia el mes que se ve en la cabecera y recarga la primera semana.
     * Si nos pasamos de diciembre vuelve a enero, y al revés.
     */
    private void cambiarMes(int salto) {
        mesActual = mesActual + salto;

        if (mesActual > 11) {
            mesActual = 0;
            anioActual++;
        }
        if (mesActual < 0) {
            mesActual = 11;
            anioActual--;
        }

        tvMonth.setText(getString(R.string.food_month_format, meses[mesActual]));

        // Al cambiar de mes volvemos a la semana 1 y pedimos su menú
        marcarSemana(0, semanas);
        pedirSemana(lunesDeSemanaDelMes(anioActual, mesActual, 1));
    }

    /**
     * Pone la semana elegida de color y deja las demás apagadas.
     */
    private void marcarSemana(int elegida, int[] semanas) {
        for (int i = 0; i < semanas.length; i++) {
            TextView boton = findViewById(semanas[i]);
            if (i == elegida) {
                boton.setBackgroundResource(R.drawable.bg_week_on);
            } else {
                boton.setBackgroundResource(R.drawable.bg_week_off);
            }
        }
    }

    // ------------------------------------------------------------------
    // Llamadas a la API
    // ------------------------------------------------------------------

    /**
     * Guarda el lunes que queremos ver y lanza la carga.
     * Si aún no sabemos el alumno, primero lo pedimos.
     */
    private void pedirSemana(Calendar lunes) {
        lunesPedido = lunes;

        if (alumnoId == 0) {
            cargarAlumno();
        } else {
            cargarMenu();
        }
    }

    // Paso 1: los alumnos activos del tutor legal logueado
    private void cargarAlumno() {
        int tutorId = new ConfigApp(this).getUserId();

        if (tutorId == 0) {
            // Sin sesión no tiene sentido llamar a la API: se queda el ejemplo
            return;
        }

        String ruta = "/api/tutor_legal/" + tutorId + "/alumnos?activos=1";

        api.getAsync(ruta, RespuestaTutorAlumnos.class, new ApiService.Callback<RespuestaTutorAlumnos>() {

            @Override
            public void onSuccess(RespuestaTutorAlumnos datos) {
                if (datos == null || datos.alumnos == null || datos.alumnos.isEmpty()) {
                    Toast.makeText(PMTComedorActivity.this, R.string.comedor_sin_alumnos, Toast.LENGTH_LONG).show();
                    return;
                }

                // De momento la pantalla trabaja con el primer alumno
                AlumnoApi alumno = datos.alumnos.get(0);
                if (alumno == null) {
                    Toast.makeText(PMTComedorActivity.this, R.string.comedor_sin_alumnos, Toast.LENGTH_LONG).show();
                    return;
                }
                alumnoId = alumno.id;

                cargarMenu();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
            }
        });
    }

    // Paso 2: el menú de la semana para ese alumno
    private void cargarMenu() {
        if (alumnoId == 0 || lunesPedido == null) {
            return;
        }

        // La fecha del contrato va como aaaa-MM-dd
        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String desde = formato.format(lunesPedido.getTime());
        String ruta = "/api/menus/semana?desde=" + desde + "&alumno=" + alumnoId;

        api.getAsync(ruta, MenuSemanaApi.class, new ApiService.Callback<MenuSemanaApi>() {

            @Override
            public void onSuccess(MenuSemanaApi datos) {
                pintarSemana(datos);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                // Si falla no tocamos la tarjeta: se queda lo que hubiera
                mostrarError(error);
            }
        });
    }

    // ------------------------------------------------------------------
    // Pintado de la semana
    // ------------------------------------------------------------------

    // Vacía listaDias y mete un bloque por cada día con sus menús
    private void pintarSemana(MenuSemanaApi datos) {
        listaDias.removeAllViews();

        if (datos == null || datos.dias == null || datos.dias.isEmpty()) {
            listaDias.addView(texto(getString(R.string.comedor_sin_menu), 12.5f, R.color.grey, false));
            return;
        }

        for (MenuSemanaApi.DiaApi dia : datos.dias) {
            String diaSemana = (dia.diaSemana == null) ? "" : dia.diaSemana;
            String etiqueta = getString(R.string.comedor_dia, diaSemana, fechaCorta(dia.fecha));

            TextView tvDia = texto(etiqueta, 13f, R.color.tertiary, true);
            tvDia.setPadding(0, dp(10), 0, dp(2));
            listaDias.addView(tvDia);

            // Un día sin menús también se dice
            if (dia.menus == null || dia.menus.isEmpty()) {
                TextView vacio = texto(getString(R.string.comedor_sin_menu), 12.5f, R.color.grey, false);
                vacio.setPadding(dp(10), 0, 0, 0);
                listaDias.addView(vacio);
                continue;
            }

            for (MenuSemanaApi.MenuDiaApi menu : dia.menus) {
                String nombre = (menu.menu == null) ? "" : menu.menu;
                boolean alerta = menu.alertaAlergia;

                // Con alérgeno avisado: un ⚠ delante y el texto en rojo
                String textoMenu = alerta ? "⚠ " + nombre : nombre;
                int color = alerta ? android.R.color.holo_red_dark : R.color.tertiary;

                TextView tvMenu = texto(textoMenu, 12.5f, color, alerta);
                tvMenu.setPadding(dp(10), 0, 0, 0);
                listaDias.addView(tvMenu);

                // Debajo, en pequeño, los alérgenos del plato
                if (menu.alergenos != null && !menu.alergenos.isEmpty()) {
                    String lista = TextUtils.join(", ", menu.alergenos);
                    TextView tvAlergenos = texto(getString(R.string.comedor_alergenos, lista), 11f, R.color.grey, false);
                    tvAlergenos.setPadding(dp(10), 0, 0, 0);
                    listaDias.addView(tvAlergenos);
                }
            }
        }
    }

    // Crea un TextView ya con su tamaño, color y (si toca) negrita
    private TextView texto(String contenido, float tamano, int color, boolean negrita) {
        TextView tv = new TextView(this);
        tv.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        tv.setText(contenido);
        tv.setTextSize(tamano);
        tv.setTextColor(ContextCompat.getColor(this, color));
        if (negrita) {
            tv.setTypeface(null, Typeface.BOLD);
        }
        return tv;
    }

    // "2026-12-07" -> "07/12"
    private String fechaCorta(String fecha) {
        if (fecha == null) {
            return "";
        }
        if (fecha.length() < 10) {
            return fecha;
        }
        return fecha.substring(8, 10) + "/" + fecha.substring(5, 7);
    }

    private int dp(int valor) {
        return (int) (getResources().getDisplayMetrics().density * valor);
    }

    // ------------------------------------------------------------------
    // Fechas
    // ------------------------------------------------------------------

    // Lunes de la semana en la que estamos hoy
    private Calendar lunesDeLaSemanaActual() {
        Calendar c = (Calendar) hoy.clone();
        c.set(Calendar.HOUR_OF_DAY, 12);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        // Calendar.MONDAY es el día 2 de la semana
        while (c.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            c.add(Calendar.DAY_OF_MONTH, -1);
        }
        return c;
    }

    // Semana N del mes: lunes de la semana que contiene el día 1 + (N-1)*7
    private Calendar lunesDeSemanaDelMes(int anio, int mes, int semana) {
        Calendar c = Calendar.getInstance();
        c.set(anio, mes, 1, 12, 0, 0);
        c.set(Calendar.MILLISECOND, 0);

        while (c.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            c.add(Calendar.DAY_OF_MONTH, -1);
        }
        c.add(Calendar.DAY_OF_MONTH, (semana - 1) * 7);
        return c;
    }

    // En qué semana del mes cae una fecha (1 a 4, para marcar el botón)
    private int semanaDeFecha(Calendar fecha) {
        if (fecha.get(Calendar.MONTH) != mesActual) {
            return 1;
        }
        int semana = (fecha.get(Calendar.DAY_OF_MONTH) - 1) / 7 + 1;
        return (semana > 4) ? 4 : semana;
    }

    // ------------------------------------------------------------------

    private void mostrarError(ApiService.ApiException error) {
        int mensaje = error.isNetworkError() ? R.string.error_conexion : R.string.error_generico;
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (api != null) {
            api.shutdown();
        }
    }
}
