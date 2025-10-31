package DATN.carviet.com.domain.entity;

import DATN.carviet.com.domain.entity.master_data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Table(name = "stores")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class StoreEntity extends BaseEntity {
    @Column(name = "user_id")
    String userId;

    @Column(name = "user_name")
    String userName; // tên đăng nhập

    @Column(name = "store_name")
    String storeName;

    @Column(name = "logo_url")
    String logoUrl;

    @Column(name = "banner_url")
    String bannerUrl;

    @Column(name = "email")
    String email;

    @Column(name = "address")
    String address;

    @Column(name = "province")
    String province;

    @Column(name = "phone", nullable = false)
    String phone;

    @Column(name = "password")
    String password;

    @Column(name = "status", nullable = false)
    Integer status; // 0: chờ được admin duyệt, 1: kích hoạt

    @Column(name = "car_sold")
    Integer carSold; // xe đã bán

    @Column(name = "car_available")
    Integer carAvailable; // xe đang bán
}
