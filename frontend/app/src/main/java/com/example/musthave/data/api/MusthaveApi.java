package com.example.musthave.data.api;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Lista de todas as rotas do backend que o app usa.
 *
 * Isto é só uma interface: não tem código dentro dos métodos. O Retrofit lê as anotações
 * (@GET, @POST, o caminho, @Body...) e gera sozinho a implementação que faz a chamada HTTP.
 *
 * Cada método devolve um Call<T>: a chamada ainda não foi feita. Ela só acontece quando
 * alguém chama call.enqueue(callback), que roda em segundo plano e depois chama o
 * callback na thread da tela. O T é o tipo em que o JSON da resposta vai ser convertido.
 *
 * Call<Void> = a rota não devolve corpo (ex.: DELETE responde 204 No Content).
 *
 * As rotas que começam com api/me precisam do token. Ele é colocado automaticamente
 * pelo interceptor do ApiClient, então não aparece aqui.
 */
public interface MusthaveApi {

    // ===== Conta (CRUD do usuário) =====

    /** C: cadastro. Não precisa de token (a pessoa ainda não tem conta). */
    @POST("api/auth/register")
    Call<ApiModels.UserResponse> register(@Body ApiModels.RegisterRequest body);

    /** Login: troca usuário + senha por um token JWT. */
    @POST("api/auth/login")
    Call<ApiModels.TokenResponse> login(@Body ApiModels.LoginRequest body);

    /**
     * R: dados do perfil.
     * Logo depois do login o token ainda não foi salvo no celular, então o interceptor
     * não teria o que mandar. Por isso aqui o header vai escrito à mão (@Header).
     */
    @GET("api/me")
    Call<ApiModels.UserResponse> me(@Header("Authorization") String bearerToken);

    /** U: edita nome de usuário e data de nascimento. */
    @PUT("api/me")
    Call<ApiModels.UserResponse> updateMe(@Body ApiModels.UpdateProfileRequest body);

    /** D: exclui a conta. O banco apaga junto os pedidos e os favoritos. */
    @DELETE("api/me")
    Call<Void> deleteMe();

    // ===== Roupas =====

    /** @Query vira "?category=TOP" no fim da URL. */
    @GET("api/clothes")
    Call<List<ApiModels.ClothingResponse>> clothes(@Query("category") String category);

    // ===== Favoritos (C, R e D: um favorito não tem o que editar) =====

    @GET("api/me/saved")
    Call<List<ApiModels.ClothingResponse>> savedItems();

    /** 200 se a roupa está nos favoritos, 404 se não está. */
    @GET("api/me/saved/{clothingId}")
    Call<ApiModels.ClothingResponse> savedItem(@Path("clothingId") long clothingId);

    /** @Path troca o {clothingId} da URL pelo valor do parâmetro: api/me/saved/12 */
    @POST("api/me/saved/{clothingId}")
    Call<Void> saveItem(@Path("clothingId") long clothingId);

    @DELETE("api/me/saved/{clothingId}")
    Call<Void> removeSavedItem(@Path("clothingId") long clothingId);

    // ===== Pedidos (compra fictícia) =====

    /** C: finalizar compra. */
    @POST("api/me/orders")
    Call<ApiModels.OrderResponse> createOrder(@Body ApiModels.OrderRequest body);

    /** R: tela "Meus pedidos". */
    @GET("api/me/orders")
    Call<List<ApiModels.OrderResponse>> orders();

    /** R: tela de rastreio de um pedido. */
    @GET("api/me/orders/{id}")
    Call<ApiModels.OrderResponse> order(@Path("id") long id);

    /** D: cancelar. A API responde 409 se o pedido já foi enviado. */
    @DELETE("api/me/orders/{id}")
    Call<Void> cancelOrder(@Path("id") long id);
}
