package DATN.carviet.com.domain.entity;

import DATN.carviet.com.domain.entity.master_data.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.FieldDefaults;

@AllArgsConstructor
@Entity
@Table(name = "task_history")
@Getter
@Setter
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskHistoryEntity extends BaseEntity {

    @Column(name = "task", nullable = false)
    String task;

    @Column(name = "content", nullable = false)
    String content;
}
