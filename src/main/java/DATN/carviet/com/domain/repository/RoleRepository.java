package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.RoleEntity;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<RoleEntity, String> {
    @Query(value = """
  select r.id as roleId, r.name as roleName from RoleEntity r
  where r.deleted = false
""")
    List<Tuple> selectRole();

    @Query(value = """
  select r.id as roleId, r.name as roleName from RoleEntity r
  where (:roleName IS NULL OR :roleName ILIKE '' OR r.name ILIKE CONCAT('%', :roleName, '%'))
  and r.deleted = false
""")
    Page<Tuple> getAll(String roleName, Pageable pageable);


    Optional<RoleEntity> findByNameAndDeletedIsFalse(String roleName);

    @Query("""
select r.id from RoleEntity r where r.name = :roleName
""")
    String findByIdDealer(String roleName);

    @Query("""
select r.id from RoleEntity r where r.name = :roleName
""")
    String findByIdUser(String roleName);

}
