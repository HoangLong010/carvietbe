package DATN.carviet.com.api;

import DATN.carviet.com.application.command.request.CreateBrandRequest;
import DATN.carviet.com.application.command.request.UpdateBrandRequest;
import DATN.carviet.com.application.command.response.ListBrandResponse;
import DATN.carviet.com.application.service.BrandService;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DealerBrandController {
    BrandService dealerBrandService;

    @GetMapping("/dealer-brand/get-all")
    public Mono<Response<RestCodecSystemApplicationPage<ListBrandResponse>>> getAllDealerBrand(
            @RequestHeader(value = "dealerId", required = false) String dealerId,
    @RequestParam(value = "brandName", required = false) String brandName,
    @RequestParam(value = "page", defaultValue = "0") int page,
    @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        RestCodecSystemApplicationPage<ListBrandResponse> data = dealerBrandService.getAllBrands(dealerId, brandName, pageable);
        return Mono.just(Response.of(data).success("Thành công", 200));
    }

    @PostMapping("/dealer-brand/create")
    public Mono<Response<Object>> createDealerBrand(
            @RequestHeader("dealerId") String dealerId,
            @RequestBody CreateBrandRequest request
    ){
        dealerBrandService.createBrand(request, dealerId);
        return Mono.just(Response.ok().success("Thêm mới thành công", 201));
    }

    @PostMapping("/dealer-brand/update/{dealerBrandId}")
    public Mono<Response<Object>> updateDealerBrand(
            @RequestHeader("dealerId") String dealerId,
            @PathVariable("dealerBrandId") String dealerBrandId,
            @RequestBody UpdateBrandRequest request
    ){
        dealerBrandService.updateBrand(dealerBrandId, request, dealerId);
        return Mono.just(Response.ok().success("Cập nhật thành công", 201));

    }

    @PostMapping("/dealer-brand/delete/{dealerBrandId}")
    public Mono<Response<Object>> deleteDealerBrand(
            @RequestHeader("dealerId") String dealerId,
            @PathVariable("dealerBrandId") String dealerBrandId
    ){
        dealerBrandService.deleteBrand(dealerBrandId, dealerId);
        return Mono.just(Response.ok().success("Xoá thành công", 201));
    }

}
