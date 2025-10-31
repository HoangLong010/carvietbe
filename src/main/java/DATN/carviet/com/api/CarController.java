package DATN.carviet.com.api;

import DATN.carviet.com.application.command.request.CreateCarRequest;
import DATN.carviet.com.application.command.request.UpdateCarRequest;
import DATN.carviet.com.application.command.response.CarDetailResponse;
import DATN.carviet.com.application.command.response.ListCarResponse;
import DATN.carviet.com.application.service.CarService;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;


@RestController
@RequestMapping("/api/v1")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CarController {
    CarService carService;

    @GetMapping("/car/get-all")
    public Mono<Response<RestCodecSystemApplicationPage<ListCarResponse>>> findAllCar(
            @RequestHeader(value = "dealerId", required = false) String dealerId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "minPrice", required = false) Long minPrice,
            @RequestParam(value = "maxPrice", required = false) Long maxPrice,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "brandId", required = false) String brandId,
            @RequestParam(value = "color", required = false) String color,
            @RequestParam(value = "bodyStyle", required = false) String bodyStyle,
            @RequestParam(value = "origin", required = false) String origin,
            @RequestParam(value = "fuelType", required = false) String fuelType,
            @RequestParam(value = "seats", required = false) Integer seats,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        RestCodecSystemApplicationPage<ListCarResponse> data = carService.getAllCar(title, dealerId, status, minPrice, maxPrice, year, brandId, color, bodyStyle, origin, fuelType, seats, location, pageable);
        return Mono.just(Response.of(data).success("Thành công", 200));
    }

    @GetMapping("/car/detail/{id}")
    public Mono<Response<CarDetailResponse>> getCarDetail(@PathVariable String id) {
        CarDetailResponse response = carService.getCarDetail(id);
        return Mono.just(Response.of(response).success("Thành công", 200));
    }

    @PostMapping(value = "/car/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<Response<Object>> createCar(
            @ModelAttribute CreateCarRequest request,
            @RequestHeader("dealerId") String dealerId
    ) {
        return carService.createCar(request, dealerId);
    }

    @PostMapping(value = "/car/update/{carId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Mono<Response<Object>> updateCar(
            @PathVariable("carId") String carId,
            @RequestPart("title") String title,
            @RequestPart("description") String description,
            @RequestPart("brandId") String brandId,
            @RequestPart("model") String model,
            @RequestPart("variant") String variant,
            @RequestPart("year") String year,
            @RequestPart("price") String price,
            @RequestPart("status") String status,
            @RequestPart("location") String location,
            @RequestPart("mileage") String mileage,
            @RequestPart("color") String color,
            @RequestPart("fuelType") String fuelType,
            @RequestPart("transmission") String transmission,
            @RequestPart("bodyStyle") String bodyStyle,
            @RequestPart("seats") String seats,
            @RequestPart("horsepower") String horsepower,
            @RequestPart("torque") String torque,
            @RequestPart("drivetrain") String drivetrain,
            @RequestPart("engineCapacity") String engineCapacity,
            @RequestPart("engineType") String engineType,
            @RequestPart("fuelConsumption") String fuelConsumption,
            @RequestPart("airbags") String airbags,
            @RequestPart("registeredUntil") String registeredUntil,
            @RequestPart("origin") String origin,
            @RequestPart(value = "keepImageIds", required = false) String keepImageIds,
            @RequestPart(value = "newImages", required = false) Flux<FilePart> newImages,
            @RequestHeader("dealerId") String dealerId
    ) {
        UpdateCarRequest request = new UpdateCarRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setBrandId(brandId);
        request.setModel(model);
        request.setVariant(variant);
        request.setYear(Integer.parseInt(year));
        request.setPrice(Long.parseLong(price));
        request.setStatus(Integer.parseInt(status));
        request.setLocation(location);
        request.setMileage(Integer.parseInt(mileage));
        request.setColor(color);
        request.setFuelType(fuelType);
        request.setTransmission(transmission);
        request.setBodyStyle(bodyStyle);
        request.setSeats(Integer.parseInt(seats));
        request.setHorsepower(Integer.parseInt(horsepower));
        request.setTorque(Integer.parseInt(torque));
        request.setDrivetrain(drivetrain);
        request.setEngineCapacity(Integer.parseInt(engineCapacity));
        request.setEngineType(engineType);
        request.setFuelConsumption(Integer.parseInt(fuelConsumption));
        request.setAirbags(Integer.parseInt(airbags));
        request.setRegisteredUntil(registeredUntil);
        request.setOrigin(origin);

        if (keepImageIds != null && !keepImageIds.isEmpty()) {
            request.setKeepImageIds(Arrays.asList(keepImageIds.split(",")));
        }

        return newImages.collectList()
                .defaultIfEmpty(List.of())
                .flatMap(files -> {
                    request.setNewImages(files);
                    return carService.updateCar(carId, request, dealerId);
                })
                .thenReturn(Response.ok().success("Cập nhật thành công", 200));
    }



    @PostMapping("/car/delete/{carId}")
    public Mono<Response<Object>> deleteCar(
            @PathVariable("carId") String carId,
            @RequestHeader(value = "dealerId") String dealerId
    ) {
        carService.deleteCar(carId, dealerId);
        return Mono.just(Response.ok().success("Xoá thành công", 201));
    }
}
