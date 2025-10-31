package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProfileResponse {
    String userId;
    String username;
    String email;
    String phoneNumber;
    String address;
    String fullName;
    Integer status;
    String avatar;
    Integer accountType;
    RoleInfo roleInfo;

    public ProfileResponse(String userId, String username, String email, String phoneNumber, String address, String fullName, Integer status, String avatar, Integer accountType) {
        this.userId = userId;
        this.email = email;
        this.username = username;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.fullName = fullName;
        this.status = status;
        this.accountType = accountType;
        this.avatar = avatar;
    }

    @Data
    public static class RoleInfo {
        String id;
        String name;
        List<Permission> permissions;

        @Data
        public static class Permission {
            String id;
            String name;
            String description;

            public Permission(Tuple tuple) {
                this.id = tuple.get("permissionId", String.class);
                this.name = tuple.get("permissionName", String.class);
                this.description = tuple.get("description", String.class);
            }
        }
    }
}