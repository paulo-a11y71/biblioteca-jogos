package br.com.bibliotecajogos.service;

import br.com.bibliotecajogos.dao.GeneroDao;
import br.com.bibliotecajogos.exception.ConflitoException;
import br.com.bibliotecajogos.exception.RecursoNaoEncontradoException;
import br.com.bibliotecajogos.model.Genero;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GeneroService {

    private final GeneroDao generoDao;

    public GeneroService(GeneroDao generoDao) {
        this.generoDao = generoDao;
    }

    public List<Genero> listar() {
        return generoDao.findAll();
    }

    public Genero buscar(Long id) {
        return generoDao.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gênero não encontrado: id " + id));
    }

    @Transactional
    public Genero criar(Genero genero) {
        String nome = genero.nome().trim();
        if (generoDao.findByNome(nome).isPresent()) {
            throw new ConflitoException("Já existe um gênero com o nome '" + nome + "'");
        }
        Long id = generoDao.insert(new Genero(null, nome));
        return buscar(id);
    }

    @Transactional
    public Genero atualizar(Long id, Genero genero) {
        buscar(id);
        String nome = genero.nome().trim();
        generoDao.findByNome(nome).ifPresent(existente -> {
            if (!existente.id().equals(id)) {
                throw new ConflitoException("Já existe um gênero com o nome '" + nome + "'");
            }
        });
        generoDao.update(id, new Genero(id, nome));
        return buscar(id);
    }

    @Transactional
    public void excluir(Long id) {
        buscar(id);
        int usos = generoDao.countJogos(id);
        if (usos > 0) {
            throw new ConflitoException("Gênero em uso por " + usos + " jogo(s); remova-o dos jogos antes de excluir");
        }
        generoDao.delete(id);
    }
}
