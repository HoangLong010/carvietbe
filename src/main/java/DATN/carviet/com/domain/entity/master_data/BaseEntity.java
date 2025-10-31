package DATN.carviet.com.domain.entity.master_data;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.util.Date;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BaseEntity implements Serializable {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    String id;

    @Column(name = "created_date", updatable = false)
    @CreationTimestamp
    Date createdDate = new Date();

    @Column(name = "created_by", insertable = false, updatable = false)
    String createdBy;

    @Column(name = "modified_date")
    @UpdateTimestamp
    Date modifiedDate = new Date();

    @Column(name = "modified_by", insertable = false, updatable = false)
    String modifiedBy;

    @Column(name = "deleted", columnDefinition = "BOOLEAN DEFAULT false")
    Boolean deleted = false;



}
