package br.com.mvc.config;

/**
 * Configuracao do acesso a API.
 */
public class ApiConfig {

    private static final String URL_PADRAO = "http://localhost:8080/api";

    private ApiConfig() {
    }

    /**
     * URL base da API, lida da variavel de ambiente API_URL.
     */
    public static String getUrlBase() {
        return lerVariavel("API_URL", URL_PADRAO);
    }

    /**
     * Login da API, lido da variavel de ambiente API_LOGIN.
     */
    public static String getLogin() {
        return lerVariavel("API_LOGIN", "admin");
    }

    /**
     * Senha da API, lida da variavel de ambiente API_SENHA.
     */
    public static String getSenha() {
        return lerVariavel("API_SENHA", "admin123");
    }

    private static String lerVariavel(String nome, String padrao) {
        String valor = System.getenv(nome);
        if (valor == null || valor.isBlank()) {
            return padrao;
        }
        return valor;
    }
}
