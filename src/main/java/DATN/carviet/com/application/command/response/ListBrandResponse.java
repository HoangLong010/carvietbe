package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListBrandResponse {
    String id;
    String dealerId;
    String brandName;

    public ListBrandResponse(Tuple tuple) {
        this.id = tuple.get("id", String.class);
        this.dealerId = tuple.get("dealerId", String.class);
        this.brandName = tuple.get("brandName", String.class);
    }
}
