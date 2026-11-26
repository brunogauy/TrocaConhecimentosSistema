package br.com.mvc.dao;

import br.com.mvc.model.Troca;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Acesso as trocas pela API.
 */
public class TrocaDAO extends ApiDAO {

    private static final String CAMINHO = "/trocas";
    private static final Type TIPO_LISTA = new TypeToken<List<Troca>>() {
    }.getType();

    public List<Troca> listarTodos() {
        return super.get(CAMINHO, TIPO_LISTA);
    }

    public Troca buscarPorId(Long id) {
        return super.get(CAMINHO, id, Troca.class);
    }

    public void inserir(Troca troca) {
        super.post(CAMINHO, this.montarCorpo(troca));
    }

    public void alterar(Troca troca) {
        super.put(CAMINHO + "/" + troca.getId(), this.montarCorpo(troca));
    }

    public void deletar(Long id) {
        super.delete(CAMINHO + "/" + id);
    }

    /**
     * Conta as trocas em que o usuario oferece ou tem interesse.
     */
    public long contarPorUsuarioId(Long usuarioId) {
        long total = 0;
        for (Troca troca : this.listarTodos()) {
            if (usuarioId.equals(troca.getUsuarioOferecendoId())
                    || usuarioId.equals(troca.getUsuarioInteressadoId())) {
                total++;
            }
        }
        return total;
    }

    /**
     * Conta as trocas da habilidade.
     */
    public long contarPorHabilidadeId(Long habilidadeId) {
        long total = 0;
        for (Troca troca : this.listarTodos()) {
            if (habilidadeId.equals(troca.getHabilidadeId())) {
                total++;
            }
        }
        return total;
    }

    /**
     * Monta o JSON de envio somente com os ids da troca.
     */
    private JsonObject montarCorpo(Troca troca) {
        JsonObject corpo = new JsonObject();
        corpo.addProperty("usuarioOferecendoId", troca.getUsuarioOferecendoId());
        corpo.addProperty("usuarioInteressadoId", troca.getUsuarioInteressadoId());
        corpo.addProperty("habilidadeId", troca.getHabilidadeId());
        return corpo;
    }
}
