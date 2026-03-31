package app;
import static spark.Spark.*;
import service.MetasService;

public class Exercicio03 {
		private static MetasService metasService = new MetasService();
		
	    public static void main(String[] args) {
	        port(6789);
	        
	        staticFiles.location("/public");
	        
	        get("/metas", (request, response) -> { response.redirect("/metas/list/1"); return "";});
	        
	        post("/metas/insert", (request, response) -> metasService.insert(request, response));

	        get("/metas/list/:orderby", (request, response) -> metasService.getAll(request, response));

	        get("/metas/update/:id", (request, response) -> metasService.getToUpdate(request, response));

	        post("/metas/update/:id", (request, response) -> metasService.update(request, response));
	           
	        get("/metas/delete/:id", (request, response) -> metasService.delete(request, response));
	    }
}

