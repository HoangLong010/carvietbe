package DATN.carviet.com.application.command.request;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateCarRequest {
    String title;
    String description;
    String brandId;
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
    Integer seats;
    Integer horsepower;
    Integer torque;
    String drivetrain;
    Integer engineCapacity;
    String engineType;
    Integer fuelConsumption;
    Integer airbags;
    String registeredUntil;
    String origin;
    List<FilePart> images;
}
