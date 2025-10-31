package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.response.SelectBrandResponse;
import DATN.carviet.com.application.service.MasterDataService;
import DATN.carviet.com.domain.repository.BrandRepository;
import codec.common.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterDataServiceImpl implements MasterDataService {
    private final BrandRepository brandRepository;

    @Override
    public Response<List<SelectBrandResponse>> selectBrands(String dealerId) {
        List<SelectBrandResponse> response = brandRepository.selectBrandByDealerId(dealerId).stream().map(SelectBrandResponse::new).toList();
        return Response.of(response).success("Thành công", 200);
    }
}
