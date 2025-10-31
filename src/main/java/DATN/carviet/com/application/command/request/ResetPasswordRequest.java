package DATN.carviet.com.application.command.request;

import lombok.Data;

@Data
public class ResetPasswordRequest {
    String oldPassword;
    String newPassword;
}
