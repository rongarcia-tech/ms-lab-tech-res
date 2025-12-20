package cl.duoc.ms_res.dtos.request;

import java.util.UUID;

public record LabResultCreateRequest(
        UUID orderExternalId,
        String labCode,
        String requestedTest,
        String resultPayload,
        String observations
) {}
