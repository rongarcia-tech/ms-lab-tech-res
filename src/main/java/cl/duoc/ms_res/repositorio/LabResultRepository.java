package cl.duoc.ms_res.repositorio;

import cl.duoc.ms_res.entidades.LabResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LabResultRepository extends JpaRepository<LabResult, Long> {

    Optional<LabResult> findByExternalId(UUID externalId);

    Optional<LabResult> findByOrderExternalId(UUID orderExternalId);

    boolean existsByOrderExternalId(UUID orderExternalId);

    Page<LabResult> findAllByLabCodeOrderByCreatedAtDesc(String labCode, Pageable pageable);
}
