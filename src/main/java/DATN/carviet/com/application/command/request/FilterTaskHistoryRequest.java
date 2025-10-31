package DATN.carviet.com.application.command.request;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FilterTaskHistoryRequest {
    String createdBy;
    String task;
    String startDate;
    String endDate;
    String content;

}
