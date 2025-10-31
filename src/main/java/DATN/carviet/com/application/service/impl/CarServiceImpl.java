package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.request.CreateCarRequest;
import DATN.carviet.com.application.command.request.TaskHistoryRequest;
import DATN.carviet.com.application.command.request.UpdateCarRequest;
import DATN.carviet.com.application.command.response.CarDetailResponse;
import DATN.carviet.com.application.command.response.ListCarResponse;
import DATN.carviet.com.application.service.CarService;
import DATN.carviet.com.application.service.TaskHistoryService;
import DATN.carviet.com.config.S3Service;
import DATN.carviet.com.domain.entity.CarEntity;
import DATN.carviet.com.domain.entity.CarImageEntity;
import DATN.carviet.com.domain.entity.StoreEntity;
import DATN.carviet.com.domain.repository.BrandRepository;
import DATN.carviet.com.domain.repository.CarImageRepository;
import DATN.carviet.com.domain.repository.CarRepository;
import DATN.carviet.com.domain.repository.StoresRepository;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPage;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPageable;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CarServiceImpl implements CarService {
    private final CarRepository carRepository;
    private final TaskHistoryService taskHistoryService;
    private final S3Service s3Service;
    private final CarImageRepository carImageRepository;
    private final StoresRepository storesRepository;
    private final BrandRepository brandRepository;

    @Override
    public RestCodecSystemApplicationPage<ListCarResponse> getAllCar(String title, String dealerId, Integer status, Long minPrice, Long maxPrice, Integer year, String brandId, String color, String bodyStyle, String origin, String fuelType, Integer seats, String location, Pageable pageable) {
        Page<Tuple> page = carRepository.getAllCar(title, dealerId, status, minPrice, maxPrice, year, brandId, color, bodyStyle, origin, fuelType, seats,location, pageable);
        List<ListCarResponse> responses = page.stream().map(ListCarResponse::new).toList();

        List<String> carIds = responses.stream().map(ListCarResponse::getCarId).toList();
        List<Tuple> imageTuples = carImageRepository.getImageByCarIds(carIds);
        List<ListCarResponse.Image> images = imageTuples.stream().map(ListCarResponse.Image::new).toList();
        Map<String, List<ListCarResponse.Image>> imageMap = images.stream().collect(Collectors.groupingBy(ListCarResponse.Image::getCarId));

        List<String> dealerIds = responses.stream().map(ListCarResponse::getDealerId).toList();
        List<Tuple> storeTuples = storesRepository.getStoreByIds(dealerIds);
        List<ListCarResponse.Store> stores = storeTuples.stream().map(ListCarResponse.Store::new).toList();
        Map<String, ListCarResponse.Store> storeMap = stores.stream()
                .collect(Collectors.toMap(ListCarResponse.Store::getId, s -> s));

        responses.forEach(c -> {
            c.setImages(imageMap.getOrDefault(c.getCarId(), List.of()));
            c.setStore(storeMap.get(c.getDealerId()));
        });
        long currentCount = page.getTotalElements();
        CodecSystemApplicationPageable codecPageable = new CodecSystemApplicationPageable(pageable.getPageNumber(), pageable.getPageSize());
        return RestCodecSystemApplicationPage.from(CodecSystemApplicationPage
                .of(responses, codecPageable, currentCount), car -> car);
    }

    @Override
    public CarDetailResponse getCarDetail(String carId) {
        Tuple tuple = carRepository.getCarDetailById(carId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy xe với id: " + carId));
        CarDetailResponse response = new CarDetailResponse(tuple);

        List<Tuple> imageTuples = carImageRepository.getImageByCarIds(List.of(carId));

        List<CarDetailResponse.Image> images = imageTuples.stream()
                .map(imageTuple -> new CarDetailResponse.Image(
                        imageTuple.get("id", String.class),
                        imageTuple.get("carId", String.class),
                        imageTuple.get("imageUrl", String.class)
                ))
                .collect(Collectors.toList());
        response.setImages(images);

        String dealerId = response.getDealerId();
        if (dealerId != null) {
            List<Tuple> storeTuples = storesRepository.getStoreByIdsDetail(List.of(dealerId));
            if (!storeTuples.isEmpty()) {
                Tuple storeTuple = storeTuples.get(0);
                CarDetailResponse.Store store = new CarDetailResponse.Store(
                        storeTuple.get("id", String.class),
                        storeTuple.get("storeName", String.class),
                        storeTuple.get("address", String.class),
                        storeTuple.get("phone", String.class),
                        storeTuple.get("bannerUrl", String.class)
                );
                response.setStore(store);
            }
        }
        return response;
    }

    public Mono<Response<Object>> createCar(CreateCarRequest request, String dealerId) {
        return Mono.defer(() -> {

            return Mono.fromCallable(() -> {
                        Optional<CarEntity> existingCar = carRepository
                                .findByDealerIdAndBrandIdAndModelAndVariantAndYear(
                                        dealerId, request.getBrandId(), request.getModel(), request.getVariant(), request.getYear()
                                );

                        Optional<StoreEntity> existingStore = storesRepository.findById(dealerId);
                        if (existingStore.isEmpty()) {
                            throw new RuntimeException("DealerId không tồn tại trong hệ thống cửa hàng");
                        }
                        if (existingCar.isPresent()) {
                            throw new RuntimeException("Xe đã tồn tại trong hệ thống");
                        }

                        if (request.getImages() != null && request.getImages().size() > 15) {
                            throw new RuntimeException("Chỉ được upload tối đa 15 ảnh");
                        }

                        // ✅ Lưu xe vào DB (blocking)
                        CarEntity car = new CarEntity();
                        car.setDealerId(dealerId);
                        car.setTitle(request.getTitle());
                        car.setDescription(request.getDescription());
                        car.setBrandId(request.getBrandId());
                        String brandName = brandRepository.findBrandNameById(request.getBrandId());
                        car.setBrandName(brandName);
                        car.setModel(request.getModel());
                        car.setVariant(request.getVariant());
                        car.setYear(request.getYear());
                        car.setPrice(request.getPrice());
                        car.setStatus(request.getStatus());
                        car.setLocation(request.getLocation());
                        car.setMileage(request.getMileage());
                        car.setColor(request.getColor());
                        car.setFuelType(request.getFuelType());
                        car.setTransmission(request.getTransmission());
                        car.setBodyStyle(request.getBodyStyle());
                        car.setSeats(request.getSeats());
                        car.setHorsepower(request.getHorsepower());
                        car.setTorque(request.getTorque());
                        car.setDrivetrain(request.getDrivetrain());
                        car.setEngineCapacity(request.getEngineCapacity());
                        car.setEngineType(request.getEngineType());
                        car.setFuelConsumption(request.getFuelConsumption());
                        car.setAirbags(request.getAirbags());
                        car.setRegisteredUntil(request.getRegisteredUntil());
                        car.setOrigin(request.getOrigin());
                        carRepository.save(car); // Blocking
                        return car;
                    })
                    .subscribeOn(Schedulers.boundedElastic()) // ⚡ Chạy trên threadpool riêng
                    .flatMap(car ->
                            Flux.fromIterable(request.getImages())
                                    .flatMap(file -> s3Service.uploadFile(file, "cars/" + dealerId + "/" + car.getId())
                                            .flatMap(url -> Mono.fromCallable(() -> {
                                                                CarImageEntity img = new CarImageEntity();
                                                                img.setCarId(car.getId());
                                                                img.setImageUrl(url);
                                                                carImageRepository.save(img);
                                                                return url;
                                                            })
                                                            .subscribeOn(Schedulers.boundedElastic())
                                            )
                                    )
                                    .collectList()
                                    .doOnNext(urls -> {
                                        log.info("✅ Upload {} ảnh thành công", urls.size());
                                        taskHistoryService.createTaskHistory(new TaskHistoryRequest(
                                                "Thêm mới xe brand: " + request.getBrandId() +
                                                        ", model: " + request.getModel() +
                                                        ", year: " + request.getYear() + " thành công",
                                                "Thêm xe"
                                        ));
                                    })
                                    .thenReturn(Response.ok().success("Thêm mới thành công", 201))
                    )
                    .onErrorResume(e -> {
                        log.error("❌ Lỗi khi thêm xe: {}", e.getMessage());
                        return Mono.just(Response.ok().fail("Thất bại", 400));
                    });
        });
    }



    @Override
    @Transactional
    public Mono<Response<Object>> updateCar(String carId, UpdateCarRequest request, String dealerId) {
        return Mono.defer(() -> Mono.fromCallable(() -> {
                            CarEntity car = carRepository.findById(carId)
                                    .orElseThrow(() -> new RuntimeException("Xe không tồn tại"));

                            Optional<CarEntity> existingCar = carRepository
                                    .findByDealerIdAndBrandIdAndModelAndVariantAndYear(
                                            dealerId, request.getBrandId(), request.getModel(), request.getVariant(), request.getYear());
                            if (existingCar.isPresent() && !existingCar.get().getId().equals(carId)) {
                                throw new RuntimeException("Xe đã tồn tại trong hệ thống");
                            }

                            // 🔹 3. Cập nhật thông tin cơ bản
                            car.setTitle(request.getTitle());
                            car.setDescription(request.getDescription());
                            car.setBrandId(request.getBrandId());
                            String brandName = brandRepository.findBrandNameById(request.getBrandId());
                            car.setBrandName(brandName);
                            car.setModel(request.getModel());
                            car.setVariant(request.getVariant());
                            car.setYear(request.getYear());
                            car.setPrice(request.getPrice());
                            car.setStatus(request.getStatus());
                            car.setLocation(request.getLocation());
                            car.setMileage(request.getMileage());
                            car.setColor(request.getColor());
                            car.setFuelType(request.getFuelType());
                            car.setTransmission(request.getTransmission());
                            car.setBodyStyle(request.getBodyStyle());
                            car.setSeats(request.getSeats());
                            car.setHorsepower(request.getHorsepower());
                            car.setTorque(request.getTorque());
                            car.setDrivetrain(request.getDrivetrain());
                            car.setEngineCapacity(request.getEngineCapacity());
                            car.setEngineType(request.getEngineType());
                            car.setFuelConsumption(request.getFuelConsumption());
                            car.setAirbags(request.getAirbags());
                            car.setRegisteredUntil(request.getRegisteredUntil());
                            car.setOrigin(request.getOrigin());
                            carRepository.save(car);

                            return car;
                        }).subscribeOn(Schedulers.boundedElastic())
                        .flatMap(car -> {

                            // 🔹 4. Xử lý cập nhật ảnh
                            return Mono.fromCallable(() -> carImageRepository.findAllByCarId(carId))
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .flatMapMany(existingImages -> {
                                        List<String> keepIds = request.getKeepImageIds() != null ? request.getKeepImageIds() : List.of();

                                        // 🧨 Xóa ảnh không còn trong danh sách keep
                                        existingImages.stream()
                                                .filter(img -> !keepIds.contains(img.getId()))
                                                .forEach(img -> {
                                                    try {
                                                        s3Service.deleteFile(img.getImageUrl());
                                                        carImageRepository.deleteById(img.getId());
                                                    } catch (Exception ex) {
                                                        log.error("❌ Lỗi khi xóa ảnh {}: {}", img.getImageUrl(), ex.getMessage());
                                                    }
                                                });

                                        // 🔹 Upload ảnh mới (nếu có)
                                        if (request.getNewImages() == null || request.getNewImages().isEmpty()) {
                                            return Flux.empty();
                                        }

                                        return Flux.fromIterable(request.getNewImages())
                                                .flatMap(file ->
                                                        s3Service.uploadFile(file, "cars/" + dealerId + "/" + carId)
                                                                .flatMap(url -> Mono.fromCallable(() -> {
                                                                    CarImageEntity img = new CarImageEntity();
                                                                    img.setCarId(carId);
                                                                    img.setImageUrl(url);
                                                                    carImageRepository.save(img);
                                                                    return url;
                                                                }).subscribeOn(Schedulers.boundedElastic()))
                                                );
                                    })
                                    .collectList()
                                    .doOnNext(newUrls -> {
                                        log.info("✅ Cập nhật {} ảnh mới cho xe {}", newUrls.size(), carId);
                                        taskHistoryService.createTaskHistory(new TaskHistoryRequest(
                                                "Cập nhật xe brand: " + request.getBrandId() +
                                                        ", model: " + request.getModel() +
                                                        ", year: " + request.getYear() + " thành công",
                                                "Cập nhật xe"
                                        ));
                                    })
                                    .thenReturn(Response.ok().success("Cập nhật thành công", 200));
                        }))
                .onErrorResume(e -> {
                    log.error("❌ Lỗi khi cập nhật xe: {}", e.getMessage());
                    return Mono.just(Response.ok().fail("Cập nhật thất bại: " + e.getMessage(), 400));
                });
    }


    @Override
    @Transactional
    public void deleteCar(String carId, String dealerId) {
        try {
            Optional<CarEntity> car = carRepository.findById(carId);
            if (car.isEmpty()) {
                throw new RuntimeException("Xe không tồn tại");
            }
            CarEntity carEntity = car.get();

            car.get().setDeleted(true);
            car.get().setModifiedDate(new Date());
            carRepository.save(car.get());

            try {
                taskHistoryService.createTaskHistory(
                        new TaskHistoryRequest(
                                "Xoá xe brand: " + car.get().getBrandId() + " ,model: " + car.get().getModel() + " ,year: " + car.get().getYear() +  " thành công", "Xoá xe"));
            } catch (Exception e) {
                log.error("Lưu lịch sử thất bại: {}", e.getMessage());
            }

        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi khi xóa xe: " + e.getMessage());
        }
    }
}
