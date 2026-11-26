package br.com.mvc.dao;

import br.com.mvc.config.ApiConfig;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Classe base dos DAOs que acessam a API REST enviando e recebendo JSON.
 */
public class ApiDAO {

    private static final int NAO_ENCONTRADO = 404;
    private static final int REQUISICAO_INVALIDA = 400;

    private static final HttpClient CLIENTE = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private final Gson gson = new Gson();

    /**
     * GET que converte o JSON da resposta para o tipo informado.
     */
    protected <T> T get(String caminho, Type tipo) {
        HttpResponse<String> resposta = this.enviar("GET", caminho, null);
        this.validar(resposta);
        return this.gson.fromJson(resposta.body(), tipo);
    }

    /**
     * GET por id. Retorna null quando a API responde 404.
     */
    protected <T> T get(String caminho, Long id, Class<T> classe) {
        HttpResponse<String> resposta = this.enviar("GET", caminho + "/" + id, null);
        if (resposta.statusCode() == NAO_ENCONTRADO) {
            return null;
        }
        this.validar(resposta);
        return this.gson.fromJson(resposta.body(), classe);
    }

    /**
     * POST com o objeto convertido para JSON.
     */
    protected void post(String caminho, Object corpo) {
        this.validar(this.enviar("POST", caminho, corpo));
    }

    /**
     * PUT com o objeto convertido para JSON.
     */
    protected void put(String caminho, Object corpo) {
        this.validar(this.enviar("PUT", caminho, corpo));
    }

    /**
     * DELETE no caminho informado.
     */
    protected void delete(String caminho) {
        this.validar(this.enviar("DELETE", caminho, null));
    }

    private HttpResponse<String> enviar(String metodo, String caminho, Object corpo) {
        HttpRequest.BodyPublisher publicador = HttpRequest.BodyPublishers.noBody();
        if (corpo != null) {
            publicador = HttpRequest.BodyPublishers.ofString(this.gson.toJson(corpo), StandardCharsets.UTF_8);
        }

        HttpRequest requisicao = HttpRequest.newBuilder(URI.create(ApiConfig.getUrlBase() + caminho))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json; charset=UTF-8")
                .method(metodo, publicador)
                .build();

        try {
            return CLIENTE.send(requisicao, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao acessar a API.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Acesso a API interrompido.", e);
        }
    }

    /**
     * Respostas 400 e 404 com o campo "erro" viram IllegalArgumentException, tratada pelos Servlets.
     */
    private void validar(HttpResponse<String> resposta) {
        int status = resposta.statusCode();
        if (status >= 200 && status < 300) {
            return;
        }
        if (status == REQUISICAO_INVALIDA || status == NAO_ENCONTRADO) {
            String mensagem = this.lerErro(resposta.body());
            if (mensagem != null) {
                throw new IllegalArgumentException(mensagem);
            }
        }
        throw new RuntimeException("Erro na API. Status " + status + ".");
    }

    private String lerErro(String corpo) {
        try {
            JsonElement json = JsonParser.parseString(corpo);
            if (json.isJsonObject() && json.getAsJsonObject().has("erro")) {
                return json.getAsJsonObject().get("erro").getAsString();
            }
        } catch (JsonParseException e) {
            return null;
        }
        return null;
    }
}
