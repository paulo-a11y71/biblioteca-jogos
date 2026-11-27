package br.com.bibliotecajogos.service;

import br.com.bibliotecajogos.dao.BibliotecaDao;
import br.com.bibliotecajogos.exception.ConflitoException;
import br.com.bibliotecajogos.exception.RecursoNaoEncontradoException;
import br.com.bibliotecajogos.exception.RegraNegocioException;
import br.com.bibliotecajogos.model.AtualizarBibliotecaRequest;
import br.com.bibliotecajogos.model.BibliotecaItem;
import br.com.bibliotecajogos.model.StatusJogo;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BibliotecaService {

    private final BibliotecaDao bibliotecaDao;
    private final UsuarioService usuarioService;
    private final JogoService jogoService;

    public BibliotecaService(BibliotecaDao bibliotecaDao, UsuarioService usuarioService, JogoService jogoService) {
        this.bibliotecaDao = bibliotecaDao;
        this.usuarioService = usuarioService;
        this.jogoService = jogoService;
    }

    public List<BibliotecaItem> listarPorUsuario(Long usuarioId, StatusJogo status) {
        usuarioService.buscar(usuarioId);
        return bibliotecaDao.findByUsuario(usuarioId, status);
    }

    public BibliotecaItem buscar(Long id) {
        return bibliotecaDao.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item da biblioteca não encontrado: id " + id));
    }

    @Transactional
    public BibliotecaItem adicionar(BibliotecaItem request) {
        usuarioService.buscar(request.usuarioId());
        jogoService.buscar(request.jogoId());

        if (bibliotecaDao.findByUsuarioAndJogo(request.usuarioId(), request.jogoId()).isPresent()) {
            throw new ConflitoException("Este jogo já está na biblioteca do usuário");
        }

        Double horas = request.horasJogadas() == null ? 0.0 : request.horasJogadas();
        validarStatusEHoras(request.status(), horas);

        Long id = bibliotecaDao.insert(request.usuarioId(), request.jogoId(), request.status(), horas);
        return buscar(id);
    }

    @Transactional
    public BibliotecaItem atualizar(Long id, AtualizarBibliotecaRequest request) {
        buscar(id);
        Double horas = request.horasJogadas() == null ? 0.0 : request.horasJogadas();
        validarStatusEHoras(request.status(), horas);
        bibliotecaDao.update(id, request.status(), horas);
        return buscar(id);
    }

    @Transactional
    public void remover(Long id) {
        buscar(id);
        bibliotecaDao.delete(id);
    }

    /** Regra: um jogo que o usuário "quer jogar" ainda não pode ter horas jogadas. */
    private void validarStatusEHoras(StatusJogo status, Double horas) {
        if (status == StatusJogo.QUERO_JOGAR && horas > 0) {
            throw new RegraNegocioException("Jogo com status QUERO_JOGAR não pode ter horas jogadas");
        }
    }
}
