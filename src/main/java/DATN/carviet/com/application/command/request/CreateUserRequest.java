package DATN.carviet.com.application.command.request;


import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateUserRequest {
    String userName;
    String password;
    String fullName;
    String email;
    String phoneNumber;
    String address;
    String roleId;
    Integer status;
    String avatar;
    Integer accountType;
}
