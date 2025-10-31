package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListPermissionResponse {
    String permissionId;
    String permissionName;
    String description;

    public ListPermissionResponse(Tuple tuple) {
        this.permissionId = tuple.get("permissionId", String.class);
        this.permissionName = tuple.get("permissionName", String.class);
        this.description = tuple.get("description", String.class);
    }
}
