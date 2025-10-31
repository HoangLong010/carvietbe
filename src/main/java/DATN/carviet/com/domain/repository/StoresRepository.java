package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.StoreEntity;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoresRepository extends JpaRepository<StoreEntity, String> {
    Optional<StoreEntity> findByPhone(String phone);

    @Query("""
    SELECT s.id as id,
           s.storeName as storeName,
           s.address as address,
           s.phone as phone
    FROM StoreEntity s
    WHERE s.id IN :ids
""")
    List<Tuple> getStoreByIds(List<String> ids);

    @Query("""
    SELECT s.id as id,
           s.storeName as storeName,
           s.address as address,
           s.phone as phone,
           s.bannerUrl as bannerUrl
    FROM StoreEntity s
    WHERE s.id IN :ids
""")
    List<Tuple> getStoreByIdsDetail(List<String> ids);

    @Query(value = """
select s.id as id, s.storeName as storeName, s.address as address,
s.carSold as carSold, s.carAvailable as carAvailable, s.bannerUrl as bannerUrl,
s.logoUrl as logoUrl
from StoreEntity s
where (:address is null or :address ilike '' or s.address ilike concat('%', :address, '%'))
and s.status = 1
and s.deleted = false
""")
    Page<Tuple> getAllByAddress(String address, Pageable pageable);

    @Query(value = """
select s.id as id, s.createdDate as createdDate, s.storeName as storeName,
s.address as address, s.phone as phone, s.carSold as carSold, s.carAvailable as carAvailable,
s.logoUrl as logoUrl, s.bannerUrl as bannerUrl
from StoreEntity s
where s.id = :id
and s.deleted = false
""")
    Tuple getDetailStoreById(String id);

}
