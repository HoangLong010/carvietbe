package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.CarImageEntity;
import jakarta.persistence.Tuple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarImageRepository extends JpaRepository<CarImageEntity, String> {

    @Query(value = """
select c.id as id, c.carId as carId, c.imageUrl as imageUrl from CarImageEntity c
where c.carId in (:carIds)
and c.deleted = false
""")
    List<Tuple> getImageByCarIds(@Param("carIds") List<String> carIds);

    List<CarImageEntity> findAllByCarId(String carId);
}
