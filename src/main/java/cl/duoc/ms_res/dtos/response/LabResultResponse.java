package cl.duoc.ms_res.dtos.response;

import cl.duoc.ms_res.entidades.ResultStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record LabResultResponse(
        UUID externalId,
        UUID orderExternalId,
        String labCode,
        String requestedTest,
        ResultStatus status,
        String resultPayload,
        String observations,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}

