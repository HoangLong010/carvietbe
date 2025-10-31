package DATN.carviet.com.application.command.response;

import jakarta.persistence.Tuple;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.testcontainers.shaded.org.checkerframework.checker.units.qual.N;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ListTaskResponse {
    String task;
    public ListTaskResponse(Tuple tuple){
        this.task = tuple.get("task", String.class);
    }
}
