package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskHistoryResponse {
    Date createdDate;
    String createdBy;
    String task;
    String content;

    public TaskHistoryResponse(Tuple tuple){
        this.createdDate = tuple.get("createdDate", Date.class);
        this.createdBy = tuple.get("createdBy", String.class);
        this.task = tuple.get("task", String.class);
        this.content = tuple.get("content", String.class);
    }

}
