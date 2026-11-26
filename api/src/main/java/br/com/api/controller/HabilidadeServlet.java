package br.com.api.controller;

import br.com.api.model.Habilidade;
import br.com.api.service.HabilidadeService;
import com.google.gson.JsonParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Controller REST de Habilidade.
 * Recebe a requisicao, chama o Service e devolve JSON — sem regra de negocio.
 */
@WebServlet("/api/habilidades/*")
public class HabilidadeServlet extends BaseServlet {

    private final HabilidadeService habilidadeService = new HabilidadeService();

    /**
     * GET /api/habilidades lista todas.
     * GET /api/habilidades/{id} busca uma pelo id.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responder(resp, HttpServletResponse.SC_OK, this.habilidadeService.listar());
                return;
            }

            Habilidade habilidade = this.habilidadeService.buscarPorId(id);
            if (habilidade == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Habilidade nao encontrada.");
                return;
            }
            this.responder(resp, HttpServletResponse.SC_OK, habilidade);
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * POST /api/habilidades cadastra uma nova habilidade.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Habilidade habilidade = this.lerJson(req, Habilidade.class);
            if (habilidade != null) {
                habilidade.setId(null);
            }

            this.habilidadeService.salvar(habilidade);
            this.responder(resp, HttpServletResponse.SC_CREATED, this.habilidadeService.buscarPorId(habilidade.getId()));
        } catch (JsonParseException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON invalido.");
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * PUT /api/habilidades/{id} altera uma habilidade existente.
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "Id e obrigatorio para alterar.");
                return;
            }
            if (this.habilidadeService.buscarPorId(id) == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Habilidade nao encontrada.");
                return;
            }

            Habilidade habilidade = this.lerJson(req, Habilidade.class);
            if (habilidade != null) {
                habilidade.setId(id);
            }

            this.habilidadeService.salvar(habilidade);
            this.responder(resp, HttpServletResponse.SC_OK, this.habilidadeService.buscarPorId(id));
        } catch (JsonParseException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON invalido.");
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * DELETE /api/habilidades/{id} exclui uma habilidade.
     */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "Id e obrigatorio para excluir.");
                return;
            }
            if (this.habilidadeService.buscarPorId(id) == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Habilidade nao encontrada.");
                return;
            }

            this.habilidadeService.deletar(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }
}
