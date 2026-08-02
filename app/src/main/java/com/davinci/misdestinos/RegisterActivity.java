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
import com.google.firebase.firestore.FirebaseFirestore;

public class RegisterActivity extends AppCompatActivity {

    private static final int PASSWORD_MIN_LENGTH = 6;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private EditText etEmail, etPassword, etConfirmarPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmarPassword = findViewById(R.id.etConfirmarPassword);
        Button btnRegistrarme = findViewById(R.id.btnRegistrarme);
        Button btnIrALogin = findViewById(R.id.btnIrALogin);

        btnRegistrarme.setOnClickListener(v -> registrarUsuario());
        btnIrALogin.setOnClickListener(v -> finish());
    }

    private void registrarUsuario() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmarPassword = etConfirmarPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirmarPassword)) {
            Toast.makeText(this, R.string.msg_registro_error_campos, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < PASSWORD_MIN_LENGTH) {
            Toast.makeText(this, R.string.msg_registro_error_password_corta, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmarPassword)) {
            Toast.makeText(this, R.string.msg_registro_error_password_no_coincide, Toast.LENGTH_SHORT).show();
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        crearDocumentoUsuario(email);
                    } else {
                        String motivo = task.getException() != null
                                ? task.getException().getLocalizedMessage() : "";
                        Toast.makeText(this, getString(R.string.msg_registro_error, motivo),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void crearDocumentoUsuario(String email) {
        FirebaseUser usuarioAuth = auth.getCurrentUser();
        if (usuarioAuth == null) {
            irAMainActivity();
            return;
        }

        Usuario nuevoUsuario = new Usuario("", email, "", "");

        db.collection("usuarios")
                .document(usuarioAuth.getUid())
                .set(nuevoUsuario)
                .addOnCompleteListener(task -> {
                    // Se navega a MainActivity haya o no terminado bien la escritura en Firestore:
                    // el registro en Auth ya se completó, que es lo que habilita el login.
                    Toast.makeText(this, R.string.msg_registro_exitoso, Toast.LENGTH_SHORT).show();
                    irAMainActivity();
                });
    }

    private void irAMainActivity() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
