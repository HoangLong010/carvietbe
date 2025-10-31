package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.RolePermissionEntity;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermissionEntity, String> {
    @Query(value = """
      select rp.roleId as roleId, rp.permissionId as permissionId, p.name as permissionName, p.description as description
      from RolePermissionEntity rp
      join PermissionEntity p on p.id = rp.permissionId
      where rp.roleId in (:roleIds) and rp.deleted = false
    """)
    List<Tuple> findByRoleIds(List<String> roleIds);

    @Query(value = """
      select rp from RolePermissionEntity rp
      join RoleEntity r on r.id = rp.roleId
      where rp.permissionId in (:permissionIds)
      and rp.deleted = false
    """)

    List<RolePermissionEntity> findByPermissionIds(List<String> permissionIds);
}
