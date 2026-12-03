package com.example.musthave.data.api;

import android.app.Activity;
import android.widget.Toast;

import androidx.annotation.NonNull;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Callback "pronto" para as telas. O Callback do Retrofit tem dois métodos:
 * - onResponse: o servidor respondeu. Pode ser sucesso (2xx) OU erro (4xx/5xx)!
 * - onFailure: nem chegou resposta (sem internet, API desligada, timeout).
 *
 * Toda tela precisaria repetir as mesmas checagens, então elas ficam aqui:
 * 1. Se a tela já foi fechada quando a resposta chegou, ignora (mexer numa tela
 *    destruída faz o app fechar com erro).
 * 2. Sucesso → onSuccess(corpo). Erro → onError(status, mensagem que a API mandou).
 *
 * Uso:
 *   ApiClient.get(this).savedItems().enqueue(new ApiCallback<>(this) {
 *       protected void onSuccess(List<ClothingResponse> lista) { ... }
 *   });
 *
 * @param <T> o tipo do corpo da resposta (Void quando a rota não devolve nada)
 */
public abstract class ApiCallback<T> implements Callback<T> {

    /** Status usado em onError quando nem houve resposta do servidor. */
    public static final int NO_CONNECTION = 0;

    private final Activity activity;
    private Map<String, String> errors = Map.of();

    protected ApiCallback(Activity activity) {
        this.activity = activity;
    }

    /** Deu certo. body pode ser null em rotas que não devolvem corpo (204). */
    protected abstract void onSuccess(T body);

    /**
     * Deu errado. Por padrão mostra a mensagem num Toast; a tela pode sobrescrever
     * para tratar um status específico (ex.: 404 no favorito = "não está salvo").
     */
    protected void onError(int status, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }

    @Override
    public final void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
        if (isGone()) {
            return;
        }
        if (response.isSuccessful()) {
            onSuccess(response.body());
        } else {
            // o errorBody só pode ser lido UMA vez, então guardamos o mapa antes de usar
            errors = ApiModels.errors(response);
            String message = errors.isEmpty()
                    ? "Algo deu errado (erro " + response.code() + ")"
                    : errors.values().iterator().next();
            onError(response.code(), message);
        }
    }

    /**
     * Todos os erros da última resposta, ex.: {"username": "Use só letras...", "birthDate": "..."}.
     * Útil no erro 400 (validação) para mostrar cada mensagem embaixo do campo certo.
     */
    protected Map<String, String> fieldErrors() {
        return errors;
    }

    @Override
    public final void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
        if (!isGone()) {
            onError(NO_CONNECTION, ApiModels.NETWORK_ERROR);
        }
    }

    private boolean isGone() {
        return activity.isFinishing() || activity.isDestroyed();
    }
}
