package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.BrandEntity;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BrandRepository extends JpaRepository<BrandEntity, String> {
    @Query(value = """
select b.id as id, b.brandName as brandName, b.dealerId as dealerId from BrandEntity b
where (:dealerId is null or :dealerId ilike '' or  b.dealerId = :dealerId)
and (:brandName is null or :brandName ilike '' or  b.brandName = :brandName)
and b.deleted = false
""")
    Page<Tuple> getAllBrand(String brandName, String dealerId,  Pageable pageable);
    boolean existsByBrandNameAndDealerId(String brandName, String dealerId);

    @Query("""
select b.brandName as brandName, b.dealerId as dealerId from BrandEntity b
join UserEntity u on b.dealerId = u.id
""")
    List<Tuple> listDealer();

    @Query(value = """
select b.brandName from BrandEntity b
where b.id = :brandId
and b.deleted = false
""")
    String findBrandNameById(String brandId);

    @Query(value = """
select b.id as id, b.brandName as name from BrandEntity b
where b.dealerId = :dealerId
and b.deleted = false
""")
    List<Tuple> selectBrandByDealerId(String dealerId);
}
