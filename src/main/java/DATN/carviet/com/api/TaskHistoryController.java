package DATN.carviet.com.api;

import DATN.carviet.com.application.command.request.FilterTaskHistoryRequest;
import DATN.carviet.com.application.command.response.ListTaskResponse;
import DATN.carviet.com.application.command.response.TaskHistoryResponse;
import DATN.carviet.com.application.service.TaskHistoryService;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import codec.common.Response;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TaskHistoryController {
    TaskHistoryService taskHistoryService;
    @PostMapping("/task-history/get-all")
    public Mono<Response<RestCodecSystemApplicationPage<TaskHistoryResponse>>> search(
            @RequestBody FilterTaskHistoryRequest filterTaskHistoryRequest,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        RestCodecSystemApplicationPage<TaskHistoryResponse> list = taskHistoryService.search(filterTaskHistoryRequest, pageable);
        return Mono.just(Response.of(list).success("Thành công", 200));
    }

    @Operation(summary = "select tác vụ")
    @GetMapping("/task-history/select")
    public Mono<Response<List<ListTaskResponse>>> listTask(
    ) {
        List<ListTaskResponse> list = taskHistoryService.listTask();
        return Mono.just(Response.of(list).success("Thành công", 200));
    }
}
