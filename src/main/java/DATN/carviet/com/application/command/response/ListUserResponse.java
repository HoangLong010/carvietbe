package DATN.carviet.com.application.command.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListUserResponse {
    String userId;
    String roleId;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    String username;
    String avatar;
    Integer status;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    Date createdDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    Date modifiedDate;
    Integer accountType;

    public ListUserResponse(Tuple tuple) {
        this.userId = tuple.get("userId", String.class);
        this.roleId = tuple.get("roleId", String.class);
        this.fullName = tuple.get("fullName", String.class);
        this.email = tuple.get("email", String.class);
        this.phoneNumber = tuple.get("phoneNumber", String.class);
        this.address = tuple.get("address", String.class);
        this.roleId = tuple.get("roleId", String.class);
        this.createdDate = tuple.get("createdDate", Date.class);
        this.modifiedDate = tuple.get("modifiedDate", Date.class);
        this.username = tuple.get("username", String.class);
        this.avatar = tuple.get("avatar", String.class);
        this.status = tuple.get("status", Integer.class);
        this.accountType = tuple.get("accountType", Integer.class);
    }

}
