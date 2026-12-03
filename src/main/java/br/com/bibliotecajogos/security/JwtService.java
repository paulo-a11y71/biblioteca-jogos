package br.com.bibliotecajogos.security;

import br.com.bibliotecajogos.exception.NaoAutorizadoException;
import br.com.bibliotecajogos.model.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Gera e valida tokens JWT (assinados com HMAC-SHA256). */
@Service
public class JwtService {

    private final Algorithm algorithm;
    private final long expiracaoSegundos;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiracao-segundos:7200}") long expiracaoSegundos) {
        this.algorithm = Algorithm.HMAC256(secret);
        this.expiracaoSegundos = expiracaoSegundos;
    }

    public long getExpiracaoSegundos() {
        return expiracaoSegundos;
    }

    public String gerar(Usuario usuario) {
        Instant agora = Instant.now();
        return JWT.create()
                .withSubject(String.valueOf(usuario.id()))
                .withClaim("nome", usuario.nome())
                .withClaim("email", usuario.email())
                .withIssuedAt(Date.from(agora))
                .withExpiresAt(Date.from(agora.plusSeconds(expiracaoSegundos)))
                .sign(algorithm);
    }

    /** Devolve o id do usuário dono do token ou lança 401. */
    public Long validar(String token) {
        try {
            return Long.valueOf(JWT.require(algorithm).build().verify(token).getSubject());
        } catch (JWTVerificationException | NumberFormatException e) {
            throw new NaoAutorizadoException("Token inválido ou expirado. Faça login novamente.");
        }
    }
}
