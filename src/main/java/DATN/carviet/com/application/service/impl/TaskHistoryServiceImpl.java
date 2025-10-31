package DATN.carviet.com.application.service.impl;

import DATN.carviet.com.application.command.request.FilterTaskHistoryRequest;
import DATN.carviet.com.application.command.request.TaskHistoryRequest;
import DATN.carviet.com.application.command.response.ListTaskResponse;
import DATN.carviet.com.application.command.response.TaskHistoryResponse;
import DATN.carviet.com.application.service.TaskHistoryService;
import DATN.carviet.com.common.utils.Utils;
import DATN.carviet.com.domain.entity.TaskHistoryEntity;
import DATN.carviet.com.domain.repository.TaskHistoryRepository;
import DATN.carviet.com.error.exception.NotFoundException;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPage;
import DATN.carviet.com.pagination.domain.CodecSystemApplicationPageable;
import DATN.carviet.com.pagination.infrastructure.primary.RestCodecSystemApplicationPage;
import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskHistoryServiceImpl implements TaskHistoryService {
    private final TaskHistoryRepository taskHistoryRepository;
    @Override
    public void createTaskHistory(TaskHistoryRequest request) {
        TaskHistoryEntity taskHistoryEntity = new TaskHistoryEntity();
        taskHistoryEntity.setContent(request.getContent());
        taskHistoryEntity.setTask(request.getTask());
        taskHistoryRepository.save(taskHistoryEntity);
    }

    @Override
    public RestCodecSystemApplicationPage<TaskHistoryResponse> search(FilterTaskHistoryRequest filterTaskHistoryRequest,  Pageable pageable) {
        try {
            if(filterTaskHistoryRequest.getStartDate().isEmpty() && filterTaskHistoryRequest.getEndDate().isEmpty()){
                throw new NotFoundException("Vui lòng chọn ngày để tìm kiếm");
            } else {
                String startDated = Utils.stringToString(filterTaskHistoryRequest.getStartDate());
                String endDated = Utils.stringToString(filterTaskHistoryRequest.getEndDate());
                Page<Tuple> tuples = taskHistoryRepository.findAll(filterTaskHistoryRequest.getCreatedBy(), filterTaskHistoryRequest.getTask(), filterTaskHistoryRequest.getContent(),
                        startDated, endDated, pageable);
                List<TaskHistoryResponse> list = tuples.getContent()
                        .stream()
                        .map(TaskHistoryResponse::new)
                        .toList();
                long currentCount = tuples.getTotalElements();
                CodecSystemApplicationPageable codecPageable = new CodecSystemApplicationPageable(pageable.getPageNumber(), pageable.getPageSize());
                return RestCodecSystemApplicationPage
                        .from(CodecSystemApplicationPage
                                .of(list, codecPageable, currentCount), taskHistory-> taskHistory);
            }

        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public List<ListTaskResponse> listTask() {
        try {
            List<Tuple> tuples = taskHistoryRepository.listTask();
            return tuples
                    .stream()
                    .map(ListTaskResponse::new)
                    .toList();
        } catch (RuntimeException e) {
            return null;
        }

    }
}
