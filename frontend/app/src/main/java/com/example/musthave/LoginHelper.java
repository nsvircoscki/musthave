package com.example.musthave;

import android.app.Activity;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.musthave.data.SessionManager;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

final class LoginHelper {

    interface OnLoggedIn {
        void onLoggedIn();
    }

    private LoginHelper() {
    }

    static void tryLogin(Activity activity, EditText userField, EditText passwordField,
                         View button, OnLoggedIn onSuccess) {
        String username = userField.getText().toString().trim();
        String password = passwordField.getText().toString();

        if (username.isEmpty()) {
            userField.setError("Digite seu nome de usuário");
            return;
        }
        if (password.isEmpty()) {
            passwordField.setError("Digite sua senha");
            return;
        }

        button.setEnabled(false);
        login(activity, username, password, new Result() {
            @Override
            public void onSuccess() {
                button.setEnabled(true);
                passwordField.setText("");
                onSuccess.onLoggedIn();
            }

            @Override
            public void onError(String message) {
                button.setEnabled(true);
                Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    interface Result {
        void onSuccess();

        void onError(String message);
    }

    static void login(Activity activity, String username, String password, Result result) {
        ApiClient.get(activity)
                .login(new ApiModels.LoginRequest(username, password))
                .enqueue(new Callback<ApiModels.TokenResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiModels.TokenResponse> call,
                                           @NonNull Response<ApiModels.TokenResponse> response) {
                        if (activity.isDestroyed()) {
                            return;
                        }
                        if (!response.isSuccessful() || response.body() == null) {
                            result.onError(ApiModels.firstError(response, "Usuário ou senha incorretos"));
                            return;
                        }
                        loadProfile(activity, response.body().token, result);
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiModels.TokenResponse> call, @NonNull Throwable t) {
                        if (!activity.isDestroyed()) {
                            result.onError(ApiModels.NETWORK_ERROR);
                        }
                    }
                });
    }

    private static void loadProfile(Activity activity, String token, Result result) {
        ApiClient.get(activity)
                .me("Bearer " + token)
                .enqueue(new Callback<ApiModels.UserResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiModels.UserResponse> call,
                                           @NonNull Response<ApiModels.UserResponse> response) {
                        if (activity.isDestroyed()) {
                            return;
                        }
                        ApiModels.UserResponse user = response.body();
                        if (!response.isSuccessful() || user == null) {
                            result.onError("Não foi possível carregar seu perfil");
                            return;
                        }
                        SessionManager.login(activity, token, user.id, user.username, user.birthDate);
                        result.onSuccess();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiModels.UserResponse> call, @NonNull Throwable t) {
                        if (!activity.isDestroyed()) {
                            result.onError(ApiModels.NETWORK_ERROR);
                        }
                    }
                });
    }
}
