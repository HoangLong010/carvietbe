package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.request.CreateCarRequest;
import DATN.carviet.com.application.command.request.UpdateCarRequest;
import DATN.carviet.com.application.command.response.CarDetailResponse;
import DATN.carviet.com.application.command.response.ListCarResponse;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;


public interface CarService {
    RestCodecSystemApplicationPage<ListCarResponse> getAllCar(
            String title,
            String dealerId,
            Integer status,
            Long minPrice,
            Long maxPrice,
            Integer year,
            String brand,
            String color,
            String bodyStyle,
            String origin,
            String fuelType,
            Integer seats,
            String location,
            Pageable pageable
    );

    CarDetailResponse getCarDetail(String carId);
    Mono<Response<Object>> createCar(CreateCarRequest request, String dealerId);
    Mono<Response<Object>> updateCar(String carId, UpdateCarRequest request, String dealerId);
    void deleteCar(String carId, String dealerId);
}
