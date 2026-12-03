package br.com.bibliotecajogos.security;

import br.com.bibliotecajogos.exception.NaoAutorizadoException;
import br.com.bibliotecajogos.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/** Exige o cabeçalho "Authorization: Bearer <token>" nas rotas protegidas. */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private final AuthService authService;

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String cabecalho = request.getHeader("Authorization");
        if (cabecalho == null || !cabecalho.startsWith("Bearer ")) {
            throw new NaoAutorizadoException(
                    "Token não informado. Faça login em /api/auth/login e envie o cabeçalho Authorization: Bearer <token>");
        }
        Long usuarioId = authService.autenticar(cabecalho.substring(7).trim());
        request.setAttribute("usuarioId", usuarioId);
        return true;
    }
}
