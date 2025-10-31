package DATN.carviet.com.application.command.request;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateUserRequest {
    String fullName;
    String email;
    String phoneNumber;
    String address;
    String roleId;
    Integer status;
}
