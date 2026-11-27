package br.com.api.controller;

import br.com.api.model.Login;
import br.com.api.service.LoginService;
import com.google.gson.JsonParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Controller REST de Login.
 */
@WebServlet("/api/login")
public class LoginServlet extends BaseServlet {

    private final LoginService loginService = new LoginService();

    /**
     * POST /api/login recebe login e senha e devolve o token.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Login dados = this.lerJson(req, Login.class);
            String token = this.loginService.autenticar(dados);
            if (token == null) {
                this.responderErro(resp, HttpServletResponse.SC_UNAUTHORIZED, "Login ou senha invalidos.");
                return;
            }
            this.responder(resp, HttpServletResponse.SC_OK, Map.of("token", token));
        } catch (JsonParseException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON invalido.");
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }
}
