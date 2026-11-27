package br.com.bibliotecajogos.service;

import br.com.bibliotecajogos.dao.UsuarioDao;
import br.com.bibliotecajogos.exception.ConflitoException;
import br.com.bibliotecajogos.exception.RecursoNaoEncontradoException;
import br.com.bibliotecajogos.model.Usuario;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioDao usuarioDao;

    public UsuarioService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    public List<Usuario> listar() {
        return usuarioDao.findAll();
    }

    public Usuario buscar(Long id) {
        return usuarioDao.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado: id " + id));
    }

    @Transactional
    public Usuario criar(Usuario usuario) {
        String email = usuario.email().trim().toLowerCase();
        if (usuarioDao.findByEmail(email).isPresent()) {
            throw new ConflitoException("Já existe um usuário com o e-mail '" + email + "'");
        }
        Long id = usuarioDao.insert(new Usuario(null, usuario.nome().trim(), email, null));
        return buscar(id);
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario usuario) {
        buscar(id);
        String email = usuario.email().trim().toLowerCase();
        usuarioDao.findByEmail(email).ifPresent(existente -> {
            if (!existente.id().equals(id)) {
                throw new ConflitoException("Já existe um usuário com o e-mail '" + email + "'");
            }
        });
        usuarioDao.update(id, new Usuario(id, usuario.nome().trim(), email, null));
        return buscar(id);
    }

    @Transactional
    public void excluir(Long id) {
        buscar(id);
        usuarioDao.delete(id); // biblioteca e avaliações do usuário são removidas em cascata
    }
}
