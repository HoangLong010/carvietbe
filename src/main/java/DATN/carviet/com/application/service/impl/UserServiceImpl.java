package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.request.*;
import DATN.carviet.com.application.command.response.ListDealerResponse;
import DATN.carviet.com.application.command.response.ListUserResponse;
import DATN.carviet.com.application.service.TaskHistoryService;
import DATN.carviet.com.application.service.UserService;
import DATN.carviet.com.domain.entity.StoreEntity;
import DATN.carviet.com.domain.entity.UserEntity;
import DATN.carviet.com.domain.repository.RoleRepository;
import DATN.carviet.com.domain.repository.StoresRepository;
import DATN.carviet.com.domain.repository.UserRepository;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPage;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPageable;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class UserServiceImpl implements UserService {
    UserRepository userRepository;
    TaskHistoryService taskHistoryService;
    RoleRepository roleRepository;
    private final StoresRepository storesRepository;

    @Override
    public RestCodecSystemApplicationPage<ListUserResponse> getAllUser(String userName, Integer status, Pageable pageable, Integer accountType) {
        Page<Tuple> page = userRepository.getAllUser(userName, status, pageable, accountType);
        List<ListUserResponse> responses = page.stream().map(ListUserResponse::new).toList();
        long currentCount = page.getTotalElements();
        CodecSystemApplicationPageable codecPageable = new CodecSystemApplicationPageable(pageable.getPageNumber(), pageable.getPageSize());
        return RestCodecSystemApplicationPage
                .from(CodecSystemApplicationPage
                        .of(responses, codecPageable, currentCount), user -> user);
    }

    @Override
    public void createUser(CreateUserRequest request) {
        try {
            Optional<UserEntity> checkUserName = userRepository.findByUsernameAndRoleId(request.getFullName(), request.getRoleId());
            if(checkUserName.isPresent()) {
                throw new RuntimeException("Tên tài khoản đã tồn tại");
            }

            Optional<UserEntity> checkPhone = userRepository.findByPhoneNumber(request.getPhoneNumber());
            if(checkPhone.isPresent()) {
                throw new RuntimeException("Người dùng đã tồn tại");
            }
            UserEntity user = new UserEntity();
            user.setUsername(request.getUserName());
            user.setPassword(request.getPassword());
            user.setEmail(request.getEmail());
            user.setPhoneNumber(request.getPhoneNumber());
            user.setAddress(request.getAddress());
            user.setFullName(request.getFullName());
            user.setRoleId(request.getRoleId());
            user.setAvatar(request.getAvatar());
            user.setStatus(request.getStatus());
            user.setAccountType(request.getAccountType());
            userRepository.save(user);

            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest("Thêm tài khoản thành công, tên: " + request.getFullName(), "Thêm tài khoản"));
                log.info("Thêm tài khoản thành công, tên: " + user.getFullName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
            Response.ok();
        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }
    }

    @Override
    public void updateUser(String userId, UpdateUserRequest request) {
        try {
            Optional<UserEntity> user = userRepository.findById(userId);
            if(user.isEmpty()) {
                throw new RuntimeException("Tài khoản không tồn tại");
            }
            // Không cho update userName
            user.get().setFullName(request.getFullName());
            user.get().setAddress(request.getAddress());
            user.get().setPhoneNumber(request.getPhoneNumber());
            user.get().setEmail(request.getEmail());
            user.get().setStatus(request.getStatus());
            user.get().setRoleId(request.getRoleId());
            userRepository.save(user.get());
            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest("Hiệu chỉnh tài khoản thành công, tên: " + request.getFullName(), "Hiệu chỉnh tài khoản"));
                log.info("Hiêu chỉnh tài khoản thành công, tên: " + user.get().getFullName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
            Response.ok();
        }  catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }

    }

    @Override
    public void deleteUser(String userId) {
        try {
            Optional<UserEntity> user = userRepository.findById(userId);
            if(user.isEmpty()) {
                throw new RuntimeException("Tài khoản không tồn tại");
            }
            user.get().setDeleted(true);
            user.get().setModifiedDate(new Date());
            userRepository.save(user.get());
            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest("Xoá tài khoản thành công, tên: " + user.get().getFullName(), "Xoá tài khoản"));
                log.info("Xoá tài khoản thành công, tên: " + user.get().getFullName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
            Response.ok();
        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }
    }

    @Override
    public List<ListDealerResponse> listDealer() {
        try {
            List<Tuple> tuples = userRepository.listDealer();
            return tuples.stream().map(ListDealerResponse::new).toList();
        } catch (RuntimeException e) {
            return null;
        }
    }

    // Đăng ký người bán
    @Override
    public void registerUserDealer(RegisterUserDealerRequest request) {
        {
            Optional<StoreEntity> existingStore = storesRepository.findByPhone(request.getPhone());
            if (existingStore.isPresent()) {
                throw new RuntimeException("Số điện thoại đã tồn tại");
            }

            UserEntity user = new UserEntity();
            user.setAddress(request.getAddress());
            user.setPhoneNumber(request.getPhone());
            user.setEmail(request.getEmail());
            user.setUsername(request.getUserName());
            user.setFullName(request.getStoreName());
            user.setStatus(0); // đăng ký chờ admin duyệt
            user.setAccountType(3);

            UserEntity savedUser = userRepository.save(user);

            StoreEntity store = new StoreEntity();
            store.setUserId(savedUser.getId());
            store.setPhone(savedUser.getPhoneNumber());
            store.setStoreName(savedUser.getFullName());
            store.setUserName(savedUser.getUsername());
            store.setAddress(savedUser.getAddress());
            store.setEmail(savedUser.getEmail());
            store.setStatus(0); // đăng ký Admin chờ duyệt
            storesRepository.save(store);

            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest("Đăng ký tài khoản người bán thành công, tên: " + store.getStoreName(), "Đăng ký tài khoản người bán"));
                log.info("Đăng ký tài khoản cửa hàng thành công, tên: " + store.getStoreName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
        }
    }

    // Đăng ký người mua
    @Override
    public void registerUser(RegisterUserRequest request) {
        String roleName = "USER";
        String roleId = roleRepository.findByIdUser(roleName);
        try {
            Optional<UserEntity> checkUser = userRepository.findByUsernameAndRoleId(request.getUserName(), roleId);
            if(checkUser.isPresent()) {
                throw new RuntimeException("Người dùng đã tồn tại");
            }

            UserEntity user = new UserEntity();
            user.setUsername(request.getUserName());
            user.setFullName(request.getFullName());
            user.setPassword(request.getPassword());
            user.setPhoneNumber(request.getPhone());
            user.setRoleId(roleId);
            user.setAccountType(2);
            user.setStatus(1);
            userRepository.save(user);
            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest("Đăng ký tài khoản người dùng thành công, tên: " + user.getFullName(), "Đăng ký tài khoản người dùng"));
                log.info("Đăng ký tài khoản thành công, tên: " + user.getFullName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
            Response.ok();
        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }

    }
}
