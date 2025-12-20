package cl.duoc.ms_res.controladores;

import cl.duoc.ms_res.dtos.response.LabResultResponse;
import cl.duoc.ms_res.servicios.LabResultService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/results")
public class LabResultTechController {

    private final LabResultService service;

    public LabResultTechController(LabResultService service) {
        this.service = service;
    }

    // TECH/ADMIN
    @GetMapping("/{externalId}")
    public LabResultResponse getByExternalId(@PathVariable UUID externalId) {
        return service.getByExternalId(externalId);
    }

    // TECH/ADMIN: útil para el flujo Order -> Result
    @GetMapping("/by-order/{orderExternalId}")
    public LabResultResponse getByOrderExternalId(@PathVariable UUID orderExternalId) {
        return service.getByOrderExternalId(orderExternalId);
    }

    // TECH: lista sus resultados (filtra por labCode del JWT). ADMIN: lista todo (como lo dejé arriba).
    @GetMapping
    public List<LabResultResponse> listMyLabResults() {
        return service.listMyLabResults();
    }
}

