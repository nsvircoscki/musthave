package com.example.musthave.data.api;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Response;

/**
 * As classes que representam o JSON trocado com a API.
 *
 * O Gson liga JSON e Java pelo NOME do campo: { "username": "ana" } preenche o campo
 * "username". Por isso os nomes aqui são iguais aos dos records do backend (pacote dto).
 *
 * - "Request" = o que o app ENVIA (corpo do POST/PUT).
 * - "Response" = o que a API DEVOLVE.
 */
public final class ApiModels {

    private ApiModels() {
    }

    // ===== Conta =====

    /** POST api/auth/register → {"username":"ana","birthDate":"25/03/2004","password":"123456"} */
    public static class RegisterRequest {
        final String username;
        /** dd/MM/yyyy: o backend tem @JsonFormat com esse mesmo formato. */
        final String birthDate;
        final String password;

        public RegisterRequest(String username, String birthDate, String password) {
            this.username = username;
            this.birthDate = birthDate;
            this.password = password;
        }
    }

    public static class LoginRequest {
        final String username;
        final String password;

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    /** Resposta do login: o token que vai em "Authorization: Bearer ..." nas próximas chamadas. */
    public static class TokenResponse {
        public String token;
    }

    /** PUT api/me → mesmos campos do cadastro, menos a senha. */
    public static class UpdateProfileRequest {
        final String username;
        final String birthDate;

        public UpdateProfileRequest(String username, String birthDate) {
            this.username = username;
            this.birthDate = birthDate;
        }
    }

    /** Perfil. A senha nunca vem: o backend não a devolve de propósito. */
    public static class UserResponse {
        public long id;
        public String username;
        public String birthDate;
        public String photoUrl;
    }

    // ===== Roupas =====

    /**
     * Uma roupa. BigDecimal no preço porque double erra contas com dinheiro
     * (0.1 + 0.2 dá 0.30000000000000004).
     */
    public static class ClothingResponse {
        public long id;
        public String category;
        public String name;
        public String brand;
        public BigDecimal price;
        public String currency;
        public String imageUrl;
        public String productUrl;
    }

    // ===== Pedidos =====

    /** POST api/me/orders → {"items":[{"clothingId":12,"quantity":2}]} */
    public static class OrderRequest {
        final List<OrderItem> items;

        public OrderRequest(List<OrderItem> items) {
            this.items = items;
        }
    }

    public static class OrderItem {
        final long clothingId;
        final int quantity;

        public OrderItem(long clothingId, int quantity) {
            this.clothingId = clothingId;
            this.quantity = quantity;
        }
    }

    public static class OrderResponse {
        public long id;
        /** Data e hora do pedido no horário do servidor, ex.: "2026-12-02T23:24:22.30". */
        public String createdAt;
        public List<OrderLine> items;
    }

    /**
     * Uma peça do pedido. Nome, preço e imagem são uma CÓPIA de quando a compra foi feita:
     * se a loja mudar o preço depois, o pedido antigo continua com o preço pago.
     * clothingId é Long (e não long) porque pode vir null se a roupa sair do catálogo.
     */
    public static class OrderLine {
        public Long clothingId;
        public String name;
        public BigDecimal price;
        public String currency;
        public String imageUrl;
        public int quantity;
    }

    // ===== Erros =====

    public static final String NETWORK_ERROR =
            "Sem conexão com o servidor. Confira se a API está rodando.";

    /**
     * Quando dá erro (status 4xx/5xx), o Retrofit não preenche response.body().
     * O JSON do erro fica em response.errorBody(). O backend manda dois formatos:
     * - { "message": "Esse nome de usuário já está em uso" } (409, 404, 401...)
     * - { "username": "Use só letras...", "birthDate": "..." } (400, um erro por campo)
     * Os dois cabem num Map de texto → texto. Devolve um mapa vazio se não der para ler.
     */
    public static Map<String, String> errors(Response<?> response) {
        try (ResponseBody body = response.errorBody()) {
            if (body != null) {
                // TypeToken: jeito do Gson de saber o tipo completo "Map<String, String>"
                Map<String, String> map = new Gson().fromJson(body.charStream(),
                        new TypeToken<Map<String, String>>() { }.getType());
                if (map != null) {
                    return map;
                }
            }
        } catch (Exception ignored) {
            // corpo vazio ou que não é JSON: cai no mapa vazio abaixo
        }
        return Map.of();
    }

    /** A primeira mensagem de erro da resposta, ou o texto padrão se não houver nenhuma. */
    public static String firstError(Response<?> response, String fallback) {
        Map<String, String> map = errors(response);
        return map.isEmpty() ? fallback : map.values().iterator().next();
    }
}
