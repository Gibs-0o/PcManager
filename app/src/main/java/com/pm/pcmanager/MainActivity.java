package com.pm.pcmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pm.pcmanager.ui.ComponenteActivity;
import com.pm.pcmanager.ui.LoginActivity;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Button btnAgregar;
    private ImageButton btnCerrarSesion;
    private ListView listaComponentes;

    // Datos temporales para comprobar el diseño

    private String[][] componentes = {

            {"001", "AMD Ryzen 7 7700X", "Procesador",
                    "AMD", "259990", "Comprado"},

            {"002", "GeForce RTX 4070", "Tarjeta gráfica",
                    "NVIDIA", "689990", "Comprado"},

            {"003", "Vengeance DDR5 32 GB", "Memoria RAM",
                    "Corsair", "159990", "Comprado"},

            {"004", "MAG B650 Tomahawk", "Placa madre",
                    "MSI", "229990", "Pendiente"},

            {"005", "980 Pro NVMe 1 TB", "SSD",
                    "Samsung", "119990", "Pendiente"}
    };

    private int[] iconos = {

            R.drawable.ic_cpu,
            R.drawable.ic_gpu,
            R.drawable.ic_ram,
            R.drawable.ic_motherboard,
            R.drawable.ic_ssd
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        btnAgregar = findViewById(R.id.btnAgregar);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        listaComponentes = findViewById(R.id.listaComponentes);

        mostrarComponentes();

        btnAgregar.setOnClickListener(v -> abrirComponentes());

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        listaComponentes.setOnItemClickListener(
                (parent, view, position, id) -> {

                    abrirDetalle(position);

                });
    }


    // Mostrar los componentes de ejemplo

    private void mostrarComponentes() {

        ArrayAdapter<String[]> adapter =
                new ArrayAdapter<String[]>(
                        this,
                        R.layout.item_componente,
                        componentes
                ) {

                    @Override
                    public View getView(
                            int position,
                            View convertView,
                            ViewGroup parent
                    ) {

                        View fila = convertView;

                        if (fila == null) {

                            fila = getLayoutInflater().inflate(
                                    R.layout.item_componente,
                                    parent,
                                    false
                            );
                        }

                        TextView nombre =
                                fila.findViewById(R.id.itemNombre);

                        TextView categoria =
                                fila.findViewById(R.id.itemCategoria);

                        TextView precio =
                                fila.findViewById(R.id.itemPrecio);

                        TextView estado =
                                fila.findViewById(R.id.itemEstado);

                        ImageView imagen =
                                fila.findViewById(R.id.imgCategoria);

                        String[] componente = componentes[position];

                        nombre.setText(componente[1]);

                        categoria.setText(
                                componente[2] + " · " + componente[3]
                        );

                        NumberFormat formato =
                                NumberFormat.getIntegerInstance(
                                        new Locale("es", "CL")
                                );

                        precio.setText(
                                "$" + formato.format(
                                        Long.parseLong(componente[4])
                                )
                        );

                        estado.setText(componente[5]);

                        imagen.setImageResource(iconos[position]);

                        if (componente[5].equals("Comprado")) {

                            estado.setBackgroundResource(
                                    R.drawable.badge_comprado
                            );

                            estado.setTextColor(
                                    getColor(R.color.pcmanager_purchased)
                            );

                        } else {

                            estado.setBackgroundResource(
                                    R.drawable.badge_pendiente
                            );

                            estado.setTextColor(
                                    getColor(R.color.pcmanager_pending)
                            );
                        }

                        return fila;
                    }
                };

        listaComponentes.setAdapter(adapter);
    }


    // Abrir formulario vacío

    private void abrirComponentes() {

        Intent intent = new Intent(
                MainActivity.this,
                ComponenteActivity.class
        );

        startActivity(intent);
    }


    // Abrir un componente seleccionado

    private void abrirDetalle(int posicion) {

        String[] componente = componentes[posicion];

        Intent intent = new Intent(
                MainActivity.this,
                ComponenteActivity.class
        );

        intent.putExtra("id", componente[0]);
        intent.putExtra("nombre", componente[1]);
        intent.putExtra("categoria", componente[2]);
        intent.putExtra("marca", componente[3]);
        intent.putExtra("precio", componente[4]);
        intent.putExtra("estado", componente[5]);

        startActivity(intent);
    }


    // Regresar al login

    private void cerrarSesion() {

        Intent intent = new Intent(
                MainActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);

        finish();
    }
}
