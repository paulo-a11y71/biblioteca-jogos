package br.com.bibliotecajogos.service;

import br.com.bibliotecajogos.dao.AvaliacaoDao;
import br.com.bibliotecajogos.dao.BibliotecaDao;
import br.com.bibliotecajogos.exception.ConflitoException;
import br.com.bibliotecajogos.exception.RecursoNaoEncontradoException;
import br.com.bibliotecajogos.exception.RegraNegocioException;
import br.com.bibliotecajogos.model.AtualizarAvaliacaoRequest;
import br.com.bibliotecajogos.model.Avaliacao;
import br.com.bibliotecajogos.model.ResumoAvaliacoes;
import br.com.bibliotecajogos.model.StatusJogo;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvaliacaoService {

    private final AvaliacaoDao avaliacaoDao;
    private final BibliotecaDao bibliotecaDao;
    private final UsuarioService usuarioService;
    private final JogoService jogoService;

    public AvaliacaoService(AvaliacaoDao avaliacaoDao, BibliotecaDao bibliotecaDao,
                            UsuarioService usuarioService, JogoService jogoService) {
        this.avaliacaoDao = avaliacaoDao;
        this.bibliotecaDao = bibliotecaDao;
        this.usuarioService = usuarioService;
        this.jogoService = jogoService;
    }

    public List<Avaliacao> listarPorJogo(Long jogoId) {
        jogoService.buscar(jogoId);
        return avaliacaoDao.findByJogo(jogoId);
    }

    public ResumoAvaliacoes resumo(Long jogoId) {
        jogoService.buscar(jogoId);
        return avaliacaoDao.resumo(jogoId);
    }

    public Avaliacao buscar(Long id) {
        return avaliacaoDao.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação não encontrada: id " + id));
    }

    @Transactional
    public Avaliacao criar(Avaliacao request) {
        usuarioService.buscar(request.usuarioId());
        jogoService.buscar(request.jogoId());

        // Regra: só avalia quem tem o jogo na biblioteca e já começou a jogar
        boolean jogou = bibliotecaDao.findByUsuarioAndJogo(request.usuarioId(), request.jogoId())
                .filter(item -> item.status() != StatusJogo.QUERO_JOGAR)
                .isPresent();
        if (!jogou) {
            throw new RegraNegocioException(
                    "Para avaliar, o jogo precisa estar na biblioteca do usuário com status diferente de QUERO_JOGAR");
        }

        // Regra: uma avaliação por usuário para cada jogo
        if (avaliacaoDao.existsByUsuarioAndJogo(request.usuarioId(), request.jogoId())) {
            throw new ConflitoException("Este usuário já avaliou este jogo; use PUT para alterar a avaliação");
        }

        String comentario = request.comentario() == null ? null : request.comentario().trim();
        Long id = avaliacaoDao.insert(request.jogoId(), request.usuarioId(), request.nota(), comentario);
        return buscar(id);
    }

    @Transactional
    public Avaliacao atualizar(Long id, AtualizarAvaliacaoRequest request) {
        buscar(id);
        String comentario = request.comentario() == null ? null : request.comentario().trim();
        avaliacaoDao.update(id, request.nota(), comentario);
        return buscar(id);
    }

    @Transactional
    public void excluir(Long id) {
        buscar(id);
        avaliacaoDao.delete(id);
    }
}
