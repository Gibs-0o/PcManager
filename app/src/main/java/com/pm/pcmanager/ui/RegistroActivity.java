
package com.pm.pcmanager.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.pm.pcmanager.R;

public class RegistroActivity extends AppCompatActivity {

    private Button btnCrearCuenta;
    private Button btnVolverLogin;
    private ImageButton btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_registro);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.registroRoot), (v, insets) -> {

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

        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        btnVolverLogin = findViewById(R.id.btnVolverLogin);
        btnVolver = findViewById(R.id.btnVolver);

        btnVolver.setOnClickListener(v -> finish());

        btnVolverLogin.setOnClickListener(v -> finish());

        btnCrearCuenta.setOnClickListener(v -> {

            Toast.makeText(
                    this,
                    R.string.mensaje_demo,
                    Toast.LENGTH_SHORT
            ).show();

        });
    }
}
