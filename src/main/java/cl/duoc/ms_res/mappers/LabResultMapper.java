package cl.duoc.ms_res.mappers;

import cl.duoc.ms_res.dtos.request.LabResultCreateRequest;
import cl.duoc.ms_res.dtos.request.LabResultUpdateRequest;
import cl.duoc.ms_res.dtos.response.LabResultResponse;
import cl.duoc.ms_res.entidades.LabResult;
import cl.duoc.ms_res.entidades.ResultStatus;

public final class LabResultMapper {

    private LabResultMapper() {}

    public static LabResult toEntity(LabResultCreateRequest req) {
        var e = new LabResult();
        e.setOrderExternalId(req.orderExternalId());
        e.setLabCode(req.labCode());
        e.setRequestedTest(req.requestedTest());
        e.setResultPayload(req.resultPayload());
        e.setObservations(req.observations());
        e.setStatus(ResultStatus.CREATED);
        return e;
    }

    public static void applyUpdate(LabResultUpdateRequest req, LabResult e) {
        if (req.resultPayload() != null) e.setResultPayload(req.resultPayload());
        if (req.observations() != null) e.setObservations(req.observations());
        if (req.status() != null) e.setStatus(req.status());
    }

    public static LabResultResponse toResponse(LabResult e) {
        return new LabResultResponse(
                e.getExternalId(),
                e.getOrderExternalId(),
                e.getLabCode(),
                e.getRequestedTest(),
                e.getStatus(),
                e.getResultPayload(),
                e.getObservations(),
                e.getCreatedAt(),
                e.getUpdatedAt()
        );
    }
}
