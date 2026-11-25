
package com.pm.pcmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;

import com.pm.pcmanager.model.Componente;
import com.pm.pcmanager.ui.ComponenteActivity;
import com.pm.pcmanager.ui.LoginActivity;
import com.pm.pcmanager.viewmodel.MainViewModel;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Button btnAgregar;
    private ImageButton btnCerrarSesion;
    private ListView listaComponentes;

    private TextView txtTotal;
    private TextView txtCantidad;
    private TextView txtComprados;
    private TextView txtPendientes;

    private View barraComprados;
    private View barraPendientes;
    private LinearLayout barraPresupuesto;

    private FirebaseAuth auth;

    private MainViewModel viewModel;

    private ArrayList<Componente> componentes =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        // Comprobar sesión

        if (auth.getCurrentUser() == null) {

            cerrarSesion();

            return;
        }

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

        // ViewModel

        viewModel = new ViewModelProvider(this)
                .get(MainViewModel.class);

        // Conectar elementos

        btnAgregar = findViewById(R.id.btnAgregar);

        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        listaComponentes = findViewById(R.id.listaComponentes);

        txtTotal = findViewById(R.id.txtTotal);
        txtCantidad = findViewById(R.id.txtCantidad);
        txtComprados = findViewById(R.id.txtComprados);
        txtPendientes = findViewById(R.id.txtPendientes);

        barraComprados = findViewById(R.id.barraComprados);
        barraPendientes = findViewById(R.id.barraPendientes);
        barraPresupuesto = findViewById(R.id.barraPresupuesto);

        // Mostrar valores iniciales

        actualizarResumen();

        observarDatos();

        configurarBotones();
    }

    // CARGAR DATOS AL ABRIR O REGRESAR

    @Override
    protected void onResume() {

        super.onResume();

        if (viewModel == null) {
            return;
        }

        if (auth.getCurrentUser() == null) {

            cerrarSesion();

            return;
        }

        viewModel.listarComponentes();
    }

    // OBSERVAR DATOS

    private void observarDatos() {

        viewModel.getListaComponentes()
                .observe(this, lista -> {

                    componentes = lista;

                    mostrarComponentes();

                    actualizarResumen();
                });

        viewModel.getMensaje()
                .observe(this, mensaje -> {

                    if (mensaje != null) {

                        Toast.makeText(
                                this,
                                mensaje,
                                Toast.LENGTH_SHORT
                        ).show();

                        viewModel.limpiarMensaje();
                    }
                });
    }

    // CONFIGURAR BOTONES

    private void configurarBotones() {

        btnAgregar.setOnClickListener(v -> abrirComponentes());

        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        listaComponentes.setOnItemClickListener(
                (parent, view, position, id) -> {

                    abrirDetalle(position);
                });
    }

    // MOSTRAR COMPONENTES

    private void mostrarComponentes() {

        ArrayAdapter<Componente> adapter =
                new ArrayAdapter<Componente>(
                        this,
                        R.layout.item_componente,
                        componentes
                ) {

                    @Override
                    public View getView(
                            int position,
                            View convertView,
                            ViewGroup parent) {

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

                        Componente componente = getItem(position);

                        nombre.setText(componente.getNombre());

                        categoria.setText(
                                componente.getCategoria()
                                        + " · "
                                        + componente.getMarca()
                        );

                        precio.setText(
                                formatearPrecio(componente.getPrecio())
                        );

                        estado.setText(componente.getEstado());

                        imagen.setImageResource(
                                obtenerIcono(componente.getCategoria())
                        );

                        if ("Comprado".equals(componente.getEstado())) {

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

    // CALCULAR PRESUPUESTO Y CONTADORES

    private void actualizarResumen() {

        long total = 0;

        long totalComprado = 0;

        long totalPendiente = 0;

        int comprados = 0;

        int pendientes = 0;

        for (Componente componente : componentes) {

            total = total + componente.getPrecio();

            if ("Comprado".equals(componente.getEstado())) {

                comprados++;

                totalComprado =
                        totalComprado + componente.getPrecio();

            } else {

                pendientes++;

                totalPendiente =
                        totalPendiente + componente.getPrecio();
            }
        }

        txtTotal.setText(formatearPrecio(total));

        txtCantidad.setText(
                String.valueOf(componentes.size())
        );

        txtComprados.setText(
                String.valueOf(comprados)
        );

        txtPendientes.setText(
                String.valueOf(pendientes)
        );

        actualizarBarra(totalComprado, totalPendiente);
    }

    // ACTUALIZAR BARRA DE PRESUPUESTO

    private void actualizarBarra(
            long comprado, long pendiente) {

        long total = comprado + pendiente;

        if (total == 0) {

            barraPresupuesto.setVisibility(View.INVISIBLE);

            return;
        }

        barraPresupuesto.setVisibility(View.VISIBLE);

        LinearLayout.LayoutParams parametrosComprados =
                (LinearLayout.LayoutParams)
                        barraComprados.getLayoutParams();

        LinearLayout.LayoutParams parametrosPendientes =
                (LinearLayout.LayoutParams)
                        barraPendientes.getLayoutParams();

        parametrosComprados.weight =
                (float) comprado / total;

        parametrosPendientes.weight =
                (float) pendiente / total;

        if (comprado > 0 && pendiente > 0) {

            parametrosPendientes.setMarginStart(
                    (int) (3 * getResources()
                            .getDisplayMetrics().density)
            );

        } else {

            parametrosPendientes.setMarginStart(0);
        }

        barraComprados.setLayoutParams(parametrosComprados);

        barraPendientes.setLayoutParams(parametrosPendientes);
    }

    // FORMATEAR PRECIO EN PESOS CHILENOS

    private String formatearPrecio(long precio) {

        NumberFormat formato =
                NumberFormat.getIntegerInstance(
                        new Locale("es", "CL")
                );

        return "$" + formato.format(precio);
    }

    // OBTENER ICONO SEGÚN CATEGORÍA

    private int obtenerIcono(String categoria) {

        switch (categoria) {

            case "Procesador":

                return R.drawable.ic_cpu;

            case "Tarjeta gráfica":

                return R.drawable.ic_gpu;

            case "Memoria RAM":

                return R.drawable.ic_ram;

            case "Placa madre":

                return R.drawable.ic_motherboard;

            case "SSD":

                return R.drawable.ic_ssd;

            case "Disco duro":

                return R.drawable.ic_ssd;

            default:

                return R.drawable.ic_monitor;
        }
    }

    // ABRIR FORMULARIO

    private void abrirComponentes() {

        Intent intent = new Intent(
                MainActivity.this,
                ComponenteActivity.class
        );

        startActivity(intent);
    }

    // ABRIR COMPONENTE SELECCIONADO

    private void abrirDetalle(int posicion) {

        Componente componente =
                componentes.get(posicion);

        Intent intent = new Intent(
                MainActivity.this,
                ComponenteActivity.class
        );

        intent.putExtra("id", componente.getId());

        startActivity(intent);
    }

    // CERRAR SESIÓN

    private void cerrarSesion() {

        auth.signOut();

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
