package br.com.bibliotecajogos.service;

import br.com.bibliotecajogos.dao.GeneroDao;
import br.com.bibliotecajogos.dao.JogoDao;
import br.com.bibliotecajogos.exception.ConflitoException;
import br.com.bibliotecajogos.exception.RecursoNaoEncontradoException;
import br.com.bibliotecajogos.exception.RegraNegocioException;
import br.com.bibliotecajogos.model.Jogo;
import br.com.bibliotecajogos.model.JogoRequest;
import java.time.Year;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JogoService {

    private final JogoDao jogoDao;
    private final GeneroDao generoDao;

    public JogoService(JogoDao jogoDao, GeneroDao generoDao) {
        this.jogoDao = jogoDao;
        this.generoDao = generoDao;
    }

    public List<Jogo> listar(String titulo, String plataforma, Long generoId) {
        return jogoDao.findAll(titulo, plataforma, generoId).stream()
                .map(this::comGeneros)
                .toList();
    }

    public Jogo buscar(Long id) {
        return jogoDao.findById(id)
                .map(this::comGeneros)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Jogo não encontrado: id " + id));
    }

    @Transactional
    public Jogo criar(JogoRequest request) {
        JogoRequest limpo = validarELimpar(request, -1L);
        Long id = jogoDao.insert(limpo);
        jogoDao.replaceGeneros(id, limpo.generoIds());
        return buscar(id);
    }

    @Transactional
    public Jogo atualizar(Long id, JogoRequest request) {
        buscar(id);
        JogoRequest limpo = validarELimpar(request, id);
        jogoDao.update(id, limpo);
        jogoDao.replaceGeneros(id, limpo.generoIds());
        return buscar(id);
    }

    @Transactional
    public void excluir(Long id) {
        buscar(id);
        jogoDao.delete(id); // gêneros, biblioteca e avaliações do jogo são removidos em cascata
    }

    // ---------- regras de negócio ----------

    private JogoRequest validarELimpar(JogoRequest r, Long ignorarId) {
        int anoMaximo = Year.now().getValue() + 2;
        if (r.anoLancamento() > anoMaximo) {
            throw new RegraNegocioException("Ano de lançamento inválido: o máximo permitido é " + anoMaximo);
        }

        String titulo = r.titulo().trim();
        String plataforma = r.plataforma().trim();
        if (jogoDao.existsTituloPlataforma(titulo, plataforma, ignorarId)) {
            throw new ConflitoException("Já existe o jogo '" + titulo + "' cadastrado para a plataforma " + plataforma);
        }

        List<Long> generoIds = r.generoIds().stream().distinct().toList();
        for (Long generoId : generoIds) {
            if (generoDao.findById(generoId).isEmpty()) {
                throw new RegraNegocioException("Gênero inexistente: id " + generoId);
            }
        }

        String descricao = r.descricao() == null ? null : r.descricao().trim();
        return new JogoRequest(titulo, r.desenvolvedora().trim(), r.anoLancamento(), plataforma, descricao, generoIds);
    }

    private Jogo comGeneros(Jogo jogo) {
        return jogo.comGeneros(generoDao.findByJogoId(jogo.id()));
    }
}
