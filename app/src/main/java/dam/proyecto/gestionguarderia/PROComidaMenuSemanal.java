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

public class PROComidaMenuSemanal extends AppCompatActivity {

    private ImageView btnMenu, btnPerfil;
    private TextView btnAulaRanita, btnAulaCebra, btnAulaLolitas;
    private TextView btnEditarMenu;
    private TextView tvMenuLunes, tvMenuMartes, tvMenuMiercoles, tvMenuJueves, tvMenuViernes;
    private Button btnGuardarMenu;

    private String aulaSeleccionada = "La Ranita";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pro_15_comida_menu_semanal);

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

        // Si volvemos de editar/crear menú con platos actualizados, los mostramos
        Intent intentRecibido = getIntent();
        if (intentRecibido.hasExtra("MENU_LUNES")) {
            tvMenuLunes.setText(intentRecibido.getStringExtra("MENU_LUNES"));
            tvMenuMartes.setText(intentRecibido.getStringExtra("MENU_MARTES"));
            tvMenuMiercoles.setText(intentRecibido.getStringExtra("MENU_MIERCOLES"));
            tvMenuJueves.setText(intentRecibido.getStringExtra("MENU_JUEVES"));
            tvMenuViernes.setText(intentRecibido.getStringExtra("MENU_VIERNES"));
            if (intentRecibido.hasExtra("AULA")) {
                aulaSeleccionada = intentRecibido.getStringExtra("AULA");
            }
        }

        // 2. Barra superior: Menú (Dashboard) y Perfil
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

        // 3. Filtro de aulas (cambia color activo y actualiza los platos de esa clase)
        btnAulaRanita.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarAula("La Ranita", btnAulaRanita);
                tvMenuLunes.setText("Crema de calabaza · Merluza · Fruta");
                tvMenuMartes.setText("Lentejas · Pollo asado · Yogur");
                tvMenuMiercoles.setText("Sopa de verduras · Tortilla · Fruta");
                tvMenuJueves.setText("Arroz con verduras · Pescado · Flan");
                tvMenuViernes.setText("Puré de patata · Albóndigas · Fruta");
            }
        });

        btnAulaCebra.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarAula("CEBRA", btnAulaCebra);
                tvMenuLunes.setText("Puré de zanahoria · Gallo al horno · Plátano");
                tvMenuMartes.setText("Crema de calabacín · Pechuga pavo · Yogur");
                tvMenuMiercoles.setText("Fideos suaves · Merluza cocida · Manzana");
                tvMenuJueves.setText("Puré de patata y puerro · Pollo · Pera");
                tvMenuViernes.setText("Crema de verduras · Tortilla francesa · Yogur");
            }
        });

        btnAulaLolitas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionarAula("Lolitas", btnAulaLolitas);
                tvMenuLunes.setText("Macarrones con tomate · Filete pollo · Fruta");
                tvMenuMartes.setText("Guiso de patatas · Merluza rebozada · Yogur");
                tvMenuMiercoles.setText("Garbanzos con espinacas · Tortilla · Fruta");
                tvMenuJueves.setText("Paella mixta · Ensalada suave · Natillas");
                tvMenuViernes.setText("Crema de verduras · Croquetas caseras · Fruta");
            }
        });

        // 4. Botón Editar -> Navega a PROComidaCrearMenuSemanal
        btnEditarMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PROComidaMenuSemanal.this, PROComidaCrearMenuSemanal.class);
                intent.putExtra("AULA", aulaSeleccionada);
                intent.putExtra("MENU_LUNES", tvMenuLunes.getText().toString());
                intent.putExtra("MENU_MARTES", tvMenuMartes.getText().toString());
                intent.putExtra("MENU_MIERCOLES", tvMenuMiercoles.getText().toString());
                intent.putExtra("MENU_JUEVES", tvMenuJueves.getText().toString());
                intent.putExtra("MENU_VIERNES", tvMenuViernes.getText().toString());
                startActivity(intent);
                Toast.makeText(PROComidaMenuSemanal.this, "Editando menú de " + aulaSeleccionada, Toast.LENGTH_SHORT).show();
            }
        });

        // 5. Botón Guardar menú -> Navega a PROComidaConfirmacionMenu
        btnGuardarMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(PROComidaMenuSemanal.this, PROComidaConfirmacionMenu.class);
                intent.putExtra("AULA", aulaSeleccionada);
                startActivity(intent);
                Toast.makeText(PROComidaMenuSemanal.this, "Guardando menú de " + aulaSeleccionada, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void seleccionarAula(String nombreAula, TextView botonActivo) {
        aulaSeleccionada = nombreAula;

        resetearAula(btnAulaRanita);
        resetearAula(btnAulaCebra);
        resetearAula(btnAulaLolitas);

        botonActivo.setBackgroundColor(Color.parseColor("#A3C9A8"));
        botonActivo.setTextColor(Color.BLACK);
        botonActivo.setTypeface(null, Typeface.BOLD);
    }

    private void resetearAula(TextView tv) {
        tv.setBackgroundColor(Color.parseColor("#EAEAEA"));
        tv.setTextColor(Color.parseColor("#616161"));
        tv.setTypeface(null, Typeface.NORMAL);
    }
}