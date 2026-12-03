package br.com.bibliotecajogos.controller;

import br.com.bibliotecajogos.model.LoginRequest;
import br.com.bibliotecajogos.model.LoginResponse;
import br.com.bibliotecajogos.model.RegistroRequest;
import br.com.bibliotecajogos.model.Usuario;
import br.com.bibliotecajogos.service.AuthService;
import br.com.bibliotecajogos.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    public AuthController(AuthService authService, UsuarioService usuarioService) {
        this.authService = authService;
        this.usuarioService = usuarioService;
    }

    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Devolve o usuário dono do token enviado. */
    @GetMapping("/me")
    public Usuario me(@RequestAttribute("usuarioId") Long usuarioId) {
        return usuarioService.buscar(usuarioId);
    }
}
