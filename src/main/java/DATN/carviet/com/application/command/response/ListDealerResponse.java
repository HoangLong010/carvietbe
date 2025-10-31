package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListDealerResponse {
    String id;
    String username;

    public ListDealerResponse(Tuple tuple){
        this.id = tuple.get("id", String.class);
        this.username = tuple.get("username", String.class);
    }
}
