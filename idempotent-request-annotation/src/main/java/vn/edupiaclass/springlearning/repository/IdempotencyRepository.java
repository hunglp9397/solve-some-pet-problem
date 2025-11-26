package vn.edupiaclass.springlearning.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edupiaclass.springlearning.entity.Idempotency;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRepository extends JpaRepository<Idempotency, UUID> {
    Optional<Idempotency> findByIdempotencyKey(String idempotencyKey);

}
