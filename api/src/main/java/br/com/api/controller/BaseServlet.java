package br.com.api.controller;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Base dos controllers REST.
 * So helpers de JSON: ler o corpo, escrever a resposta e pegar o id da URL.
 * Regra de negocio fica no Service.
 */
public abstract class BaseServlet extends HttpServlet {

    protected final Gson gson = new Gson();

    /**
     * Pega o id do caminho, ex: /api/habilidades/3 -> 3.
     * Retorna null quando a URL nao tem id.
     */
    protected Long extrairId(HttpServletRequest req) {
        String caminho = req.getPathInfo();
        if (caminho == null || caminho.equals("/")) {
            return null;
        }
        try {
            return Long.valueOf(caminho.substring(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Id invalido.");
        }
    }

    /**
     * Converte o corpo JSON da requisicao para o objeto da classe informada.
     */
    protected <T> T lerJson(HttpServletRequest req, Class<T> classe) throws IOException {
        req.setCharacterEncoding("UTF-8");
        return this.gson.fromJson(req.getReader(), classe);
    }

    /**
     * Escreve o objeto como JSON na resposta com o status informado.
     */
    protected void responder(HttpServletResponse resp, int status, Object objeto) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(this.gson.toJson(objeto));
    }

    /**
     * Responde um erro no formato {"erro": "mensagem"}.
     */
    protected void responderErro(HttpServletResponse resp, int status, String mensagem) throws IOException {
        this.responder(resp, status, Map.of("erro", mensagem));
    }
}
