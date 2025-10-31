package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.UserEntity;
import jakarta.persistence.Tuple;
import jakarta.persistence.TupleElement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, String> {

    Optional<UserEntity> findByUsernameAndRoleId(String fullName, String roleId);

    List<UserEntity> findByRoleId(String roleId);

    @Query(value = """
  select u.id as userId, u.roleId as roleId, u.username as username, u.fullName as fullName, u.email as email,
  u.phoneNumber as phoneNumber, u.status as status, u.createdDate as createdDate, u.avatar as avatar,
  u.modifiedDate as modifiedDate, u.address as address, u.accountType as accountType from UserEntity u
  where (:username IS NULL OR :username ILIKE '' OR u.username ILIKE CONCAT('%', :username, '%'))
  and (:status is null or u.status = :status)
  and (:accountType is null or u.accountType = :accountType)
  and u.deleted = false
""")
    Page<Tuple> getAllUser(String username, Integer status, Pageable pageable, Integer accountType);

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByPhoneNumber(String phoneNumber);

    @Query("""
select u.id as id, u.username as username from UserEntity u 
where u.accountType = 3 and u.deleted = false
""")
    List<Tuple> listDealer();
}
