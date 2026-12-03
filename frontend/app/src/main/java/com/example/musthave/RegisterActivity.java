package com.example.musthave;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends BaseActivity {

    private EditText nameEditText;
    private EditText birthDateEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private Button confirmButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.register_activity);

        nameEditText = findViewById(R.id.nameEditText);
        birthDateEditText = findViewById(R.id.birthDateEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        confirmButton = findViewById(R.id.confirmButton);

        birthDateEditText.setFocusable(false);
        birthDateEditText.setOnClickListener(v -> showDatePicker());

        confirmButton.setOnClickListener(v -> register());
    }

    private void showDatePicker() {
        Calendar initial = Calendar.getInstance();
        initial.add(Calendar.YEAR, -18);
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> birthDateEditText.setText(
                        String.format(Locale.US, "%02d/%02d/%04d", day, month + 1, year)),
                initial.get(Calendar.YEAR), initial.get(Calendar.MONTH), initial.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void register() {
        String name = nameEditText.getText().toString().trim();
        String birthDate = birthDateEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();
        String confirmPassword = confirmPasswordEditText.getText().toString();

        if (name.isEmpty() || birthDate.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            toast("Por favor, preencha todos os campos");
            return;
        }
        if (name.length() < 3) {
            nameEditText.setError("Use pelo menos 3 caracteres");
            return;
        }
        if (password.length() < 6) {
            passwordEditText.setError("A senha precisa ter pelo menos 6 caracteres");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("As senhas não coincidem");
            return;
        }

        confirmButton.setEnabled(false);
        ApiClient.get(this)
                .register(new ApiModels.RegisterRequest(name, birthDate, password))
                .enqueue(new Callback<ApiModels.UserResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiModels.UserResponse> call,
                                           @NonNull Response<ApiModels.UserResponse> response) {
                        if (isDestroyed()) {
                            return;
                        }
                        if (!response.isSuccessful()) {
                            confirmButton.setEnabled(true);
                            showApiErrors(response);
                            return;
                        }
                        LoginHelper.login(RegisterActivity.this, name, password, new LoginHelper.Result() {
                            @Override
                            public void onSuccess() {
                                toast("Cadastro confirmado com sucesso!");
                                Intent intent = new Intent(RegisterActivity.this, OutfitActivity.class);
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(intent);
                            }

                            @Override
                            public void onError(String message) {
                                confirmButton.setEnabled(true);
                                toast("Cadastro feito! Agora faça login.");
                                finish();
                            }
                        });
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiModels.UserResponse> call, @NonNull Throwable t) {
                        if (!isDestroyed()) {
                            confirmButton.setEnabled(true);
                            toast(ApiModels.NETWORK_ERROR);
                        }
                    }
                });
    }

    private void showApiErrors(Response<?> response) {
        Map<String, String> errors = ApiModels.errors(response);
        if (errors.isEmpty()) {
            toast("Não foi possível cadastrar. Tente novamente.");
            return;
        }
        for (Map.Entry<String, String> e : errors.entrySet()) {
            switch (e.getKey()) {
                case "username":
                    nameEditText.setError(e.getValue());
                    break;
                case "birthDate":
                    birthDateEditText.setError(e.getValue());
                    break;
                case "password":
                    passwordEditText.setError(e.getValue());
                    break;
                default:
                    if (response.code() == 409) {
                        nameEditText.setError(e.getValue());
                    }
                    break;
            }
        }
        toast(errors.values().iterator().next());
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}
