package service;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import DAO.MetasDao;
import model.Metas;
import spark.Request;
import spark.Response;

public class MetasService {

    private MetasDao metasDao = new MetasDao();
    private String form;
    private final int FORM_INSERT = 1;
    private final int FORM_DETAIL = 2;
    private final int FORM_UPDATE = 3;
    private final int FORM_ORDERBY_ID = 1;
    private final int FORM_ORDERBY_NOME = 2;
    private final int FORM_ORDERBY_VALOR = 3;

    public MetasService() {
        makeForm();
    }

    public void makeForm() {
        makeForm(FORM_INSERT, new Metas(), FORM_ORDERBY_NOME);
    }

    public void makeForm(int orderBy) {
        makeForm(FORM_INSERT, new Metas(), orderBy);
    }

    public void makeForm(int tipo, Metas meta, int orderBy) {
    	String nomeArquivo = "src/main/resources/public/metas.html";
        form = "";
        try {
            Scanner entrada = new Scanner(new File(nomeArquivo));
            while (entrada.hasNext()) {
                form += (entrada.nextLine() + "\n");
            }
            entrada.close();
        } catch (Exception e) {
            System.out.println("Erro ao ler o HTML: " + e.getMessage());
        }

        String umaMeta = "";
        
        if (tipo != FORM_INSERT) {
            umaMeta += "<div class=\"form-header\">";
            umaMeta += "  <a href=\"/metas\" class=\"btn-link btn-back\"><i class=\"fa-solid fa-arrow-left\"></i> Voltar / Nova Meta</a>";
            umaMeta += "</div>";
        }

        if (tipo == FORM_INSERT || tipo == FORM_UPDATE) {
            String action = "/metas/";
            String title, buttonLabel;

            if (tipo == FORM_INSERT) {
                action += "insert";
                title = "NOVA META FINANCEIRA";
                buttonLabel = "SALVAR META";
            } else {
                action += "update/" + meta.getId_meta();
                title = "ATUALIZAR META (ID " + meta.getId_meta() + ")";
                buttonLabel = "ATUALIZAR";
            }

            umaMeta += "<div id=\"page-form\" class=\"page active\">";
            umaMeta += "  <div class=\"form-header\"><h2>" + title + "</h2></div>";
            umaMeta += "  <form id=\"data-form\" class=\"form-card\" action=\"" + action + "\" method=\"post\">";
            
            umaMeta += "    <input type=\"hidden\" name=\"id_user\" value=\"1\">"; 

            umaMeta += "    <div class=\"form-group\">";
            umaMeta += "      <label>Nome da Meta</label>";
            umaMeta += "      <input type=\"text\" name=\"nome\" value=\"" + meta.getNome() + "\" required>";
            umaMeta += "    </div>";

            umaMeta += "    <div class=\"form-grid-row\">";
            umaMeta += "      <div class=\"form-group\">";
            umaMeta += "        <label>Valor Total (R$)</label>";
            umaMeta += "        <input type=\"number\" name=\"valorTotal\" step=\"0.01\" value=\"" + meta.getValorTotal() + "\" required>";
            umaMeta += "      </div>";
            umaMeta += "      <div class=\"form-group\">";
            umaMeta += "        <label>Valor Atual (R$)</label>";
            umaMeta += "        <input type=\"number\" name=\"valorAlcancado\" step=\"0.01\" value=\"" + meta.getValorAlcancado() + "\" required>";
            umaMeta += "      </div>";
            umaMeta += "    </div>";

            umaMeta += "    <div class=\"form-group\">";
            umaMeta += "      <label>Prazo</label>";
            umaMeta += "      <input type=\"date\" name=\"dataPrazo\" value=\"" + meta.getDataPrazo() + "\" required>";
            umaMeta += "    </div>";

            umaMeta += "    <div class=\"form-group\">";
            umaMeta += "      <label>Descrição</label>";
            umaMeta += "      <textarea name=\"descricao\">" + meta.getDescricao() + "</textarea>";
            umaMeta += "    </div>";
            
            umaMeta += "    <div class=\"form-group\">";
            String checked = meta.isStatus() ? "checked" : "";
            umaMeta += "      <label><input type=\"checkbox\" name=\"status\" value=\"true\" " + checked + "> Meta Concluída?</label>";
            umaMeta += "    </div>";

            umaMeta += "    <button type=\"submit\" class=\"btn btn-primary btn-block\">" + buttonLabel + "</button>";
            umaMeta += "  </form>";
            umaMeta += "</div><br><br>";
        }

        form = form.replace("<UMA-META>", umaMeta);

        String list = "<div id=\"page-list\" class=\"page active\">";
        list += "<div class=\"header-list\"><h3>Suas Metas (Ordernar por: ";
        list += "<a href=\"/metas/list/" + FORM_ORDERBY_ID + "\">ID</a> | ";
        list += "<a href=\"/metas/list/" + FORM_ORDERBY_NOME + "\">Nome</a> | ";
        list += "<a href=\"/metas/list/" + FORM_ORDERBY_VALOR + "\">Valor</a>)</h3></div>";
        
        list += "<div id=\"list-container\">";

        List<Metas> metas;
        if (orderBy == FORM_ORDERBY_ID) {       metas = metasDao.getOrderById(); }
        else if (orderBy == FORM_ORDERBY_NOME) { metas = metasDao.getOrderByNome(); }
        else if (orderBy == FORM_ORDERBY_VALOR){ metas = metasDao.getOrderByValorTotal(); }
        else {                                  metas = metasDao.get(); }

        for (Metas m : metas) {
            String cssStatus = m.isStatus() ? "status-concluida" : "";
            double progresso = (m.getValorTotal() > 0) ? (m.getValorAlcancado() / m.getValorTotal()) * 100 : 0;

            list += "<div class=\"list-item " + cssStatus + "\">";
            list += "  <div class=\"item-header\"><h3>" + m.getNome() + "</h3></div>";
            list += "  <div class=\"item-details\">";
            list += "    <div>Valor Total: <span>R$ " + m.getValorTotal() + "</span></div>";
            list += "    <div>Alcançado: <span>R$ " + m.getValorAlcancado() + "</span></div>";
            list += "    <div>Prazo: <span>" + m.getDataPrazo() + "</span></div>";
            list += "  </div>";
            list += "  <div class=\"item-progress\">";
            list += "    <progress value=\"" + m.getValorAlcancado() + "\" max=\"" + m.getValorTotal() + "\"></progress>";
            list += "    <span class=\"progress-text\">" + String.format("%.1f", progresso) + "%</span>";
            list += "  </div>";
            list += "  <div class=\"item-actions\">";
            list += "    <a href=\"/metas/update/" + m.getId_meta() + "\" class=\"btn-icon\" style=\"color: #3b82f6;\"><i class=\"fa-solid fa-pen-to-square\"></i> Editar</a>";
            list += "    <a href=\"/metas/delete/" + m.getId_meta() + "\" class=\"btn-icon\" style=\"color: #ef4444;\"><i class=\"fa-solid fa-trash\"></i> Excluir</a>";
            list += "  </div>";
            list += "</div>";
        }

        list += "</div></div>";
        form = form.replace("<LISTAR-METAS>", list);
    }

