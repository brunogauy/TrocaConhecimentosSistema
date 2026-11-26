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
        String url = System.getenv("API_URL");
        if (url == null || url.isBlank()) {
            return URL_PADRAO;
        }
        return url;
    }
}
