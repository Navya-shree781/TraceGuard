package com.traceguard.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "monitor_checks")
public class MonitorCheck {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "api_id", nullable = false)
    private MonitoredApi monitoredApi;
    private LocalDateTime checkedAt = LocalDateTime.now();
    private Integer httpStatus;
    private Long responseTimeMs;
    @Column(length = 30)
    private String result;
    @Column(length = 1000)
    private String message;

    public Long getId() { return id; }
    public Long getApiId() { return monitoredApi == null ? null : monitoredApi.getId(); }
    @JsonIgnore
public MonitoredApi getMonitoredApi() { return monitoredApi; }
    public void setMonitoredApi(MonitoredApi monitoredApi) { this.monitoredApi = monitoredApi; }
    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }
    public Integer getHttpStatus() { return httpStatus; }
    public void setHttpStatus(Integer httpStatus) { this.httpStatus = httpStatus; }
    public Long getResponseTimeMs() { return responseTimeMs; }
    public void setResponseTimeMs(Long responseTimeMs) { this.responseTimeMs = responseTimeMs; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
