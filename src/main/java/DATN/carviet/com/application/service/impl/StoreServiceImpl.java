package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.response.DetailStoreResponse;
import DATN.carviet.com.application.command.response.ListStoreResponse;
import DATN.carviet.com.application.service.StoreService;
import DATN.carviet.com.domain.repository.CarImageRepository;
import DATN.carviet.com.domain.repository.CarRepository;
import DATN.carviet.com.domain.repository.StoresRepository;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPage;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPageable;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import jakarta.persistence.Tuple;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoresRepository storesRepository;
    private final CarRepository carRepository;
    private final CarImageRepository carImageRepository;

    @Override
    public RestCodecSystemApplicationPage<ListStoreResponse> getAllStore(String address, Pageable pageable) {
        Page<Tuple> page = storesRepository.getAllByAddress(address, pageable);
        List<ListStoreResponse> responses = page.stream().map(ListStoreResponse::new).toList();
        long currentCount = page.getTotalElements();
        CodecSystemApplicationPageable codecPageable = new CodecSystemApplicationPageable(pageable.getPageNumber(), pageable.getPageSize());
        return RestCodecSystemApplicationPage.from(CodecSystemApplicationPage
                .of(responses, codecPageable, currentCount), s -> s);
    }

    @Override
    public DetailStoreResponse getDetailStore(String id) {
        // 1️⃣ Lấy thông tin cửa hàng
        Tuple storeTuple = storesRepository.getDetailStoreById(id);
        if (storeTuple == null) {
            return null; // hoặc throw NotFoundException("Không tìm thấy cửa hàng: " + id);
        }

        DetailStoreResponse response = new DetailStoreResponse(storeTuple);

        // 2️⃣ Lấy danh sách xe đã bán
        List<Tuple> soldTuples = carRepository.getCarByStoreIdSold(id);
        List<DetailStoreResponse.CarSold> carSoldList = soldTuples.stream()
                .map(DetailStoreResponse.CarSold::new)
                .toList();

        // 3️⃣ Lấy danh sách xe chưa bán
        List<Tuple> availableTuples = carRepository.getCarByStoreIdAvailable(id);
        List<DetailStoreResponse.CarAvailable> carAvailableList = availableTuples.stream()
                .map(DetailStoreResponse.CarAvailable::new)
                .toList();

        // 4️⃣ Gộp tất cả carId lại để lấy ảnh
        List<String> allCarIds = Stream.concat(
                carSoldList.stream().map(DetailStoreResponse.CarSold::getId),
                carAvailableList.stream().map(DetailStoreResponse.CarAvailable::getId)
        ).toList();

        if (!allCarIds.isEmpty()) {
            // 5️⃣ Lấy ảnh của tất cả xe trong cửa hàng
            List<Tuple> imageTuples = carImageRepository.getImageByCarIds(allCarIds);
            List<DetailStoreResponse.Image> images = imageTuples.stream()
                    .map(DetailStoreResponse.Image::new)
                    .toList();

            // 6️⃣ Gom nhóm ảnh theo carId
            Map<String, List<DetailStoreResponse.Image>> imageMap = images.stream()
                    .collect(Collectors.groupingBy(DetailStoreResponse.Image::getCarId));

            // 7️⃣ Gán ảnh cho từng xe
            carSoldList.forEach(car -> car.setImages(imageMap.getOrDefault(car.getId(), List.of())));
            carAvailableList.forEach(car -> car.setImages(imageMap.getOrDefault(car.getId(), List.of())));
        }

        response.setCarSoldList(carSoldList);
        response.setCarAvailableList(carAvailableList);
        response.setCarSold(carSoldList.size());
        response.setCarAvailable(carAvailableList.size());

        return response;
    }

}
