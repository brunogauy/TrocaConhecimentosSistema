package br.com.api.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;

import java.time.Duration;
import java.time.Instant;

/**
 * SERVICE do token JWT: gera e valida.
 */
public class TokenService {

    private static final String SEGREDO_PADRAO = "segredo-troca-api";
    private static final String EMISSOR = "troca-api";
    private static final Duration VALIDADE = Duration.ofHours(2);

    private final Algorithm algoritmo;

    public TokenService() {
        String segredo = System.getenv("JWT_SECRET");
        if (segredo == null || segredo.isBlank()) {
            segredo = SEGREDO_PADRAO;
        }
        this.algoritmo = Algorithm.HMAC256(segredo);
    }

    /**
     * Gera um token assinado com o login e validade de 2 horas.
     */
    public String gerar(String login) {
        return JWT.create()
                .withIssuer(EMISSOR)
                .withClaim("login", login)
                .withExpiresAt(Instant.now().plus(VALIDADE))
                .sign(this.algoritmo);
    }

    /**
     * Confere assinatura, emissor e expiracao do token.
     */
    public boolean validar(String token) {
        try {
            JWT.require(this.algoritmo)
                    .withIssuer(EMISSOR)
                    .build()
                    .verify(token);
            return true;
        } catch (JWTVerificationException e) {
            return false;
        }
    }
}
