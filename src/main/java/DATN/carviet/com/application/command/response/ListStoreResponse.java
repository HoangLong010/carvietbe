package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListStoreResponse {
    String id;
    String storeName;
    String address;
    Integer carSold;
    Integer carAvailable;
    String bannerUrl;
    String logoUrl;
    public ListStoreResponse(Tuple tuple) {
        this.id = tuple.get("id", String.class);
        this.storeName = tuple.get("storeName", String.class);
        this.address = tuple.get("address", String.class);
        this.carSold = tuple.get("carSold", Integer.class);
        this.carAvailable = tuple.get("carAvailable", Integer.class);
        this.bannerUrl = tuple.get("bannerUrl", String.class);
        this.logoUrl = tuple.get("logoUrl", String.class);
    }
}
