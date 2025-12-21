package cl.duoc.ms_res.servicios;

import cl.duoc.ms_res.dtos.request.LabResultCreateRequest;
import cl.duoc.ms_res.dtos.request.LabResultUpdateRequest;
import cl.duoc.ms_res.dtos.response.LabResultResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface LabResultService {

    // ADMIN
    LabResultResponse create(LabResultCreateRequest request);
    LabResultResponse update(UUID externalId, LabResultUpdateRequest request);
    void delete(UUID externalId);

    // TECH (y ADMIN si quieres)
    LabResultResponse getByExternalId(UUID externalId);
    LabResultResponse getByOrderExternalId(UUID orderExternalId);
    Page<LabResultResponse> listMyLabResults(Pageable pageable); // filtra por labCode del JWT
}
