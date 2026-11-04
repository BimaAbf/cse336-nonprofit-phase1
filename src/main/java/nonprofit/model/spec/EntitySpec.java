package nonprofit.model.spec;

import java.util.List;
import java.util.function.Supplier;

import nonprofit.model.Editable;
import nonprofit.model.Entity;

/** Everything the generic CRUD pages need to know about one entity type. */
public record EntitySpec(String key, String title, String singular, List<FieldSpec> fields,
                         List<String> listColumns, String detailPath,
                         Supplier<? extends Entity> factory) {

    public FieldSpec field(String name) {
        return fields.stream().filter(f -> f.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No field " + name));
    }

    public Entity newRecord() {
        return factory.get();
    }

    /** URL of the page that shows one record with its related data, e.g. /donors/3 */
    public String detailUrl(long id) {
        return detailPath + id;
    }

    public static Editable editable(Entity entity) {
        return (Editable) entity;
    }
}
