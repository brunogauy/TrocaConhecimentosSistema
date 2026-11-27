package br.com.api.filter;

import br.com.api.service.TokenService;
import com.google.gson.Gson;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/**
 * Exige um token valido em todas as rotas da API, menos no login.
 */
@WebFilter("/api/*")
public class AutenticacaoFilter implements Filter {

    private static final String ROTA_LOGIN = "/api/login";
    private static final String PREFIXO = "Bearer ";

    private final TokenService tokenService = new TokenService();
    private final Gson gson = new Gson();

    /**
     * Libera o login e as requisicoes com token valido. As demais recebem 401.
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        if (ROTA_LOGIN.equals(req.getServletPath()) || this.temTokenValido(req)) {
            chain.doFilter(request, response);
            return;
        }

        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(this.gson.toJson(Map.of("erro", "Token ausente ou invalido.")));
    }

    private boolean temTokenValido(HttpServletRequest req) {
        String cabecalho = req.getHeader("Authorization");
        if (cabecalho == null || !cabecalho.startsWith(PREFIXO)) {
            return false;
        }
        return this.tokenService.validar(cabecalho.substring(PREFIXO.length()));
    }
}
