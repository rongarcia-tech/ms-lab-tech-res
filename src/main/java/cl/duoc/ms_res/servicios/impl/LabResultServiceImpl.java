package cl.duoc.ms_res.servicios.impl;

import cl.duoc.ms_res.dtos.request.LabResultCreateRequest;
import cl.duoc.ms_res.dtos.request.LabResultUpdateRequest;
import cl.duoc.ms_res.dtos.response.LabResultResponse;
import cl.duoc.ms_res.entidades.LabResult;
import cl.duoc.ms_res.exceptions.*;
import cl.duoc.ms_res.mappers.LabResultMapper;
import cl.duoc.ms_res.repositorio.LabResultRepository;
import cl.duoc.ms_res.security.JwtUser;
import cl.duoc.ms_res.security.SecurityUtils;
import cl.duoc.ms_res.servicios.LabResultService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class LabResultServiceImpl implements LabResultService {

    private final LabResultRepository repository;

    public LabResultServiceImpl(LabResultRepository repository) {
        this.repository = repository;
    }

    // ---------------- ADMIN ----------------

    @Override
    @Transactional
    public LabResultResponse create(LabResultCreateRequest request) {
        validateCreate(request);

        if (repository.existsByOrderExternalId(request.orderExternalId())) {
            throw new ConflictException("Result already exists for this orderExternalId");
        }

        LabResult entity = LabResultMapper.toEntity(request);
        LabResult saved = repository.save(entity);
        return LabResultMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LabResultResponse update(UUID externalId, LabResultUpdateRequest request) {
        if (externalId == null) throw new BadRequestException("externalId is required");

        LabResult entity = repository.findByExternalId(externalId)
                .orElseThrow(() -> new NotFoundException("Result not found"));

        LabResultMapper.applyUpdate(request, entity);
        LabResult saved = repository.save(entity);

        return LabResultMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(UUID externalId) {
        if (externalId == null) throw new BadRequestException("externalId is required");

        LabResult entity = repository.findByExternalId(externalId)
                .orElseThrow(() -> new NotFoundException("Result not found"));

        repository.delete(entity);
    }

    // ---------------- TECH / READ ----------------

    @Override
    @Transactional(readOnly = true)
    public LabResultResponse getByExternalId(UUID externalId) {
        if (externalId == null) throw new BadRequestException("externalId is required");

        LabResult entity = repository.findByExternalId(externalId)
                .orElseThrow(() -> new NotFoundException("Result not found"));

        enforceTechOwnership(entity.getLabCode());
        return LabResultMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public LabResultResponse getByOrderExternalId(UUID orderExternalId) {
        if (orderExternalId == null) throw new BadRequestException("orderExternalId is required");

        LabResult entity = repository.findByOrderExternalId(orderExternalId)
                .orElseThrow(() -> new NotFoundException("Result not found for this orderExternalId"));

        enforceTechOwnership(entity.getLabCode());
        return LabResultMapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LabResultResponse> listMyLabResults(Pageable pageable) {

        // ADMIN: si quieres que vea todo (como lo dejé antes)
        if (SecurityUtils.hasRole("ADMIN")) {
            return repository.findAll(pageable).map(LabResultMapper::toResponse);
        }

        // TECH: filtra por labCode del JWT (principal JwtUser)
        JwtUser user = requireJwtUser();
        if (!SecurityUtils.hasRole("LAB_TECH")) {
            throw new ForbiddenException("Role not allowed to access results");
        }

        String myLabCode = requireLabCode(user);
        return repository.findAllByLabCodeOrderByCreatedAtDesc(myLabCode, pageable)
                .map(LabResultMapper::toResponse);
    }

    // ----------- Helpers internos del service (NO helper externo) -----------

    private JwtUser requireJwtUser() {
        JwtUser user = SecurityUtils.currentUserOrNull();
        if (user == null) {
            throw new UnauthorizedException("Unauthenticated");
        }
        return user;
    }

    private String requireLabCode(JwtUser user) {
        String labCode = user.labCode();
        if (labCode == null || labCode.isBlank()) {
            throw new ForbiddenException("labCode is required for LAB_TECH");
        }
        return labCode;
    }

    private void enforceTechOwnership(String entityLabCode) {

        // ADMIN siempre pasa
        if (SecurityUtils.hasRole("ADMIN")) return;

        // TECH debe coincidir labCode
        if (SecurityUtils.hasRole("LAB_TECH")) {
            JwtUser user = requireJwtUser();
            String myLabCode = requireLabCode(user);

            if (!myLabCode.equals(entityLabCode)) {
                throw new ForbiddenException("You cannot access results from another laboratory");
            }
            return;
        }

        // otros roles
        throw new ForbiddenException("Role not allowed to access results");
    }

    private void validateCreate(LabResultCreateRequest req) {
        if (req == null) throw new BadRequestException("request is required");
        if (req.orderExternalId() == null) throw new BadRequestException("orderExternalId is required");
        if (req.labCode() == null || req.labCode().isBlank()) throw new BadRequestException("labCode is required");
        if (req.requestedTest() == null || req.requestedTest().isBlank()) throw new BadRequestException("requestedTest is required");
    }
}
