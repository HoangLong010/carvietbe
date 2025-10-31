package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class SelectBrandResponse {
    String id;
    String name;
    public SelectBrandResponse(Tuple tuple) {
        this.id = tuple.get("id", String.class);
        this.name = tuple.get("name", String.class);
    }
}
