package DATN.carviet.com.domain.repository;

import DATN.carviet.com.application.command.response.CarDetailResponse;
import DATN.carviet.com.domain.entity.CarEntity;
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<CarEntity, String> {
    Optional<CarEntity> findByDealerIdAndBrandIdAndModelAndVariantAndYear(String dealerId, String brand, String model, String variant, Integer year);

    @Query(value = """
            select c.id as carId,
                      c.dealerId as dealerId,
                      c.title as title,
                      c.description as description,
                      c.brandId as brandId,
                      c.brandName as brandName,
                      c.model as model,
                      c.variant as variant,
                      c.year as year,
                      c.price as price,
                      c.status as status,
                      c.location as location,
                      c.mileage as mileage,
                      c.color as color,
                      c.fuelType as fuelType,
                      c.transmission as transmission,
                      c.bodyStyle as bodyStyle,
                      c.origin as origin,
                      c.seats as seats,
                      c.horsepower as horsepower,
                      c.torque as torque,
                      c.drivetrain as drivetrain,
                      c.engineCapacity as engineCapacity,
                      c.engineType as engineType,
                      c.fuelConsumption as fuelConsumption,
                      c.airbags as airbags,
                      c.registeredUntil as registeredUntil from CarEntity c
            where (:dealerId is null or :dealerId ilike '' or c.dealerId = :dealerId)
            and (:title is null or :title ilike '' or lower(c.title) like lower(concat('%', :title, '%')) )
            and (:status is null or c.status = :status)
            and (:minPrice is null or c.price >= :minPrice)
            and (:maxPrice is null or c.price <= :maxPrice)
            and (:year is null or c.year = :year)
            and (:brandId is null or :brandId ilike '' or c.brandId = :brandId)
            and (:color is null or :color ilike '' or c.color = :color)
            and (:bodyStyle is null or :bodyStyle ilike '' or c.bodyStyle = :bodyStyle)
            and (:origin is null or :origin ilike '' or c.origin = :origin)
            and (:fuelType is null or :fuelType ilike '' or c.fuelType = :fuelType)
            and (:seats is null or c.seats = :seats)
            and (:location is null or :location ilike '' or c.location = :location)
            and c.deleted = false
            """)
    Page<Tuple> getAllCar(
            String title,
            String dealerId,
            Integer status,
            Long minPrice,
            Long maxPrice,
            Integer year,
            String brandId,
            String color,
            String bodyStyle,
            String origin,
            String fuelType,
            Integer seats,
            String location,
            Pageable pageable
            );

    @Query(value = """
        select 
            c.id as id,
            c.dealerId as dealerId,
            c.description as description,
            c.brandId as brandId,
            c.model as model,
            c.variant as variant,
            c.year as year,
            c.price as price,
            c.status as status,
            c.location as location,
            c.mileage as mileage,
            c.color as color,
            c.fuelType as fuelType,
            c.transmission as transmission,
            c.bodyStyle as bodyStyle,
            c.origin as origin,
            c.seats as seats,
            c.horsepower as horsepower,
            c.torque as torque,
            c.drivetrain as drivetrain,
            c.engineCapacity as engineCapacity,
            c.engineType as engineType,
            c.fuelConsumption as fuelConsumption,
            c.airbags as airbags,
            c.registeredUntil as registeredUntil from CarEntity c
        where c.id = :id
        and c.deleted = false
        """)
    Optional<Tuple> getCarDetailById(String id);


    @Query(value = """
select c.id as id, c.dealerId as storeId, c.title as name, 
c.price as price, c.seats as seat, c.mileage as mileage,
c.transmission as transmission, c.fuelType as fuelType,
c.origin as origin, c.airbags as airbags
from CarEntity c
where c.dealerId = :storeId
and c.sellStatus = 1
""")
    List<Tuple> getCarByStoreIdSold(String storeId); // xe đã bn

    @Query(value = """
select c.id as id, c.dealerId as storeId, c.title as name, 
c.price as price, c.seats as seat, c.mileage as mileage,
c.transmission as transmission, c.fuelType as fuelType,
c.origin as origin, c.airbags as airbags
from CarEntity c
where c.dealerId = :storeId
and c.sellStatus = 0
""")
    List<Tuple> getCarByStoreIdAvailable(String storeId); // xe chưa basn
}
