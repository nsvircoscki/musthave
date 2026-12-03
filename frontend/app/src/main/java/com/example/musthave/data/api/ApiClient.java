package com.example.musthave.data.api;

import android.content.Context;
import android.os.Build;

import com.example.musthave.data.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Monta o cliente HTTP que conversa com a API. Peças envolvidas:
 * - OkHttp: a biblioteca que de fato abre a conexão e envia/recebe os bytes.
 * - Retrofit: transforma a interface MusthaveApi em chamadas do OkHttp.
 * - Gson: converte objetos Java em JSON (para enviar) e JSON em objetos (ao receber).
 *
 * É um "singleton": o cliente é criado uma vez só e reaproveitado pelo app inteiro,
 * porque criar um novo a cada chamada gastaria memória e conexões à toa.
 */
public final class ApiClient {

    /**
     * Endereço da API (o backend Spring Boot rodando na porta 8080 do seu PC).
     * O app escolhe sozinho:
     * - Emulador: http://10.0.2.2:8080/ (10.0.2.2 é o "localhost" do PC visto de dentro do emulador).
     * - Celular: http://localhost:8080/ + rodar "adb reverse tcp:8080 tcp:8080" no PC. Esse comando
     *   faz o localhost do celular ser redirecionado para o PC. Rode de novo sempre que reconectar.
     * HTTP sem "s" só funciona porque o res/xml/network_security_config.xml libera esses endereços.
     */
    public static final String BASE_URL = isEmulator() ? "http://10.0.2.2:8080/" : "http://localhost:8080/";

    /** Os emuladores do Android Studio se identificam com estes nomes de hardware/aparelho. */
    private static boolean isEmulator() {
        return Build.HARDWARE.contains("ranchu")
                || Build.HARDWARE.contains("goldfish")
                || Build.FINGERPRINT.startsWith("generic")
                || Build.PRODUCT.contains("sdk");
    }

    private static MusthaveApi api;

    private ApiClient() {
    }

    // synchronized: se duas telas pedirem o cliente ao mesmo tempo, só uma cria
    public static synchronized MusthaveApi get(Context context) {
        if (api == null) {
            // getApplicationContext: o contexto do app inteiro. Guardar uma Activity aqui
            // a manteria na memória mesmo depois de fechada (vazamento de memória).
            Context appContext = context.getApplicationContext();
            OkHttpClient http = new OkHttpClient.Builder()
                    // quanto tempo esperar antes de desistir (API desligada, rede lenta...)
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    // Interceptor: um código que roda antes de TODA requisição sair.
                    // Aqui ele coloca "Authorization: Bearer <token>" quando a pessoa está logada,
                    // e assim nenhuma tela precisa lembrar de mandar o token.
                    .addInterceptor(chain -> {
                        Request request = chain.request();
                        String token = SessionManager.token(appContext);
                        if (token != null && request.header("Authorization") == null) {
                            request = request.newBuilder()
                                    .header("Authorization", "Bearer " + token)
                                    .build();
                        }
                        return chain.proceed(request);
                    })
                    .build();
            api = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(http)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(MusthaveApi.class);
        }
        return api;
    }
}
