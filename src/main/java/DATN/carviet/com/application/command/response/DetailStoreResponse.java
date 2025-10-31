package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DetailStoreResponse {
    String id;
    Date createdDate;
    String storeName;
    String address;
    String phone;
    String logoUrl;
    String bannerUrl;
    Integer carSold; // xe đã bán
    Integer carAvailable; // xe chưa bán
    List<CarSold> carSoldList;
    List<CarAvailable> carAvailableList;
    public DetailStoreResponse(Tuple tuple) {
        this.id = tuple.get("id", String.class);
        this.createdDate = tuple.get("createdDate", Date.class);
        this.storeName = tuple.get("storeName", String.class);
        this.address = tuple.get("address", String.class);
        this.bannerUrl = tuple.get("bannerUrl", String.class);
        this.logoUrl = tuple.get("logoUrl", String.class);
        this.phone = tuple.get("phone", String.class);
        this.carSold = tuple.get("carSold", Integer.class);
        this.carAvailable = tuple.get("carAvailable", Integer.class);
    }

    @Data
    public static class CarSold {
        String id;
        String storeId;
        String name;
        Long price;
        Integer seat;
        Integer mileage; // số km đã đi
        String transmission; // số tự động/ số sàn
        String fuelType; // loại nhiên liệu
        String origin;
        Integer airbags;
        List<Image> images;

        public CarSold(Tuple tuple) {
            this.id = tuple.get("id", String.class);
            this.storeId = tuple.get("storeId", String.class);
            this.name = tuple.get("name", String.class);
            this.price = tuple.get("price", Long.class);
            this.seat = tuple.get("seat", Integer.class);
            this.mileage = tuple.get("mileage", Integer.class);
            this.transmission = tuple.get("transmission", String.class);
            this.fuelType = tuple.get("fuelType", String.class);
            this.origin = tuple.get("origin", String.class);
            this.airbags = tuple.get("airbags", Integer.class);
        }
    }

    @Data
    public static class Image {
        String id;
        String carId;
        String imageUrl;

        public Image(Tuple tuple) {
            this.id = tuple.get("id", String.class);
            this.carId = tuple.get("carId", String.class);
            this.imageUrl = tuple.get("imageUrl", String.class);
        }
    }
    @Data
    public static class CarAvailable {
        String id;
        String storeId;
        String name;
        Long price;
        Integer seat;
        Integer mileage; // số km đã đi
        String transmission; // số tự động/ số sàn
        String fuelType; // loại nhiên liệu
        String origin;
        Integer airbags;
        List<Image> images;
        public CarAvailable(Tuple tuple) {
            this.id = tuple.get("id", String.class);
            this.storeId = tuple.get("storeId", String.class);
            this.name = tuple.get("name", String.class);
            this.price = tuple.get("price", Long.class);
            this.seat = tuple.get("seat", Integer.class);
            this.mileage = tuple.get("mileage", Integer.class);
            this.transmission = tuple.get("transmission", String.class);
            this.fuelType = tuple.get("fuelType", String.class);
            this.origin = tuple.get("origin", String.class);
            this.airbags = tuple.get("airbags", Integer.class);
        }
    }


}
