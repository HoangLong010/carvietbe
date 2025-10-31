package DATN.carviet.com.domain.entity;

import DATN.carviet.com.domain.entity.master_data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Table(name = "brand")
@AllArgsConstructor
@NoArgsConstructor
@Entity
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BrandEntity extends BaseEntity {
    @Column(name = "dealer_id")
    String dealerId;

    @Column(name = "brand_name")
    String brandName;

}
