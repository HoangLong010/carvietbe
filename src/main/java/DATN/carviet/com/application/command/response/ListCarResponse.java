package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListCarResponse {
    String carId;
    String dealerId;
    String description;
    String title;
    String brandId;
    String brandName;
    String model;
    String variant;
    Integer year;
    Long price;
    Integer status;
    String location;
    Integer mileage;
    String color;
    String fuelType;
    String transmission;
    String bodyStyle;
    String origin;
    Integer seats;
    Integer horsepower;
    Integer torque;
    String drivetrain;
    Integer engineCapacity;
    String engineType;
    Integer fuelConsumption;
    Integer airbags;
    String registeredUntil;

    Store store;

    List<Image> images;

    public ListCarResponse(Tuple tuple) {
        this.carId = tuple.get("carId", String.class);
        this.dealerId = tuple.get("dealerId", String.class);
        this.description = tuple.get("description", String.class);
        this.title = tuple.get("title", String.class);
        this.brandId = tuple.get("brandId", String.class);
        this.brandName = tuple.get("brandName", String.class);
        this.model = tuple.get("model", String.class);
        this.variant = tuple.get("variant", String.class);
        this.year = tuple.get("year", Integer.class);
        this.price = tuple.get("price", Long.class);
        this.status = tuple.get("status", Integer.class);
        this.location = tuple.get("location", String.class);
        this.mileage = tuple.get("mileage", Integer.class);
        this.color = tuple.get("color", String.class);
        this.fuelType = tuple.get("fuelType", String.class);
        this.transmission = tuple.get("transmission", String.class);
        this.bodyStyle = tuple.get("bodyStyle", String.class);
        this.origin = tuple.get("origin", String.class);
        this.seats = tuple.get("seats", Integer.class);
        this.horsepower = tuple.get("horsepower", Integer.class);
        this.torque = tuple.get("torque", Integer.class);
        this.drivetrain = tuple.get("drivetrain", String.class);
        this.engineCapacity = tuple.get("engineCapacity", Integer.class);
        this.engineType = tuple.get("engineType", String.class);
        this.fuelConsumption = tuple.get("fuelConsumption", Integer.class);
        this.airbags = tuple.get("airbags", Integer.class);
        this.registeredUntil = tuple.get("registeredUntil", String.class);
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
    public static class Store {
        String id;
        String storeName;
        String address;
        String phone;
        public Store(Tuple tuple) {
            this.id = tuple.get("id", String.class);
            this.storeName = tuple.get("storeName", String.class);
            this.address = tuple.get("address", String.class);
            this.phone = tuple.get("phone", String.class);
        }
    }
}
