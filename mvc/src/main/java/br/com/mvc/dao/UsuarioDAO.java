package br.com.mvc.dao;

import br.com.mvc.model.Usuario;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.List;

/**
 * Acesso aos usuarios pela API.
 */
public class UsuarioDAO extends ApiDAO {

    private static final String CAMINHO = "/usuarios";
    private static final Type TIPO_LISTA = new TypeToken<List<Usuario>>() {
    }.getType();

    public List<Usuario> listarTodos() {
        return super.get(CAMINHO, TIPO_LISTA);
    }

    public Usuario buscarPorId(Long id) {
        return super.get(CAMINHO, id, Usuario.class);
    }

    /**
     * Procura o email na lista, sem diferenciar maiusculas e minusculas.
     */
    public Usuario buscarPorEmail(String email) {
        for (Usuario usuario : this.listarTodos()) {
            if (usuario.getEmail().equalsIgnoreCase(email)) {
                return usuario;
            }
        }
        return null;
    }

    public void inserir(Usuario usuario) {
        super.post(CAMINHO, usuario);
    }

    public void alterar(Usuario usuario) {
        super.put(CAMINHO + "/" + usuario.getId(), usuario);
    }

    public void deletar(Long id) {
        super.delete(CAMINHO + "/" + id);
    }
}
