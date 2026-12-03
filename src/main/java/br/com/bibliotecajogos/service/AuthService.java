package br.com.bibliotecajogos.service;

import br.com.bibliotecajogos.dao.UsuarioDao;
import br.com.bibliotecajogos.exception.ConflitoException;
import br.com.bibliotecajogos.exception.NaoAutorizadoException;
import br.com.bibliotecajogos.model.LoginRequest;
import br.com.bibliotecajogos.model.LoginResponse;
import br.com.bibliotecajogos.model.RegistroRequest;
import br.com.bibliotecajogos.model.Usuario;
import br.com.bibliotecajogos.security.JwtService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioDao usuarioDao;
    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(UsuarioDao usuarioDao, UsuarioService usuarioService, JwtService jwtService) {
        this.usuarioDao = usuarioDao;
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    /** Cria um usuário com senha (guardada como hash BCrypt, nunca em texto puro). */
    @Transactional
    public Usuario registrar(RegistroRequest request) {
        String email = request.email().trim().toLowerCase();
        if (usuarioDao.findByEmail(email).isPresent()) {
            throw new ConflitoException("Já existe um usuário com o e-mail '" + email + "'");
        }
        Long id = usuarioDao.insert(new Usuario(null, request.nome().trim(), email, null),
                encoder.encode(request.senha()));
        return usuarioService.buscar(id);
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        Usuario usuario = usuarioDao.findByEmail(email)
                .orElseThrow(() -> new NaoAutorizadoException("E-mail ou senha inválidos"));
        String hash = usuarioDao.findSenhaHashByEmail(email).orElse(null);
        if (hash == null || !encoder.matches(request.senha(), hash)) {
            throw new NaoAutorizadoException("E-mail ou senha inválidos");
        }
        return new LoginResponse(jwtService.gerar(usuario), "Bearer", jwtService.getExpiracaoSegundos(), usuario);
    }

    /** Valida o token e confirma que o usuário ainda existe. */
    public Long autenticar(String token) {
        Long id = jwtService.validar(token);
        if (usuarioDao.findById(id).isEmpty()) {
            throw new NaoAutorizadoException("O usuário deste token não existe mais");
        }
        return id;
    }
}
