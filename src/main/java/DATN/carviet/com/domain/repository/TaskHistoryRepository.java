package DATN.carviet.com.domain.repository;

import DATN.carviet.com.domain.entity.TaskHistoryEntity;
import DATN.carviet.com.domain.entity.UserEntity; // Đảm bảo đã import UserEntity
import jakarta.persistence.Tuple;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskHistoryRepository extends JpaRepository<TaskHistoryEntity, String> {

    @Query(value = """
select th.created_date as createdDate, u.full_name as createdBy, th.task as task, th.content as content
from task_history th -- <--- Tên bảng vật lý từ @Table(name="task_history")
join users u on u.id = th.created_by -- <--- Tên bảng vật lý từ @Table(name="users") và tên cột vật lý
where (:createdBy is null or :createdBy ilike '' or u.full_name ilike concat('%', :createdBy, '%'))
and (:task is null or :task ilike '' or th.task ilike concat('%', :task, '%'))
and (:content is null or :content ilike '' or th.content ilike concat('%', :content, '%'))
and (date(th.created_date) >= to_date(:startDate, 'DD/MM/YYYY') and date(th.created_date) <= to_date(:endDate, 'DD/MM/YYYY'))
order by th.created_date desc
""", nativeQuery = true)
    Page<Tuple> findAll(
            @Param("createdBy") String createdBy,
            @Param("task") String task,
            @Param("content") String content,
            @Param("startDate") String startDate,
            @Param("endDate") String endDate,
            Pageable pageable
    );

    @Query(value = """
select distinct th.task as task from task_history th -- <--- Tên bảng vật lý
order by th.task desc
""", nativeQuery = true)
    List<Tuple> listTask();
}