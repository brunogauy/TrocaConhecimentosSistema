package br.com.mvc.dao;

import br.com.mvc.model.Habilidade;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Acesso as habilidades pela API.
 */
public class HabilidadeDAO extends ApiDAO {

    private static final String CAMINHO = "/habilidades";
    private static final Type TIPO_LISTA = new TypeToken<List<Habilidade>>() {
    }.getType();

    public List<Habilidade> listarTodos() {
        return super.get(CAMINHO, TIPO_LISTA);
    }

    public Habilidade buscarPorId(Long id) {
        return super.get(CAMINHO, id, Habilidade.class);
    }

    /**
     * Procura o nome na lista, sem diferenciar maiusculas e minusculas.
     */
    public Habilidade buscarPorNome(String nome) {
        for (Habilidade habilidade : this.listarTodos()) {
            if (habilidade.getNome().equalsIgnoreCase(nome)) {
                return habilidade;
            }
        }
        return null;
    }

    public void inserir(Habilidade habilidade) {
        super.post(CAMINHO, habilidade);
    }

    public void alterar(Habilidade habilidade) {
        super.put(CAMINHO + "/" + habilidade.getId(), habilidade);
    }

    public void deletar(Long id) {
        super.delete(CAMINHO + "/" + id);
    }
}
