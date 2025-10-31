package DATN.carviet.com.domain.entity;


import DATN.carviet.com.domain.entity.master_data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Getter
@Setter
@Table(name = "cars")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CarEntity extends BaseEntity {
    @Column(name = "dealer_id", nullable = false)
    String dealerId; // mã người bán

    @Column(name = "title")
    String title; //

    @Column(name = "description")
    String description;

    @Column(name = "brandId") // Mazda
    String brandId;

    @Column(name = "brand_name")
    String brandName;

    @Column(name = "model") // CX5
    String model;

    @Column(name ="variant") // 2.0 Premium AWD
    String variant;

    @Column(name = "year")
    Integer year;

    @Column(name = "price")
    Long price;

    @Column(name = "status") // 1: xe mới. 2: xe cũ
    Integer status;

    @Column(name = "location")
    String location;

    @Column(name = "mileage") // số km đã đi
    Integer mileage;

    @Column(name = "color")
    String color;

    @Column(name = "fuel_type") // loại nhiên liệu
    String fuelType;

    @Column(name = "transmission") // số tự động/ số sàn
    String transmission;

    @Column(name = "body_style") // SUV, Sedan,...
    String bodyStyle;

    @Column(name = "origin") // xuất xứ
    String origin;

    @Column(name = "seats")
    Integer seats;

    @Column(name = "horsepower") // mã lực
    Integer horsepower;

    @Column(name = "torque") // mô-men xoắn
    Integer torque;

    @Column(name = "drivetrain") // dẫn động (FWD, RWD, AWD)
    String drivetrain;

    @Column(name = "engine_capacity") // dung tích động cơ (lít)
    Integer engineCapacity;

    @Column(name = "engine_type") // loại động cơ (ví dụ: I4 Turbo)
    String engineType;

    @Column(name = "fuel_consumption") // mức tiêu thụ nhiên liệu (lít/100km)
    Integer fuelConsumption;

    @Column(name = "airbags") // túi khí
    Integer airbags;

    @Column(name = "registered_until")
    String registeredUntil;

    @Column(name = "sell_status") // trạng thái bán
    Integer sellStatus; // 0: chưa bán, 1: đã bán

}