    public Object insert(Request request, Response response) {
        int id_user = Integer.parseInt(request.queryParams("id_user"));
        String nome = request.queryParams("nome");
        double valorTotal = Double.parseDouble(request.queryParams("valorTotal"));
        double valorAlcancado = Double.parseDouble(request.queryParams("valorAlcancado"));
        LocalDate dataPrazo = LocalDate.parse(request.queryParams("dataPrazo"));
        String descricao = request.queryParams("descricao");
        boolean status = request.queryParams("status") != null; 

        Metas meta = new Metas(-1, id_user, nome, valorTotal, valorAlcancado, dataPrazo, descricao, status);
        String resp = "";

        if (metasDao.insert(meta)) {
            resp = "Meta inserida com sucesso!";
            response.status(201);
        } else {
            resp = "Erro ao inserir meta.";
            response.status(404);
        }

        makeForm();
        return form.replace("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", 
                                 "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"" + resp + "\">");
    }

    public Object getToUpdate(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));
        Metas meta = metasDao.get(id);

        if (meta != null) {
            response.status(200);
            makeForm(FORM_UPDATE, meta, FORM_ORDERBY_NOME);
        } else {
            response.status(404);
            makeForm();
        }
        return form;
    }

    public Object getAll(Request request, Response response) {
        int orderBy = Integer.parseInt(request.params(":orderby"));
        makeForm(orderBy);
        response.header("Content-Type", "text/html");
        response.header("Content-Encoding", "UTF-8");
        return form;
    }

    public Object update(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));
        Metas meta = metasDao.get(id);
        String resp = "";

        if (meta != null) {
            meta.setNome(request.queryParams("nome"));
            meta.setValorTotal(Double.parseDouble(request.queryParams("valorTotal")));
            meta.setValorAlcancado(Double.parseDouble(request.queryParams("valorAlcancado")));
            meta.setDataPrazo(LocalDate.parse(request.queryParams("dataPrazo")));
            meta.setDescricao(request.queryParams("descricao"));
            meta.setStatus(request.queryParams("status") != null);
            
            metasDao.update(meta);
            response.status(200);
            resp = "Meta atualizada!";
        } else {
            response.status(404);
            resp = "Meta não encontrada!";
        }
        makeForm();
        return form.replaceFirst("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", 
                                 "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"" + resp + "\">");
    }

    public Object delete(Request request, Response response) {
        int id = Integer.parseInt(request.params(":id"));
        Metas meta = metasDao.get(id);
        String resp = "";

        if (meta != null) {
            metasDao.delete(id);
            response.status(200);
            resp = "Meta excluída!";
        } else {
            response.status(404);
            resp = "Meta não encontrada!";
        }
        makeForm();
        return form.replaceFirst("<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"\">", 
                                 "<input type=\"hidden\" id=\"msg\" name=\"msg\" value=\"" + resp + "\">");
    }
}