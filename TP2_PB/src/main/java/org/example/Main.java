package org.example;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class Main {
    public static void main(String[] args) {

        ItemService service = new ItemService();

        Javalin app = Javalin.create(config -> {
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/";
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });
        }).start(7000);

        // Rotas CRUD REST
        app.get("/items", ctx -> {
            ctx.json(service.listar());
        });

        app.get("/items/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Item item = service.buscar(id);
            if (item == null) ctx.status(404);
            else ctx.json(item);
        });

        app.post("/items", ctx -> {
            Item item = ctx.bodyAsClass(Item.class);
            ctx.json(service.criar(item));
        });

        app.put("/items/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            Item novo = ctx.bodyAsClass(Item.class);
            Item atualizado = service.atualizar(id, novo);

            if (atualizado == null) ctx.status(404);
            else ctx.json(atualizado);
        });

        app.delete("/items/{id}", ctx -> {
            int id = Integer.parseInt(ctx.pathParam("id"));
            boolean ok = service.deletar(id);

            if (!ok) ctx.status(404);
            else ctx.status(204); // sem conteúdo
        });

        System.out.println("Servidor rodando em http://localhost:7000");
    }
}
