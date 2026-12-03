package com.example.musthave;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

public class MainActivity extends BaseActivity {

    private int contadorCliques = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ImageView logoImageView = findViewById(R.id.logoImageView);
        Button signUpButton = findViewById(R.id.signUpButton);
        Button loginButton = findViewById(R.id.loginButton);
        EditText emailEditText = findViewById(R.id.emailEditText);
        EditText passwordEditText = findViewById(R.id.passwordEditText);

        logoImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                contadorCliques++;

                if(contadorCliques == 3) {
                    Toast.makeText(MainActivity.this, "Faltam 2 cliques para o menu secreto", Toast.LENGTH_SHORT).show();
                }

                if(contadorCliques == 5) {
                    contadorCliques = 0;

                    Intent intent = new Intent(MainActivity.this, LoginSecretoActivity.class);
                    startActivity(intent);
                }
            }
        });

        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LoginHelper.tryLogin(MainActivity.this, emailEditText, passwordEditText, loginButton, () -> {
                    ThemeManager.setHelloKitty(MainActivity.this, false);
                    Intent intent = new Intent(MainActivity.this, OutfitActivity.class);
                    startActivity(intent);
                });
            }
        });
    }
}
