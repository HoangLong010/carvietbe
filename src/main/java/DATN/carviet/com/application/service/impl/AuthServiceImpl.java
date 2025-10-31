package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.request.AuthRequest;
import DATN.carviet.com.application.command.request.RefreshTokenRequest;
import DATN.carviet.com.application.command.request.ResetPasswordRequest;
import DATN.carviet.com.application.command.response.AuthResponse;
import DATN.carviet.com.application.command.response.ProfileResponse;
import DATN.carviet.com.application.service.AuthService;
import DATN.carviet.com.application.service.authen.JwtUtil;
import DATN.carviet.com.domain.entity.RoleEntity;
import DATN.carviet.com.domain.entity.UserEntity;
import DATN.carviet.com.domain.repository.PermissionRepository;
import DATN.carviet.com.domain.repository.RoleRepository;
import DATN.carviet.com.domain.repository.UserRepository;
import codec.common.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static DATN.carviet.com.common.utils.EncryptorPassword.encrypt;


@Service
@Slf4j
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PermissionRepository permissionRepository;
    private final JwtUtil jwtUtil;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Response<AuthResponse> login(AuthRequest authRequest) {
        Optional<UserEntity> userEntity = userRepository.findByUsername(authRequest.getUsername());
        if (userEntity.isEmpty()) {
            throw new RuntimeException("Tài khoản không tồn tại");
        }
        if (userEntity.get().getDeleted()) {
            throw new RuntimeException("Tài khoản đã bị xóa");
        }
        if (userEntity.get().getStatus() == 2) {
            throw new RuntimeException("Tài khoản đã bị tạm ngưng");
        }
        if(!authRequest.getPassword().equals(userEntity.get().getPassword())) {
            throw new RuntimeException("Sai mật khẩu, vui lòng nhập lại!");
        }

        List<ProfileResponse.RoleInfo.Permission> permissionList = permissionRepository.getByRoleId(userEntity.get().getRoleId())
                .stream().map(ProfileResponse.RoleInfo.Permission::new).toList();
        List<String> permissions = permissionList.stream().map(ProfileResponse.RoleInfo.Permission::getName).toList();
        String token = jwtUtil.generateToken(authRequest.getUsername(), permissions, userEntity.get().getId(), userEntity.get().getAccountType());
        String refreshToken = jwtUtil.generateRefreshToken(authRequest.getUsername());

        AuthResponse response = new AuthResponse();
        response.setAccessToken(token);
        response.setRefreshToken(refreshToken);

        return Response.of(response);
    }

    @Override
    public Response<AuthResponse> refresh(RefreshTokenRequest tokenRequest) {
        String refreshToken = tokenRequest.getRefreshToken();

        if (!jwtUtil.validateToken(refreshToken)) {
            throw new RuntimeException("Refresh token không hợp lệ");
        }
        String username = jwtUtil.getUsernameFromToken(refreshToken);
        Optional<UserEntity> userEntity = userRepository.findByUsername(username);
        if (userEntity.isEmpty()) {
            throw new RuntimeException("Tài khoản không tồn tại");
        }
        //lấy danh sách nhóm quyền để add vào token
        List<ProfileResponse.RoleInfo.Permission> permissionList = permissionRepository.getByRoleId(userEntity.get().getRoleId())
                .stream().map(ProfileResponse.RoleInfo.Permission::new).toList();
        List<String> permissions = permissionList.stream().map(ProfileResponse.RoleInfo.Permission::getName).toList();
        String newAccessToken = jwtUtil.generateToken(username, permissions, userEntity.get().getId(), userEntity.get().getAccountType());
        String newRefreshToken = jwtUtil.generateRefreshToken(username); // Optional: làm mới luôn

        AuthResponse response = new AuthResponse();
        response.setAccessToken(newAccessToken);
        response.setRefreshToken(newRefreshToken);

        return Response.of(response);

    }
    @Override
    public Response<ProfileResponse> getProfileUser(String token) {
        if (!jwtUtil.validateToken(token)) {
            throw new RuntimeException("Token không hợp lệ");
        }

        String username = jwtUtil.getUsernameFromToken(token);
        Optional<UserEntity> userEntity = userRepository.findByUsername(username);
        if (userEntity.isEmpty()) {
            throw new RuntimeException("Người dùng không tồn tại");
        }
        ProfileResponse profileResponse = new ProfileResponse(
                userEntity.get().getId(),
                userEntity.get().getEmail(),
                userEntity.get().getUsername(),
                userEntity.get().getPhoneNumber(),
                userEntity.get().getAddress(),
                userEntity.get().getFullName(),
                userEntity.get().getStatus(),
                userEntity.get().getAvatar(),
                userEntity.get().getAccountType()
        );


        //set nhóm quyền
        Optional<RoleEntity> roleEntity = roleRepository.findById(userEntity.get().getRoleId());
        if (roleEntity.isEmpty()) {
            throw new RuntimeException("Người dùng không có nhóm quyền");
        }
        ProfileResponse.RoleInfo roleInfo = new ProfileResponse.RoleInfo();
        roleInfo.setId(roleEntity.get().getId());
        roleInfo.setName(roleEntity.get().getName());

        //set danh sách quyền
        List<ProfileResponse.RoleInfo.Permission> permissionList = permissionRepository.getByRoleId(roleEntity.get().getId())
                .stream().map(ProfileResponse.RoleInfo.Permission::new).toList();
        roleInfo.setPermissions(permissionList);
        profileResponse.setRoleInfo(roleInfo);
        return Response.of(profileResponse);
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest resetPasswordRequest, String userId) {
        Optional<UserEntity> userEntity = userRepository.findById(userId);
        if (userEntity.isEmpty()) {
            throw new RuntimeException("Người dùng không tồn tại");
        }
        //check password cũ có khớp không
        if (!passwordEncoder.matches(userEntity.get().getPassword(), resetPasswordRequest.getOldPassword())) {
            throw new RuntimeException("Mật khẩu cũ không trùng khớp");
        }
        //update password mới
        userEntity.get().setPassword(encrypt(resetPasswordRequest.getNewPassword()));
        userRepository.save(userEntity.get());
        log.info("Đổi mật khẩu thành công");
    }
}
