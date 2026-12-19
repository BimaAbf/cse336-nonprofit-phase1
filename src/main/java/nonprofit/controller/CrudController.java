package nonprofit.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import nonprofit.App;
import nonprofit.model.Editable;
import nonprofit.model.Entity;
import nonprofit.model.LookupItem;
import nonprofit.model.spec.EntitySpec;
import nonprofit.model.spec.EntitySpecs;
import nonprofit.model.spec.FieldSpec;
import nonprofit.view.CrudViews;

/**
 * Generic CRUD controller for donors, volunteers, events and beneficiaries (MVC: Controller).
 * It reads the EntitySpec, converts the posted form with Editable.set(), asks RecordService to
 * save, and picks the generic view.
 */
public final class CrudController {

    private final App app;

    public CrudController(App app) {
        this.app = app;
    }

    public void register(Router router) {
        router.get("/records/{key}", this::list);
        router.get("/records/{key}/new", r -> form(r, spec(r), spec(r).newRecord(), true, List.of()));
        router.post("/records/{key}/new", r -> save(r, spec(r).newRecord(), true));
        router.get("/records/{key}/{id}/edit",
                r -> form(r, spec(r), app.records.get(spec(r), r.id("id")), false, List.of()));
        router.post("/records/{key}/{id}/edit", r -> save(r, app.records.get(spec(r), r.id("id")), false));
        router.post("/records/{key}/{id}/delete", this::delete);
    }

    private static EntitySpec spec(Request request) {
        return EntitySpecs.byKey(request.pathParam("key"));
    }

    private Response list(Request request) {
        EntitySpec spec = spec(request);
        return Response.html(CrudViews.list(request, spec, app.records.list(spec), labels(spec, false)));
    }

    private Response form(Request request, EntitySpec spec, Entity record, boolean isNew, List<String> errors) {
        return Response.html(CrudViews.form(request, spec, record, isNew, labels(spec, true), errors));
    }

    private Response save(Request request, Entity record, boolean isNew) {
        EntitySpec spec = spec(request);
        List<String> errors = bind(spec, request, (Editable) record);
        if (!errors.isEmpty()) {
            return form(request, spec, record, isNew, errors);
        }
        if (isNew) {
            app.records.create(spec, record);
        } else {
            app.records.update(spec, record);
        }
        return Response.redirect(spec.detailUrl(record.getId()), spec.singular() + " saved.", "success");
    }

    private Response delete(Request request) {
        EntitySpec spec = spec(request);
        app.records.delete(spec, request.id("id"));
        return Response.redirect("/records/" + spec.key(), spec.singular() + " deleted.", "success");
    }

    /** Copy every posted field onto the entity; collect conversion and "required" errors. */
    private static List<String> bind(EntitySpec spec, Request request, Editable target) {
        List<String> errors = new ArrayList<>();
        for (FieldSpec field : spec.fields()) {
            if (field.kind() == FieldSpec.Kind.READONLY) {
                continue;
            }
            String value = field.multiValued() ? String.join(",", request.params(field.name()))
                    : field.kind() == FieldSpec.Kind.CHECKBOX ? String.valueOf(request.has(field.name()))
                    : request.param(field.name()).trim();
            try {
                target.set(field.name(), value);
            } catch (IllegalArgumentException e) {
                errors.add(field.label() + ": " + e.getMessage());
                continue;
            }
            if (field.required() && value.isBlank()) {
                errors.add(field.label() + " is required.");
            }
        }
        return errors;
    }

    /**
     * Per field: value -> label. For forms only active look-up rows are offered; lists show the
     * names of every row so old records still display correctly.
     */
    private Map<String, Map<String, String>> labels(EntitySpec spec, boolean activeOnly) {
        Map<String, Map<String, String>> labels = new HashMap<>();
        for (FieldSpec field : spec.fields()) {
            if (field.lookup() == null) {
                labels.put(field.name(), field.choices());
                continue;
            }
            List<LookupItem> items = activeOnly ? app.lookups.options(field.lookup()) : app.lookups.items(field.lookup());
            Map<String, String> map = new LinkedHashMap<>();
            items.forEach(i -> map.put(field.storesCode() ? i.getCode() : String.valueOf(i.getId()), i.getName()));
            labels.put(field.name(), map);
        }
        return labels;
    }
}
