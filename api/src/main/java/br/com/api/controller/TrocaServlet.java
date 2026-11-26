package br.com.api.controller;

import br.com.api.model.Troca;
import br.com.api.service.TrocaService;
import com.google.gson.JsonParseException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Controller REST de Troca.
 * Recebe a requisicao, chama o Service e devolve JSON — sem regra de negocio.
 */
@WebServlet("/api/trocas/*")
public class TrocaServlet extends BaseServlet {

    private final TrocaService trocaService = new TrocaService();

    /**
     * GET /api/trocas lista todas.
     * GET /api/trocas/{id} busca uma pelo id.
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responder(resp, HttpServletResponse.SC_OK, this.trocaService.listar());
                return;
            }

            Troca troca = this.trocaService.buscarPorId(id);
            if (troca == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Troca nao encontrada.");
                return;
            }
            this.responder(resp, HttpServletResponse.SC_OK, troca);
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * POST /api/trocas cadastra uma nova troca.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Troca troca = this.lerJson(req, Troca.class);
            if (troca != null) {
                troca.setId(null);
            }

            this.trocaService.salvar(troca);
            this.responder(resp, HttpServletResponse.SC_CREATED, this.trocaService.buscarPorId(troca.getId()));
        } catch (JsonParseException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON invalido.");
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * PUT /api/trocas/{id} altera uma troca existente.
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "Id e obrigatorio para alterar.");
                return;
            }
            if (this.trocaService.buscarPorId(id) == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Troca nao encontrada.");
                return;
            }

            Troca troca = this.lerJson(req, Troca.class);
            if (troca != null) {
                troca.setId(id);
            }

            this.trocaService.salvar(troca);
            this.responder(resp, HttpServletResponse.SC_OK, this.trocaService.buscarPorId(id));
        } catch (JsonParseException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "JSON invalido.");
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }

    /**
     * DELETE /api/trocas/{id} exclui uma troca.
     */
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Long id = this.extrairId(req);
            if (id == null) {
                this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, "Id e obrigatorio para excluir.");
                return;
            }
            if (this.trocaService.buscarPorId(id) == null) {
                this.responderErro(resp, HttpServletResponse.SC_NOT_FOUND, "Troca nao encontrada.");
                return;
            }

            this.trocaService.deletar(id);
            resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
        } catch (IllegalArgumentException e) {
            this.responderErro(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (RuntimeException e) {
            this.responderErro(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erro interno no servidor.");
        }
    }
}
