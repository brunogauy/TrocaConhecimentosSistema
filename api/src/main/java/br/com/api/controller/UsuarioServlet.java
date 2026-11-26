package br.com.api.controller;

import br.com.api.model.Usuario;
import br.com.api.service.UsuarioService;
import com.google.gson.JsonParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Controller REST de Usuario.
 * Recebe a requisicao, chama o Service e devolve JSON — sem regra de negocio.
 */
@WebServlet("/api/usuarios/*")
public class UsuarioServlet extends BaseServlet {

    private final UsuarioService usuarioService = new UsuarioService();

    /**
     * GET /api/usuarios lista todos.
     * GET /api/usuarios/{id} busca um pelo id.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responder(resp, HttpServletResponse.SC_OK, this.usuarioService.listar());
                return;
            }

            Usuario usuario = this.usuarioService.buscarPorId(id);
            if (usuario == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Usuario nao encontrado.");
                return;
            }
            this.responder(resp, HttpServletResponse.SC_OK, usuario);
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * POST /api/usuarios cadastra um novo usuario.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Usuario usuario = this.lerJson(req, Usuario.class);
            if (usuario != null) {
                usuario.setId(null);
            }

            this.usuarioService.salvar(usuario);
            this.responder(resp, HttpServletResponse.SC_CREATED, this.usuarioService.buscarPorId(usuario.getId()));
        } catch (JsonParseException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON invalido.");
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * PUT /api/usuarios/{id} altera um usuario existente.
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "Id e obrigatorio para alterar.");
                return;
            }
            if (this.usuarioService.buscarPorId(id) == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Usuario nao encontrado.");
                return;
            }

            Usuario usuario = this.lerJson(req, Usuario.class);
            if (usuario != null) {
                usuario.setId(id);
            }

            this.usuarioService.salvar(usuario);
            this.responder(resp, HttpServletResponse.SC_OK, this.usuarioService.buscarPorId(id));
        } catch (JsonParseException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON invalido.");
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * DELETE /api/usuarios/{id} exclui um usuario.
     */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "Id e obrigatorio para excluir.");
                return;
            }
            if (this.usuarioService.buscarPorId(id) == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Usuario nao encontrado.");
                return;
            }

            this.usuarioService.deletar(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }
}
