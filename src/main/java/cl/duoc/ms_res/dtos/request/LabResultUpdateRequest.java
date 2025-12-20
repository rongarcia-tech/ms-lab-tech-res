package cl.duoc.ms_res.dtos.request;

import cl.duoc.ms_res.entidades.ResultStatus;

public record LabResultUpdateRequest(
        String resultPayload,
        String observations,
        ResultStatus status
) {}

