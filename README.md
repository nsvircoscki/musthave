# MustHave

App Android para montar looks: você desliza bonés, partes de cima, calças e tênis de marcas de
streetwear, curte as peças favoritas e faz uma compra fictícia, com pedido e rastreio.

```
MustHave/
├── frontend/   app Android (Java)
└── backend/    API REST (Spring Boot + PostgreSQL)
```

| Parte | Tecnologias |
|---|---|
| App | Java, Retrofit (chamadas HTTP), Glide (imagens), ViewPager2 |
| API | Java 25, Spring Boot 4, Spring Security com token JWT, Spring Data JPA |
| Banco | PostgreSQL 17 no Docker, tabelas criadas pelo Flyway |

---

## O que precisa estar instalado

- **Docker Desktop**, que roda o banco e a API. Abra o Docker antes de começar.
- **Android Studio**, que roda o app.
- **Git**, para clonar o projeto.

Você **não** precisa instalar Java, Maven nem PostgreSQL: o Docker cuida disso.

---

## Passo 1: subir o banco e a API

```bash
git clone https://github.com/nsvircoscki/musthave.git
cd musthave/backend
docker compose up -d --build
```

Na primeira vez demora alguns minutos, porque o Docker baixa o Java e as dependências.
Depois disso, a API:

1. espera o banco ficar pronto;
2. cria as tabelas sozinha (as migrations em `backend/src/main/resources/db/migration`);
3. importa as roupas das lojas, o que leva mais ou menos 1 minuto e **precisa de internet**.

Para conferir se está funcionando, abra no navegador:
<http://localhost:8080/api/clothes?category=TOP>.
Se aparecer uma lista em JSON, está tudo certo.

> **Não precisa configurar o `application.properties`.** Todos os valores têm um padrão que já
> combina com o `docker-compose.yml` (banco `musthave`, usuário `musthave`, senha `musthave`).
> Para mudar algum, use variáveis de ambiente: `DB_URL`, `DB_USER`, `DB_PASSWORD` e `JWT_SECRET`.

---

## Passo 2: rodar o app

1. No Android Studio: **File > Open** e escolha a pasta **`frontend`**.
   Não abra a raiz `musthave` nem a pasta `frontend/app`, senão o Gradle não encontra o projeto.
2. Espere o **Gradle Sync** terminar (barra de progresso embaixo).
3. Escolha um emulador ou celular no topo e clique em ▶ (ou Shift+F10).

### No emulador
Funciona direto. O app percebe que está no emulador e usa o endereço `10.0.2.2`,
que é o "localhost" do PC visto de dentro do emulador.

### No celular de verdade
Com a depuração USB (ou por Wi-Fi) ligada, rode no PC:

```bash
adb reverse tcp:8080 tcp:8080
```

Isso faz o `localhost:8080` do celular apontar para o PC. **Rode de novo sempre que o celular
reconectar.** Se o app mostrar "Sem conexão com a API", quase sempre é isso.

> O `adb` fica em `%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe` no Windows.

### Primeiro uso
Toque em **Cadastrar**, crie uma conta e entre. Não existe usuário pronto.

---

## O que o app faz (CRUD)

| Dado | Criar | Ler | Atualizar | Excluir |
|---|---|---|---|---|
| Conta | Cadastro | Perfil | Editar perfil | Excluir conta |
| Favoritos | Curtir (dois toques) ou "Salvar" | Tela de favoritos (coração) | — | Tirar o "Salvo" |
| Pedidos | Finalizar compra | Meus pedidos e rastreio | Só pela API | Cancelar pedido |

- Um favorito não tem o que atualizar: ou a roupa está salva, ou não está.
- O status do pedido é fictício e anda com o tempo: Confirmado → Separando (1 min) → Enviado (5 min) → Entregue (30 min).
  Depois de enviado, o pedido não pode mais ser cancelado nem alterado (a API responde 409).
- O carrinho fica só no celular até você finalizar a compra.

---

## Rotas da API

As rotas com 🔒 precisam do header `Authorization: Bearer <token>`. O token vem do login.

| Método | Rota | O que faz |
|---|---|---|
| POST | `/api/auth/register` | cadastro `{ "username", "birthDate": "dd/MM/yyyy", "password" }` |
| POST | `/api/auth/login` | login `{ "username", "password" }` → `{ "token" }` |
| GET | `/api/clothes?category=TOP` | roupas por categoria: `HAT`, `TOP`, `PANTS`, `SHOES` |
| GET 🔒 | `/api/me` | dados do perfil |
| PUT 🔒 | `/api/me` | editar `{ "username", "birthDate" }` |
| DELETE 🔒 | `/api/me` | excluir a conta (apaga junto os pedidos e os favoritos) |
| GET 🔒 | `/api/me/saved` | listar favoritos |
| GET 🔒 | `/api/me/saved/{clothingId}` | confere se a roupa está salva (200 ou 404) |
| POST 🔒 | `/api/me/saved/{clothingId}` | salvar nos favoritos |
| DELETE 🔒 | `/api/me/saved/{clothingId}` | tirar dos favoritos |
| POST 🔒 | `/api/me/orders` | finalizar compra `{ "items": [{ "clothingId": 12, "quantity": 1 }] }` |
| GET 🔒 | `/api/me/orders` | listar pedidos |
| GET 🔒 | `/api/me/orders/{id}` | um pedido |
| PUT 🔒 | `/api/me/orders/{id}` | trocar os itens (antes de ser enviado) |
| DELETE 🔒 | `/api/me/orders/{id}` | cancelar (antes de ser enviado) |

---

## Banco de dados

O banco **não** vai para o Git como arquivo. O que vai é a receita para criá-lo:

- `backend/docker-compose.yml`: sobe o PostgreSQL.
- `backend/src/main/resources/db/migration/V*.sql`: as tabelas. O Flyway roda cada arquivo
  uma vez, em ordem. Regra: **nunca edite uma migration que já rodou**; crie uma nova (`V5__...sql`).

Para olhar os dados direto no banco:

```bash
docker exec -it musthave-db psql -U musthave -d musthave
\dt                       -- lista as tabelas
select * from users;      -- (sair: \q)
```

---

## Comandos úteis (dentro de `backend/`)

| Para... | Comando |
|---|---|
| subir tudo | `docker compose up -d --build` |
| ver o log da API | `docker compose logs -f api` |
| parar (os dados ficam guardados) | `docker compose down` |
| apagar o banco e começar do zero | `docker compose down -v` |
| subir só o banco (para rodar a API pelo IntelliJ) | `docker compose up -d db` e depois `.\mvnw spring-boot:run` |

---

## Problemas comuns

| Sintoma | Solução |
|---|---|
| `port is already allocated` (5432 ou 8080) | Outro programa usa a porta: outro Postgres ou a API rodando pelo IntelliJ. Feche e rode de novo. |
| `Task 'prepareKotlinBuildScriptModel' not found` | Você abriu a pasta errada no Android Studio. Abra **`frontend`**. |
| ▶ / Shift+F10 não faz nada | O Gradle Sync falhou ou não tem aparelho selecionado no topo. |
| App: "Sem conexão com a API" | No celular, rode `adb reverse tcp:8080 tcp:8080`. Confira se o link do Passo 1 abre no navegador. |
| Lista de roupas vazia | A importação precisa de internet. Veja `docker compose logs api`. |
