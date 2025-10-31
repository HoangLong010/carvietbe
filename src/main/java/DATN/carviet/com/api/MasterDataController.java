package DATN.carviet.com.api;

import DATN.carviet.com.application.command.response.SelectBrandResponse;
import DATN.carviet.com.application.service.MasterDataService;
import codec.common.Response;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MasterDataController {
    MasterDataService masterDataService;

    @GetMapping("/select/brand")
    public Mono<Response<List<SelectBrandResponse>>> selectBrand(
            @RequestHeader String dealerId
    ) {
        Response<List<SelectBrandResponse>> response = masterDataService.selectBrands(dealerId);
        return Mono.just(response);
    }
}
