package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.request.CreateRoleRequest;
import DATN.carviet.com.application.command.response.ListPermissionResponse;
import DATN.carviet.com.application.command.response.ListRolePermissionResponse;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface PermissionService {
    Response<List<ListPermissionResponse>> getAllPermission();
    Response<List<ListRolePermissionResponse>> selectRole();
    RestCodecSystemApplicationPage<ListRolePermissionResponse> getAllRole(String roleName,  Pageable pageable);
    void createRole(CreateRoleRequest createRoleRequest);
    void updateRole(String roleId, CreateRoleRequest createRoleRequest);
    void deleteRole(String roleId);
}
