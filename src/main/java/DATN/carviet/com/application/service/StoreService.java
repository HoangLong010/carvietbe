package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.response.DetailStoreResponse;
import DATN.carviet.com.application.command.response.ListStoreResponse;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import org.springframework.data.domain.Pageable;


public interface StoreService {
    RestCodecSystemApplicationPage<ListStoreResponse> getAllStore(String address, Pageable pageable);
    DetailStoreResponse getDetailStore(String id);
}
