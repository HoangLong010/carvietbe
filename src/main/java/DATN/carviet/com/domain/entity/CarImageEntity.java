package DATN.carviet.com.domain.entity;

import DATN.carviet.com.domain.entity.master_data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Table(name = "car_images")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CarImageEntity extends BaseEntity {
    @Column(name = "car_id", nullable = false )
    String carId;

    @Column(name = "image_url", nullable = false)
    String imageUrl;
}
