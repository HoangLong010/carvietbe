package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.request.CreateBrandRequest;
import DATN.carviet.com.application.command.request.UpdateBrandRequest;
import DATN.carviet.com.application.command.response.ListBrandResponse;
import DATN.carviet.com.application.command.response.SelectBrandResponse;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import org.jooq.Select;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BrandService {
    RestCodecSystemApplicationPage<ListBrandResponse> getAllBrands(String dealerId, String brandName, Pageable pageable);
    void createBrand(CreateBrandRequest request, String dealerId);
    void updateBrand(String id, UpdateBrandRequest request, String dealerId);
    void deleteBrand(String id, String dealerId);
}
