package br.com.api.service;

import br.com.api.model.Login;

/**
 * SERVICE de Login: confere as credenciais e devolve o token.
 */
public class LoginService {

    private final TokenService tokenService = new TokenService();

    /**
     * Retorna o token quando as credenciais conferem e null quando estao erradas.
     * Campos vazios geram IllegalArgumentException.
     */
    public String autenticar(Login dados) {
        if (dados == null || this.vazio(dados.getLogin()) || this.vazio(dados.getSenha())) {
            throw new IllegalArgumentException("Login e senha sao obrigatorios.");
        }

        String login = this.lerVariavel("API_LOGIN", "admin");
        String senha = this.lerVariavel("API_SENHA", "admin123");
        if (!login.equals(dados.getLogin()) || !senha.equals(dados.getSenha())) {
            return null;
        }
        return this.tokenService.gerar(login);
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }

    private String lerVariavel(String nome, String padrao) {
        String valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            return padrao;
        }
        return valor;
    }
}
