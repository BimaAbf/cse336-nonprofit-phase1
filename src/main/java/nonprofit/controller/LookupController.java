package nonprofit.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.core.ValidationException;
import nonprofit.model.Fields;
import nonprofit.model.LookupItem;
import nonprofit.model.repository.LookupTable;
import nonprofit.patterns.facade.interfaces.NonProfitFacade;
import nonprofit.view.LookupViews;

/** Admin pages: CRUD for the six look-up tables (MVC: Controller). */
public final class LookupController {

    private final FacadeSource facades;

    public LookupController(FacadeSource facades) {
        this.facades = facades;
    }

    private NonProfitFacade facade(Request request) {
        return facades.forRequest(request);
    }

    public void register(Router router) {
        router.get("/admin/lookups", this::index);
        router.get("/admin/lookups/{table}", r -> Response.html(LookupViews.list(r, table(r), facade(r).lookupItems(table(r)))));
        router.get("/admin/lookups/{table}/new", r -> Response.html(LookupViews.form(r, table(r), newItem(table(r)), List.of())));
        router.post("/admin/lookups/{table}/new", r -> save(r, new LookupItem()));
        router.get("/admin/lookups/{table}/{id}/edit",
                r -> Response.html(LookupViews.form(r, table(r), facade(r).lookupItem(table(r), r.id("id")), List.of())));
        router.post("/admin/lookups/{table}/{id}/edit", r -> save(r, facade(r).lookupItem(table(r), r.id("id"))));
        router.post("/admin/lookups/{table}/{id}/delete", r -> {
            facade(r).deleteLookupItem(table(r), r.id("id"));
            return Response.redirect("/admin/lookups/" + table(r).key(), "Entry deleted.", "success");
        });
    }

    private static LookupTable table(Request request) {
        return LookupTable.byKey(request.pathParam("table"));
    }

    private static LookupItem newItem(LookupTable table) {
        LookupItem item = new LookupItem();
        item.setExtra(table.extraChoices().keySet().stream().findFirst().orElse(""));
        return item;
    }

    private Response index(Request request) {
        Map<LookupTable, Integer> counts = new LinkedHashMap<>();
        for (LookupTable table : LookupTable.values()) {
            counts.put(table, facade(request).lookupItems(table).size());
        }
        return Response.html(LookupViews.index(request, counts));
    }

    private Response save(Request request, LookupItem item) {
        LookupTable table = table(request);
        item.setCode(request.param("code"));
        item.setName(request.param("name"));
        item.setNameAr(request.param("name_ar"));
        item.setSortOrder(Fields.number(request.param("sort_order")));
        item.setActive(request.has("active"));
        item.setExtra(request.param("extra"));
        try {
            facade(request).saveLookupItem(table, item);
        } catch (ValidationException e) {
            return Response.html(LookupViews.form(request, table, item, e.errors()));
        }
        return Response.redirect("/admin/lookups/" + table.key(), "'" + item.getName() + "' saved.", "success");
    }
}
