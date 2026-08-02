package com.davinci.misdestinos;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private DocumentReference documentoUsuario;

    private TextView txtEmail;
    private EditText etNombrePerfil, etPaisOrigen, etDestinoSonado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        FirebaseUser usuarioAuth = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();

        txtEmail = findViewById(R.id.txtEmail);
        etNombrePerfil = findViewById(R.id.etNombrePerfil);
        etPaisOrigen = findViewById(R.id.etPaisOrigen);
        etDestinoSonado = findViewById(R.id.etDestinoSonado);
        Button btnVolver = findViewById(R.id.btnVolverPerfil);
        Button btnGuardar = findViewById(R.id.btnGuardarPerfil);

        btnVolver.setOnClickListener(v -> finish());

        if (usuarioAuth == null) {
            finish();
            return;
        }

        documentoUsuario = db.collection("usuarios").document(usuarioAuth.getUid());

        cargarPerfil();

        btnGuardar.setOnClickListener(v -> guardarPerfil());
    }

    private void cargarPerfil() {
        documentoUsuario.get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                Usuario usuario = task.getResult().toObject(Usuario.class);
                if (usuario != null) {
                    txtEmail.setText(usuario.email);
                    etNombrePerfil.setText(usuario.nombre);
                    etPaisOrigen.setText(usuario.paisOrigen);
                    etDestinoSonado.setText(usuario.destinoSonado);
                }
            } else {
                String motivo = task.getException() != null
                        ? task.getException().getLocalizedMessage() : "";
                Toast.makeText(this, getString(R.string.msg_perfil_error_carga, motivo),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void guardarPerfil() {
        Map<String, Object> cambios = new HashMap<>();
        cambios.put("nombre", etNombrePerfil.getText().toString().trim());
        cambios.put("paisOrigen", etPaisOrigen.getText().toString().trim());
        cambios.put("destinoSonado", etDestinoSonado.getText().toString().trim());

        documentoUsuario.update(cambios)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, R.string.msg_perfil_actualizado, Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.msg_perfil_error_guardado,
                                e.getLocalizedMessage()), Toast.LENGTH_LONG).show());
    }
}
