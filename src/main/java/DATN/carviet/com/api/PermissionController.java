package DATN.carviet.com.api;

import DATN.carviet.com.application.command.request.CreateRoleRequest;
import DATN.carviet.com.application.command.response.ListPermissionResponse;
import DATN.carviet.com.application.command.response.ListRolePermissionResponse;
import DATN.carviet.com.application.service.PermissionService;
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
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PermissionController {
    PermissionService permissionService;

    @Operation(summary = "Danh sách quyền")
    @GetMapping("/permission/get-all")
    public Mono<Response<List<ListPermissionResponse>>> findAllPermission(
    ) {
        List<ListPermissionResponse> data = permissionService.getAllPermission().getData();
        return Mono.just(Response.of(data).success("Thành công", 200));
    }

    @Operation(summary = "Danh sách nhóm quyền select")
    @GetMapping("/role/select")
    public Mono<Response<List<ListRolePermissionResponse>>> roleSelect(
    ) {
        List<ListRolePermissionResponse> data = permissionService.selectRole().getData();
        return Mono.just(Response.of(data).success("Thành công", 200));
    }

    @Operation(summary = "Danh sách nhóm quyền")
    @GetMapping("/role/get-all")
    public Mono<Response<RestCodecSystemApplicationPage<ListRolePermissionResponse>>> findAllRole(
            @RequestParam(value = "roleName", required = false) String roleName,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        RestCodecSystemApplicationPage<ListRolePermissionResponse> data = permissionService.getAllRole(roleName, pageable);
        return Mono.just(Response.of(data).success("Thành công", 200));
    }

    @Operation(summary = "thêm mới nhóm quyền")
    @PostMapping("/role/create")
    public Mono<Response<Object>> createRole(
            @RequestBody CreateRoleRequest createRoleRequest
    ) {
        permissionService.createRole(createRoleRequest);
        return Mono.just(Response.ok().success("Thêm mới thành công", 201));
    }

    @Operation(summary = "cập nhật nhóm quyền")
    @PostMapping("/role/update/{roleId}")
    public Mono<Response<Object>> createRole(
            @PathVariable("roleId") String roleId,
            @RequestBody CreateRoleRequest createRoleRequest
    ) {
        permissionService.updateRole(roleId, createRoleRequest);
        return Mono.just(Response.ok().success("Cập nhật thành công", 201));
    }

    @Operation(summary = "Xóa nhóm quyền")
    @PostMapping("/role/delete/{roleId}")
    public Mono<Response<Object>> deleteRole(
            @PathVariable("roleId") String roleId
    ) {
        permissionService.deleteRole(roleId);
        return Mono.just(Response.ok().success("Xóa thành công", 201));
    }


}
