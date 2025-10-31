package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.request.FilterTaskHistoryRequest;
import DATN.carviet.com.application.command.request.TaskHistoryRequest;
import DATN.carviet.com.application.command.response.ListTaskResponse;
import DATN.carviet.com.application.command.response.TaskHistoryResponse;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TaskHistoryService {
    void createTaskHistory(TaskHistoryRequest request);
    RestCodecSystemApplicationPage<TaskHistoryResponse> search(FilterTaskHistoryRequest filterTaskHistoryRequest,Pageable pageable);
    List<ListTaskResponse> listTask();
}
