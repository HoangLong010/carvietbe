package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.request.CreateRoleRequest;
import DATN.carviet.com.application.command.request.TaskHistoryRequest;
import DATN.carviet.com.application.command.response.ListPermissionResponse;
import DATN.carviet.com.application.command.response.ListRolePermissionResponse;
import DATN.carviet.com.application.service.PermissionService;
import DATN.carviet.com.application.service.TaskHistoryService;
import DATN.carviet.com.domain.entity.RoleEntity;
import DATN.carviet.com.domain.entity.RolePermissionEntity;
import DATN.carviet.com.domain.entity.UserEntity;
import DATN.carviet.com.domain.repository.*;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPage;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPageable;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {
    PermissionRepository permissionRepository;
    RoleRepository roleRepository;
    RolePermissionRepository rolePermissionRepository;
    UserRepository userRepository;
    TaskHistoryService taskHistoryService;

    @Override
    public Response<List<ListPermissionResponse>> getAllPermission() {
        List<ListPermissionResponse> responses = permissionRepository.getAll().stream().map(ListPermissionResponse::new).toList();
        return Response.of(responses);
    }

    @Override
    public Response<List<ListRolePermissionResponse>> selectRole() {
        List<ListRolePermissionResponse> responses = roleRepository.selectRole().stream().map(ListRolePermissionResponse::new).toList();
        return Response.of(responses);
    }

    @Override
    public RestCodecSystemApplicationPage<ListRolePermissionResponse> getAllRole(String roleName, Pageable pageable) {
        Page<Tuple> page = roleRepository.getAll(roleName, pageable);
        List<ListRolePermissionResponse> responses = page.stream().map(ListRolePermissionResponse::new).toList();
        List<String> roleIds = responses.stream().map(ListRolePermissionResponse::getRoleId).toList();
        List<ListRolePermissionResponse.Permission> permissionList = rolePermissionRepository.findByRoleIds(roleIds)
                .stream().map(ListRolePermissionResponse.Permission::new).toList();
        //map danh sách quyền thêm nhóm quyền
        Map<String, List<ListRolePermissionResponse.Permission>> permissionMaps = permissionList.stream()
                .collect(Collectors.groupingBy(ListRolePermissionResponse.Permission::getRoleId));
        responses.forEach(r -> {
            List<ListRolePermissionResponse.Permission> permissions = permissionMaps.get(r.getRoleId());
            r.setPermissions(permissions);
        });
        long currentCount = page.getTotalElements();
        CodecSystemApplicationPageable codecPageable = new CodecSystemApplicationPageable(pageable.getPageNumber(), pageable.getPageSize());
        return RestCodecSystemApplicationPage
                .from(CodecSystemApplicationPage
                        .of(responses, codecPageable, currentCount), role -> role);
    }

    @Override
    @Transactional
    public void createRole(CreateRoleRequest createRoleRequest) {
        try {
            Optional<RoleEntity> checkRole = roleRepository.findByNameAndDeletedIsFalse(createRoleRequest.getRoleName());
            if (checkRole.isPresent()) {
                throw new RuntimeException("Tên nhóm quyền đã tồn tại");
            }
            RoleEntity roleEntity = new RoleEntity();
            roleEntity.setName(createRoleRequest.getRoleName());
            roleRepository.save(roleEntity);
            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest( "Thêm nhóm quyền thành công, tên: " + roleEntity.getName(), "Thêm nhóm quyền"));
                log.info("Thêm nhóm quyền thành công, tên: " + roleEntity.getName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
            Response.ok();

        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void updateRole(String roleId, CreateRoleRequest createRoleRequest) {
        try {

            Optional<RoleEntity> roleEntity = roleRepository.findById(roleId);
            if (roleEntity.isEmpty()) {
                throw new RuntimeException("Nhóm quyền không tồn tại");
            }
            if (createRoleRequest.getRoleName() != null) {
                Optional<RoleEntity> checkRole = roleRepository.findByNameAndDeletedIsFalse(createRoleRequest.getRoleName());
                if (checkRole.isPresent()) {
                    throw new RuntimeException("Tên nhóm quyền đã tồn tại");
                }
                roleEntity.get().setName(createRoleRequest.getRoleName());
                roleRepository.save(roleEntity.get());
            }
            //check nhóm quyền muốn xóa
            if (!createRoleRequest.getPermissionOlds().isEmpty()) {
                List<RolePermissionEntity> rolePermissionEntityList = rolePermissionRepository.findByPermissionIds(createRoleRequest.getPermissionOlds());
                rolePermissionEntityList.forEach(r -> {
                    r.setDeleted(true);
                    r.setModifiedDate(new Date());
                });
                rolePermissionRepository.saveAll(rolePermissionEntityList);
            }

            //thêm quyền mới
            if (!createRoleRequest.getPermissionNews().isEmpty()) {
                List<RolePermissionEntity> rolePermissionEntityList = new ArrayList<>();
                createRoleRequest.getPermissionNews().forEach(per -> {
                    RolePermissionEntity rolePermissionEntity = new RolePermissionEntity();
                    rolePermissionEntity.setPermissionId(per);
                    rolePermissionEntity.setRoleId(roleId);
                    rolePermissionEntityList.add(rolePermissionEntity);
                });
                rolePermissionRepository.saveAll(rolePermissionEntityList);
            }
            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest( "Hiệu chỉnh nhóm quyền thành công, tên: " + roleEntity.get().getName(), "Hiệu chỉnh nhóm quyền"));
                log.info("Hiệu chỉnh nhóm quyền thành công, tên: " + roleEntity.get().getName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
            Response.ok();
        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }
    }

    @Override
    public void deleteRole(String roleId) {
        try {
            Optional<RoleEntity> roleEntity = roleRepository.findById(roleId);
            if (roleEntity.isEmpty()) {
                throw new RuntimeException("Nhóm quyền không tồn tại");
            }
            List<UserEntity> userEntityList = userRepository.findByRoleId(roleId);
            if (!userEntityList.isEmpty()) {
                throw new RuntimeException("Nhóm quyền đã được sử dụng");
            }
            roleEntity.get().setDeleted(true);
            roleEntity.get().setModifiedDate(new Date());
            roleRepository.save(roleEntity.get());
            try {
                taskHistoryService.createTaskHistory(new TaskHistoryRequest( "Xoá nhóm quyền thành công, tên: " + roleEntity.get().getName(), "Xoá nhóm quyền"));
                log.info("Xóa nhóm quyền thành công, tên: " + roleEntity.get().getName());
            } catch (Exception e) {
                log.error("Lỗi trong quá trình lưu log");
            }
            Response.ok();

        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }

    }
}
