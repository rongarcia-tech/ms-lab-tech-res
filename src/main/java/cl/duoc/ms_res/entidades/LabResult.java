package cl.duoc.ms_res.entidades;

import cl.duoc.ms_res.converter.UuidRaw16Converter;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "LAB_RESULTS",
        indexes = {
                @Index(name = "IDX_RESULTS_LAB_CODE", columnList = "LAB_CODE"),
                @Index(name = "IDX_RESULTS_ORDER_EXTID", columnList = "ORDER_EXTERNAL_ID"),
                @Index(name = "IDX_RESULTS_STATUS", columnList = "STATUS")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "UQ_RESULTS_EXTID", columnNames = "EXTERNAL_ID"),
                @UniqueConstraint(name = "UQ_RESULTS_ORDER_EXTID", columnNames = "ORDER_EXTERNAL_ID")
        }
)
public class LabResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    // Oracle SYS_GUID() => JPA solo lee
    @Column(name = "EXTERNAL_ID", columnDefinition = "RAW(16)", nullable = false, updatable = false, insertable = false)
    @Convert(converter = UuidRaw16Converter.class)
    private UUID externalId;

    // Referencia al MS Orders (sin FK real)
    @Column(name = "ORDER_EXTERNAL_ID", columnDefinition = "RAW(16)", nullable = false)
    @Convert(converter = UuidRaw16Converter.class)
    private UUID orderExternalId;

    // Para filtrar por TECH (claim labCode en JWT)
    @Column(name = "LAB_CODE", length = 50, nullable = false)
    private String labCode;

    @Column(name = "REQUESTED_TEST", length = 100, nullable = false)
    private String requestedTest;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 20, nullable = false)
    private ResultStatus status = ResultStatus.CREATED;

    // Resultado (JSON o texto libre). Deja CLOB para flexibilidad.
    @Lob
    @Column(name = "RESULT_PAYLOAD", columnDefinition = "CLOB")
    private String resultPayload;

    @Column(name = "OBSERVATIONS", length = 500)
    private String observations;

    @Column(name = "CREATED_AT", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    // getters/setters/constructores (usa Lombok si ya lo usas)
    public Long getId() { return id; }
    public UUID getExternalId() { return externalId; }
    public UUID getOrderExternalId() { return orderExternalId; }
    public void setOrderExternalId(UUID orderExternalId) { this.orderExternalId = orderExternalId; }
    public String getLabCode() { return labCode; }
    public void setLabCode(String labCode) { this.labCode = labCode; }
    public String getRequestedTest() { return requestedTest; }
    public void setRequestedTest(String requestedTest) { this.requestedTest = requestedTest; }
    public ResultStatus getStatus() { return status; }
    public void setStatus(ResultStatus status) { this.status = status; }
    public String getResultPayload() { return resultPayload; }
    public void setResultPayload(String resultPayload) { this.resultPayload = resultPayload; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}

