package DATN.carviet.com.api;

import DATN.carviet.com.application.command.response.DetailStoreResponse;
import DATN.carviet.com.application.command.response.ListStoreResponse;
import DATN.carviet.com.application.service.StoreService;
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
public class StoreController {
    private final StoreService storeService;

    @GetMapping("/store/get-all")
    public Mono<RestCodecSystemApplicationPage<ListStoreResponse>> getAllStore(
           @RequestParam(value = "address", required = false) String address,
           @RequestParam(value = "page", defaultValue = "0") int page,
           @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        RestCodecSystemApplicationPage<ListStoreResponse> response = storeService.getAllStore(address, pageable);
        return Mono.just(Response.of(response).success("Thành công", 200).getData());
    }
    
    @GetMapping("/store/detail/{id}")
    public Mono<Response<DetailStoreResponse>> getStoreDetail(
            @PathVariable String id
    ) {
        DetailStoreResponse response = storeService.getDetailStore(id);
        return Mono.just(Response.of(response).success("Thành công", 200));
    }
}
