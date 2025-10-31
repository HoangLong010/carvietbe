package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.request.CreateUserRequest;
import DATN.carviet.com.application.command.request.RegisterUserDealerRequest;
import DATN.carviet.com.application.command.request.RegisterUserRequest;
import DATN.carviet.com.application.command.request.UpdateUserRequest;
import DATN.carviet.com.application.command.response.ListDealerResponse;
import DATN.carviet.com.application.command.response.ListUserResponse;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {
    RestCodecSystemApplicationPage<ListUserResponse> getAllUser(String userName, Integer status, Pageable pageable, Integer accountType);
    void createUser(CreateUserRequest request);
    void updateUser(String userId, UpdateUserRequest request);
    void deleteUser(String userId);
    List<ListDealerResponse> listDealer();
    void registerUserDealer(RegisterUserDealerRequest request);
    void registerUser(RegisterUserRequest request);
}
