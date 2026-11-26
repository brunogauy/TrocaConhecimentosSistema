package br.com.api.service;

import br.com.api.dao.TrocaDAO;
import br.com.api.dao.UsuarioDAO;
import br.com.api.model.Usuario;

import java.util.List;

/**
 * SERVICE de Usuario — regras de negocio ficam aqui.
 *
 * Controller so chama estes metodos e decide a view.
 * DAO so executa SQL.
 */
public class UsuarioService {

    private final UsuarioDAO usuarioDAO;
    private final TrocaDAO trocaDAO;

    public UsuarioService() {
        this.usuarioDAO = new UsuarioDAO();
        this.trocaDAO = new TrocaDAO();
    }

    public List<Usuario> listar() {
        return this.usuarioDAO.listarTodos();
    }

    public Usuario buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        return this.usuarioDAO.buscarPorId(id);
    }

    /**
     * Regra de salvamento:
     * - sem id  -> cadastro novo
     * - com id  -> alteracao (usuario precisa existir)
     * - email obrigatorio e unico
     */
    public void salvar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario e obrigatorio.");
        }

        this.prepararDados(usuario);
        this.validarCamposObrigatorios(usuario);
        this.validarEmailUnico(usuario);

        if (usuario.getId() == null) {
            usuario.setId(this.usuarioDAO.inserir(usuario));
            return;
        }

        if (this.usuarioDAO.buscarPorId(usuario.getId()) == null) {
            throw new IllegalArgumentException("Usuario nao encontrado para alteracao.");
        }
        this.usuarioDAO.alterar(usuario);
    }

    /**
     * Regra de exclusao:
     * - id obrigatorio
     * - usuario precisa existir
     * - nao pode ter troca vinculada
     */
    public void deletar(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id e obrigatorio para excluir.");
        }
        if (this.usuarioDAO.buscarPorId(id) == null) {
            throw new IllegalArgumentException("Usuario nao encontrado.");
        }
        if (this.trocaDAO.contarPorUsuarioId(id) > 0) {
            throw new IllegalArgumentException(
                    "Nao e possivel excluir: existem trocas vinculadas a este usuario.");
        }
        this.usuarioDAO.deletar(id);
    }

    private void prepararDados(Usuario usuario) {
        usuario.setNome(this.normalizar(usuario.getNome()));
        usuario.setEmail(this.normalizar(usuario.getEmail()));
    }

    private void validarCamposObrigatorios(Usuario usuario) {
        if (usuario.getNome() == null) {
            throw new IllegalArgumentException("Nome e obrigatorio.");
        }
        if (usuario.getEmail() == null) {
            throw new IllegalArgumentException("Email e obrigatorio.");
        }
    }

    private void validarEmailUnico(Usuario usuario) {
        Usuario existente = this.usuarioDAO.buscarPorEmail(usuario.getEmail());
        if (existente == null) {
            return;
        }
        if (usuario.getId() == null) {
            throw new IllegalArgumentException("Ja existe um usuario com este email.");
        }
        if (!existente.getId().equals(usuario.getId())) {
            throw new IllegalArgumentException("Ja existe um usuario com este email.");
        }
    }

    private String normalizar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }
}
