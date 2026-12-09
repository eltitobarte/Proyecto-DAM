package dam.proyecto.gestionguarderia;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import dam.proyecto.gestionguarderia.services.ApiService;
import dam.proyecto.gestionguarderia.services.ConfigApp;
import dam.proyecto.gestionguarderia.services.ListaApi;
import dam.proyecto.gestionguarderia.services.responses.AulaApi;
import dam.proyecto.gestionguarderia.services.responses.MenuSemanaApi;
import dam.proyecto.gestionguarderia.services.responses.UsuarioApi;

/**
 * Menú semanal del comedor (vista del educador).
 *
 * <p>Al abrir se pide el usuario logueado para saber su aula, se piden todas
 * las aulas (para traducir los botones La Ranita / CEBRA / Lolitas a su id) y
 * se pide el menú de la semana del aula elegida. Los botones de aula recargan
 * el menú de esa clase.
 */
public class PROComidaMenuSemanal extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView btnAulaRanita, btnAulaCebra, btnAulaLolitas;
    private TextView btnEditarMenu;
    private TextView tvMenuLunes, tvMenuMartes, tvMenuMiercoles, tvMenuJueves, tvMenuViernes;
    private Button btnGuardarMenu;

    // Cliente HTTP (se apaga en onDestroy)
    private ApiService api;

    // Nombre e id del aula que se está viendo
    private String aulaSeleccionada = "La Ranita";
    private int aulaSeleccionadaId = 0;

    // Aula del profesor logueado (sirve de respaldo si un botón no existe en la API)
    private int aulaProfesorId = 0;
    private String aulaProfesorNombre = "";

    // Ids reales de las tres aulas, resueltos por nombre desde /api/aulas
    private int idRanita = 0;
    private int idCebra = 0;
    private int idLolitas = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_15_comida_menu_semanal);

        api = new ApiService();

        // 1. Enlazar vistas del XML
        btnMenu = findViewById(R.id.btnMenu);
        btnPerfil = findViewById(R.id.btnPerfil);

        btnAulaRanita = findViewById(R.id.btnAulaRanita);
        btnAulaCebra = findViewById(R.id.btnAulaCebra);
        btnAulaLolitas = findViewById(R.id.btnAulaLolitas);

        btnEditarMenu = findViewById(R.id.btnEditarMenu);

        tvMenuLunes = findViewById(R.id.tvMenuLunes);
        tvMenuMartes = findViewById(R.id.tvMenuMartes);
        tvMenuMiercoles = findViewById(R.id.tvMenuMiercoles);
        tvMenuJueves = findViewById(R.id.tvMenuJueves);
        tvMenuViernes = findViewById(R.id.tvMenuViernes);

        btnGuardarMenu = findViewById(R.id.btnGuardarMenu);

        // Mientras llega el menú real no queremos ver los platos de ejemplo del XML
        pintarSinMenu();

        // 2. Si volvemos de crear/editar menú, recogemos lo que nos mandan
        leerExtras(getIntent());

        // 3. Barra superior: Menú (Dashboard) y Perfil
        btnMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROComidaMenuSemanal.this, PROEducadorDashboardEducador.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROComidaMenuSemanal.this, PROUsuarioPerfilEducador.class);
                startActivity(intent);
            }
        });

        // 4. Filtro de aulas: cambia el aula activa y recarga su menú real
        btnAulaRanita.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarAula("La Ranita", btnAulaRanita);
                cargarSemana();
            }
        });

        btnAulaCebra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarAula("CEBRA", btnAulaCebra);
                cargarSemana();
            }
        });

        btnAulaLolitas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarAula("Lolitas", btnAulaLolitas);
                cargarSemana();
            }
        });

        // 5. Botón Editar -> pasa el aula y las 5 líneas actuales
        btnEditarMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROComidaMenuSemanal.this, PROComidaCrearMenuSemanal.class);
                intent.putExtra("AULA", aulaSeleccionada);
                intent.putExtra("AULA_ID", aulaSeleccionadaId);
                intent.putExtra("MENU_LUNES", tvMenuLunes.getText().toString());
                intent.putExtra("MENU_MARTES", tvMenuMartes.getText().toString());
                intent.putExtra("MENU_MIERCOLES", tvMenuMiercoles.getText().toString());
                intent.putExtra("MENU_JUEVES", tvMenuJueves.getText().toString());
                intent.putExtra("MENU_VIERNES", tvMenuViernes.getText().toString());
                startActivity(intent);
            }
        });

        // 6. Guardar menú -> pantalla de confirmación (el guardado real es por día)
        btnGuardarMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROComidaMenuSemanal.this, PROComidaConfirmacionMenu.class);
                intent.putExtra("AULA", aulaSeleccionada);
                startActivity(intent);
            }
        });

        // 7. Primero el usuario, para saber cuál es su aula
        cargarUsuario();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        // Al volver de crear menú con CLEAR_TOP nos llega aquí
        leerExtras(intent);
        marcarBotonAula(aulaSeleccionada);

        if (aulaSeleccionadaId > 0 && idRanita + idCebra + idLolitas > 0) {
            cargarSemana();
        } else {
            cargarUsuario();
        }
    }

    // Recoge AULA, AULA_ID y las 5 líneas de menú que llegan por el Intent
    private void leerExtras(Intent intent) {
        if (intent == null) {
            return;
        }
        if (intent.hasExtra("AULA")) {
            String nombre = intent.getStringExtra("AULA");
            if (nombre != null && !nombre.isEmpty()) {
                aulaSeleccionada = nombre;
            }
        }
        if (intent.hasExtra("AULA_ID")) {
            aulaSeleccionadaId = intent.getIntExtra("AULA_ID", 0);
        }
        if (intent.hasExtra("MENU_LUNES")) {
            tvMenuLunes.setText(textoSeguro(intent.getStringExtra("MENU_LUNES")));
            tvMenuMartes.setText(textoSeguro(intent.getStringExtra("MENU_MARTES")));
            tvMenuMiercoles.setText(textoSeguro(intent.getStringExtra("MENU_MIERCOLES")));
            tvMenuJueves.setText(textoSeguro(intent.getStringExtra("MENU_JUEVES")));
            tvMenuViernes.setText(textoSeguro(intent.getStringExtra("MENU_VIERNES")));
        }
    }

    private String textoSeguro(String texto) {
        return (texto == null) ? "" : texto;
    }

    // ------------------------------------------------------------------
    // Llamadas a la API
    // ------------------------------------------------------------------

    // Paso 1: el usuario logueado, para saber su aula
    private void cargarUsuario() {
        int userId = new ConfigApp(this).getUserId();

        if (userId <= 0) {
            // Sin sesión seguimos: se intentará cargar por nombre de aula
            cargarAulas();
            return;
        }

        api.getAsync("/api/usuarios/" + userId, UsuarioApi.class, new ApiService.Callback<UsuarioApi>() {

            @Override
            public void onSuccess(UsuarioApi datos) {
                if (datos != null && datos.aula != null) {
                    aulaProfesorId = datos.aula.id;
                    aulaProfesorNombre = (datos.aula.aulaNombre == null) ? "" : datos.aula.aulaNombre;
                }
                cargarAulas();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
                // Aunque falle el usuario, las aulas y el menú se pueden pedir igual
                cargarAulas();
            }
        });
    }

    // Paso 2: todas las aulas, para resolver los ids de los tres botones
    private void cargarAulas() {
        api.getAsync("/api/aulas", String.class, new ApiService.Callback<String>() {

            @Override
            public void onSuccess(String json) {
                List<AulaApi> aulas = ListaApi.desdeJson(json, "hydra:member", AulaApi.class);

                idRanita = idDeAula(aulas, "ranita");
                idCebra = idDeAula(aulas, "cebra");
                idLolitas = idDeAula(aulas, "lolitas");

                // Si venimos de editar, respetamos el aula que nos mandaron
                if (aulaSeleccionadaId <= 0) {
                    elegirAulaInicial();
                }
                marcarBotonAula(aulaSeleccionada);
                cargarSemana();
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);

                // Sin la lista de aulas solo queda el aula del profesor
                idRanita = aulaProfesorId;
                idCebra = aulaProfesorId;
                idLolitas = aulaProfesorId;

                if (aulaSeleccionadaId <= 0) {
                    elegirAulaInicial();
                }
                marcarBotonAula(aulaSeleccionada);
                cargarSemana();
            }
        });
    }

    // Busca un aula por su nombre (sin distinguir mayúsculas). 0 si no está.
    private int idDeAula(List<AulaApi> aulas, String trozo) {
        if (aulas == null) {
            return 0;
        }
        for (AulaApi aula : aulas) {
            if (aula != null && aula.aulaNombre != null
                    && aula.aulaNombre.toLowerCase(Locale.ROOT).contains(trozo)) {
                return aula.id;
            }
        }
        return 0;
    }

    // Aula que se muestra al entrar: la del profesor si es una de las tres
    private void elegirAulaInicial() {
        String nombre = (aulaProfesorNombre == null) ? "" : aulaProfesorNombre.toLowerCase(Locale.ROOT);

        if (nombre.contains("cebra")) {
            aulaSeleccionada = "CEBRA";
        } else if (nombre.contains("lolitas")) {
            aulaSeleccionada = "Lolitas";
        } else {
            aulaSeleccionada = "La Ranita";
        }
        aulaSeleccionadaId = idDelAula(aulaSeleccionada);
    }

    // Id del botón, con el aula del profesor como respaldo
    private int idDelAula(String nombre) {
        int id = 0;
        if ("CEBRA".equals(nombre)) {
            id = idCebra;
        } else if ("Lolitas".equals(nombre)) {
            id = idLolitas;
        } else {
            id = idRanita;
        }
        return (id > 0) ? id : aulaProfesorId;
    }

    // Paso 3: el menú de la semana del aula activa
    private void cargarSemana() {
        if (aulaSeleccionadaId <= 0) {
            pintarSinMenu();
            return;
        }

        tvMenuLunes.setText("Cargando…");
        tvMenuMartes.setText("Cargando…");
        tvMenuMiercoles.setText("Cargando…");
        tvMenuJueves.setText("Cargando…");
        tvMenuViernes.setText("Cargando…");

        String desde = lunesDeLaSemanaActual();
        String ruta = "/api/menus/semana?desde=" + desde + "&aula=" + aulaSeleccionadaId;

        api.getAsync(ruta, MenuSemanaApi.class, new ApiService.Callback<MenuSemanaApi>() {

            @Override
            public void onSuccess(MenuSemanaApi datos) {
                pintarSemana(datos);
            }

            @Override
            public void onError(ApiService.ApiException error) {
                mostrarError(error);
                pintarSinMenu();
            }
        });
    }

    // ------------------------------------------------------------------
    // Pintado
    // ------------------------------------------------------------------

    private void pintarSemana(MenuSemanaApi datos) {
        TextView[] vistas = {tvMenuLunes, tvMenuMartes, tvMenuMiercoles, tvMenuJueves, tvMenuViernes};

        for (int i = 0; i < vistas.length; i++) {
            String texto = "Sin menú";

            if (datos != null && datos.dias != null && i < datos.dias.size()) {
                MenuSemanaApi.DiaApi dia = datos.dias.get(i);

                if (dia != null && dia.menus != null && !dia.menus.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    boolean alerta = false;

                    for (MenuSemanaApi.MenuDiaApi menu : dia.menus) {
                        if (menu == null || menu.menu == null) {
                            continue;
                        }
                        String nombre = menu.menu.trim();
                        if (!nombre.isEmpty()) {
                            if (sb.length() > 0) {
                                sb.append(" · ");
                            }
                            sb.append(nombre);
                        }
                        if (menu.alertaAlergia) {
                            alerta = true;
                        }
                    }

                    if (sb.length() > 0) {
                        texto = sb.toString();
                        if (alerta) {
                            texto = texto + " ⚠";
                        }
                    }
                }
            }

            vistas[i].setText(texto);
        }
    }

    private void pintarSinMenu() {
        tvMenuLunes.setText("Sin menú");
        tvMenuMartes.setText("Sin menú");
        tvMenuMiercoles.setText("Sin menú");
        tvMenuJueves.setText("Sin menú");
        tvMenuViernes.setText("Sin menú");
    }

    // Lunes de la semana en la que estamos, como aaaa-MM-dd
    private String lunesDeLaSemanaActual() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 12);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);

        while (c.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            c.add(Calendar.DAY_OF_MONTH, -1);
        }

        SimpleDateFormat formato = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        return formato.format(c.getTime());
    }

    // ------------------------------------------------------------------
    // Estilos del filtro de aulas
    // ------------------------------------------------------------------

    private void seleccionarAula(String nombreAula, TextView botonActivo) {
        aulaSeleccionada = nombreAula;
        aulaSeleccionadaId = idDelAula(nombreAula);
        marcarBotonAula(nombreAula);
    }

    // Pinta el botón del aula indicada y apaga los demás
    private void marcarBotonAula(String nombreAula) {
        resetearAula(btnAulaRanita);
        resetearAula(btnAulaCebra);
        resetearAula(btnAulaLolitas);

        TextView botonActivo;
        if ("CEBRA".equals(nombreAula)) {
            botonActivo = btnAulaCebra;
        } else if ("Lolitas".equals(nombreAula)) {
            botonActivo = btnAulaLolitas;
        } else {
            botonActivo = btnAulaRanita;
        }

        botonActivo.setBackgroundColor(Color.parseColor("#A3C9A8"));
        botonActivo.setTextColor(Color.BLACK);
        botonActivo.setTypeface(null, Typeface.BOLD);
    }

    private void resetearAula(TextView tv) {
        tv.setBackgroundColor(Color.parseColor("#EAEAEA"));
        tv.setTextColor(Color.parseColor("#616161"));
        tv.setTypeface(null, Typeface.NORMAL);
    }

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
