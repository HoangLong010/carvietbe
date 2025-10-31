package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.request.CreateBrandRequest;
import DATN.carviet.com.application.command.request.TaskHistoryRequest;
import DATN.carviet.com.application.command.request.UpdateBrandRequest;
import DATN.carviet.com.application.command.response.ListBrandResponse;
import DATN.carviet.com.application.command.response.SelectBrandResponse;
import DATN.carviet.com.application.service.BrandService;
import DATN.carviet.com.application.service.TaskHistoryService;
import DATN.carviet.com.domain.entity.BrandEntity;
import DATN.carviet.com.domain.entity.UserEntity;
import DATN.carviet.com.domain.repository.BrandRepository;
import DATN.carviet.com.domain.repository.UserRepository;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPage;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPageable;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import jakarta.persistence.Tuple;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BrandServiceImpl implements BrandService {
    BrandRepository brandRepository;
    TaskHistoryService taskHistoryService;
    UserRepository userRepository;

    @Override
    public RestCodecSystemApplicationPage<ListBrandResponse> getAllBrands(String dealerId, String brandName, Pageable pageable) {
        Page<Tuple> page = brandRepository.getAllBrand(brandName, dealerId, pageable);
        List<ListBrandResponse> responses = page.stream().map(ListBrandResponse::new).toList();
        long currentCount = page.getTotalElements();
        CodecSystemApplicationPageable codecPageable = new CodecSystemApplicationPageable(pageable.getPageNumber(), pageable.getPageSize());
        return RestCodecSystemApplicationPage.from(CodecSystemApplicationPage
                .of(responses, codecPageable, currentCount), brand -> brand);
    }

    @Override
    public void createBrand(CreateBrandRequest request, String dealerId) {
        try {
            Optional<UserEntity> existingDealer = userRepository.findById(dealerId);
            if (existingDealer.isEmpty()) {
                throw new RuntimeException("Đại lý không tồn tại");
            }

            if(existingDealer.get().getAccountType() != 3){
                throw new RuntimeException("Đây không phải là đại lý");
            }

            if (!dealerId.equals(existingDealer.get().getId())) {
                throw new RuntimeException("Không có quyền thêm hãng xe cho đại lý khác");
            }

            if(brandRepository.existsByBrandNameAndDealerId(request.getBrandName(), dealerId)) {
                throw new RuntimeException("Hãng xe đã tồn tại trong đại lý này");
            }

            BrandEntity brandEntity = new BrandEntity();
            brandEntity.setDealerId(dealerId);
            brandEntity.setBrandName(request.getBrandName());
            brandRepository.save(brandEntity);
            try {
                taskHistoryService.createTaskHistory(
                        new TaskHistoryRequest("Thêm mới hãng xe: " + request.getBrandName() + " thành công", "Thêm mới hãng xe")
                );
            } catch (Exception e) {
                log.error("Lưu lịch sử thất bại: {}", e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void updateBrand(String id, UpdateBrandRequest request, String dealerId) {
        try {
            BrandEntity brandEntity = brandRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hãng xe theo id: " + id));

            if (!brandEntity.getDealerId().equals(dealerId)) {
                throw new RuntimeException("Không có quyền cập nhật hãng xe của đại lý khác");
            }
            brandEntity.setDealerId(dealerId);
            brandEntity.setBrandName(request.getBrandName());
            brandRepository.save(brandEntity);

            try {
                taskHistoryService.createTaskHistory(
                        new TaskHistoryRequest("Cập nhật hãng xe: " + request.getBrandName() + " thành công", "Cập nhật hãng xe")
                );
            } catch (Exception e) {
                log.error("Lưu lịch sử thất bại: {}", e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi khi cập nhật: " + e.getMessage());
        }
    }


    @Override
    public void deleteBrand(String id, String dealerId) {
        try {
            BrandEntity brandEntity = brandRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy hãng xe theo id: " + id));

            if (!brandEntity.getDealerId().equals(dealerId)) {
                throw new RuntimeException("Không có quyền xoá hãng xe của đại lý khác");
            }
            brandEntity.setDeleted(true); // Soft delete
            brandRepository.save(brandEntity);

            try {
                taskHistoryService.createTaskHistory(
                        new TaskHistoryRequest("Xoá hãng xe: " + brandEntity.getBrandName() + " thành công", "Xoá hãng xe")
                );
            } catch (Exception e) {
                log.error("Lưu lịch sử thất bại: {}", e.getMessage());
            }
        } catch (Exception e) {
            throw new RuntimeException("Gặp lỗi khi xoá: " + e.getMessage());
        }
    }



}
