package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.PermissionEntity;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PermissionRepository extends JpaRepository<PermissionEntity, String> {
    @Query(value = """
      select p.id as permissionId, p.name as permissionName, p.description as description
      from PermissionEntity p
    """)
    List<Tuple> getAll();

    @Query(value = """
      select p.id as permissionId, p.name as permissionName, p.description as description
      from PermissionEntity p
      join RolePermissionEntity rp on rp.permissionId = p.id
      where rp.roleId = :roleId and rp.deleted = false
    """)
    List<Tuple> getByRoleId(String roleId);



}
