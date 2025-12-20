package cl.duoc.ms_res.controladores;

import cl.duoc.ms_res.dtos.request.LabResultCreateRequest;
import cl.duoc.ms_res.dtos.request.LabResultUpdateRequest;
import cl.duoc.ms_res.dtos.response.LabResultResponse;
import cl.duoc.ms_res.servicios.LabResultService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/results")
public class LabResultAdminController {

    private final LabResultService service;

    public LabResultAdminController(LabResultService service) {
        this.service = service;
    }

    // ADMIN (tu SecurityFilterChain ya lo limita por método HTTP)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LabResultResponse create(@RequestBody LabResultCreateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{externalId}")
    public LabResultResponse update(@PathVariable UUID externalId,
                                    @RequestBody LabResultUpdateRequest request) {
        return service.update(externalId, request);
    }

    @DeleteMapping("/{externalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID externalId) {
        service.delete(externalId);
    }
}
