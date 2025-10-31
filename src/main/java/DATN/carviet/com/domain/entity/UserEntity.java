package DATN.carviet.com.domain.entity;

import DATN.carviet.com.domain.entity.master_data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Comment;

@Getter
@Setter
@Table(name = "users")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserEntity extends BaseEntity {
    @Column(name = "address")
    String address;

    @Column(name = "email")
    String email;

    @Column(name = "full_name")
    String fullName;

    @Column(name = "password")
    String password;

    @Column(name = "phone_number")
    String phoneNumber;

    @Column(name = "role_id")
    String roleId;

    @Comment("1: admin, 2: người mua, 3: đại lý")
    @Column(name = "account_type")
    Integer accountType; //1: admin, 2: nhân viên, 3:đại lý

    @Column(name = "status") // 0: tạm ngưng, 1: hoạt động, 2: chờ duyệt
    Integer status;

    @Column(name = "username")
    String username;

    @Column(name = "avatar")
    String avatar;


}
