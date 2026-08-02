package com.davinci.misdestinos;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnIngresar = findViewById(R.id.btnIngresar);
        Button btnIrARegistro = findViewById(R.id.btnIrARegistro);

        btnIngresar.setOnClickListener(v -> iniciarSesion());
        btnIrARegistro.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Si ya había una sesión activa, vamos directo a la pantalla principal.
        FirebaseUser usuarioActual = auth.getCurrentUser();
        if (usuarioActual != null) {
            irAMainActivity();
        }
    }

    private void iniciarSesion() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.msg_login_error_campos, Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, R.string.msg_login_bienvenida, Toast.LENGTH_SHORT).show();
                        irAMainActivity();
                    } else {
                        String motivo = task.getException() != null
                                ? task.getException().getLocalizedMessage() : "";
                        Toast.makeText(this, getString(R.string.msg_login_error, motivo),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void irAMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
