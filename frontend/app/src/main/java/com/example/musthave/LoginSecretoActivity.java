package com.example.musthave;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginSecretoActivity extends BaseActivity {

    private EditText secretoEmailEditText;
    private EditText secretoPasswordEditText;
    private Button secretoLoginButton;
    private Button secretoSignUpButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_secreto);

        secretoEmailEditText = findViewById(R.id.secretoEmailEditText);
        secretoPasswordEditText = findViewById(R.id.secretoPasswordEditText);
        secretoLoginButton = findViewById(R.id.secretoLoginButton);
        secretoSignUpButton = findViewById(R.id.secretoSignUpButton);

        secretoLoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LoginHelper.tryLogin(LoginSecretoActivity.this, secretoEmailEditText, secretoPasswordEditText,
                        secretoLoginButton, () -> {
                            Toast.makeText(LoginSecretoActivity.this, "Acesso secreto liberado!", Toast.LENGTH_SHORT).show();
                            ThemeManager.setHelloKitty(LoginSecretoActivity.this, true);
                            Intent intent = new Intent(LoginSecretoActivity.this, OutfitActivity.class);
                            startActivity(intent);
                        });
            }
        });

        secretoSignUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginSecretoActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }
}