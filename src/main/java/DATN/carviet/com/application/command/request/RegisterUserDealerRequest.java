package DATN.carviet.com.application.command.request;


import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RegisterUserDealerRequest {
    String userName;
    String storeName;
    String phone;
    String email;
    String address;
}
