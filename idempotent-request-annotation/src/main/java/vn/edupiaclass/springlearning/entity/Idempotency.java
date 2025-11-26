package vn.edupiaclass.springlearning.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Idempotency {


    @Id
    private String UUID;
    private String idempotencyKey;
    private String requestHash;
    private OffsetDateTime requestTime;

}
