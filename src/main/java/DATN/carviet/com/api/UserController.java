package DATN.carviet.com.api;


import DATN.carviet.com.application.command.request.CreateUserRequest;
import DATN.carviet.com.application.command.request.RegisterUserDealerRequest;
import DATN.carviet.com.application.command.request.RegisterUserRequest;
import DATN.carviet.com.application.command.request.UpdateUserRequest;
import DATN.carviet.com.application.command.response.ListDealerResponse;
import DATN.carviet.com.application.command.response.ListUserResponse;
import DATN.carviet.com.application.service.UserService;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RequestMapping("/api/v1")
@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserController {
    UserService userService;

    @GetMapping("/user/get-all")
    public Mono<Response<RestCodecSystemApplicationPage<ListUserResponse>>> findAllUser(
            @RequestParam(value = "userName", required = false) String userName,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "accountType", required = false) Integer accountType
    ) {
        Pageable pageable = PageRequest.of(page, size);
        RestCodecSystemApplicationPage<ListUserResponse> data = userService.getAllUser(userName, status, pageable, accountType);
        return Mono.just(Response.of(data).success("Thành công", 200));
    }


    @PostMapping("/user/create")
    public Mono<Response<Object>> createUser(
            @RequestBody CreateUserRequest createUserRequest
    ) {
        userService.createUser(createUserRequest);
        return Mono.just(Response.ok().success("Thêm mới thành công", 201));
    }

    @PostMapping("/user/update/{userId}")
    public Mono<Response<Object>> createRole(
            @PathVariable("userId") String userId,
            @RequestBody UpdateUserRequest updateUserRequest
    ) {

        userService.updateUser(userId, updateUserRequest);
        return Mono.just(Response.ok().success("Cập nhật thành công", 201));
    }

    @PostMapping("/user/delete/{userId}")
    public Mono<Response<Object>> deleteRole(
            @PathVariable("userId") String userId
    ) {
        userService.deleteUser(userId);
        return Mono.just(Response.ok().success("Xóa thành công", 201));
    }

    // Select tất cả đại lý
    @GetMapping("/dealer/select")
    public Mono<Response<List<ListDealerResponse>>> listDealer() {
        List<ListDealerResponse> dealer = userService.listDealer();
        return Mono.just(Response.of(dealer).success("Thành công", 200));
    }

    @PostMapping("/register/dealer")
    public Mono<Response<Object>> registerDealer(
            @RequestBody RegisterUserDealerRequest request) {
        userService.registerUserDealer(request);
        return Mono.just(Response.ok().success("Đăng ký thành công", 201));
    }

    @PostMapping("/register/user")
    public Mono<Response<Object>> registerUser(
            @RequestBody RegisterUserRequest request) {
        userService.registerUser(request);
        return Mono.just(Response.ok().success("Đăng ký thành công", 201));
    }


}
