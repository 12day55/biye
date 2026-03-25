package edu.nuc.powerimsback.controller;

import edu.nuc.powerimsback.common.ApiResponse;
import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.AlarmEventHandleRequest;
import edu.nuc.powerimsback.dto.AlarmRuleEnabledRequest;
import edu.nuc.powerimsback.dto.AlarmRuleSaveRequest;
import edu.nuc.powerimsback.service.MonitorService;
import edu.nuc.powerimsback.support.annotation.AuditLog;
import edu.nuc.powerimsback.vo.AlarmEventPageItemVO;
import edu.nuc.powerimsback.vo.AlarmRulePageItemVO;
import edu.nuc.powerimsback.vo.MetricTrendVO;
import edu.nuc.powerimsback.vo.MonitorSummaryVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/monitor")
public class MonitorController {

    private final MonitorService monitorService;

    public MonitorController(MonitorService monitorService) {
        this.monitorService = monitorService;
    }

    @GetMapping("/dashboard/summary")
    @Operation(summary = "运行看板概览")
    public ApiResponse<MonitorSummaryVO> dashboardSummary() {
        return ApiResponse.success(monitorService.getDashboardSummary());
    }

    @GetMapping("/metrics")
    @Operation(summary = "指标趋势")
    public ApiResponse<List<MetricTrendVO>> metrics(@RequestParam(required = false) String startTime,
                                                    @RequestParam(required = false) String endTime) {
        return ApiResponse.success(monitorService.getMetrics(startTime, endTime));
    }

    @GetMapping("/alarm-rules")
    @Operation(summary = "告警规则分页")
    public ApiResponse<PageResponse<AlarmRulePageItemVO>> alarmRules(@RequestParam(defaultValue = "1") long current,
                                                                     @RequestParam(defaultValue = "20") long size,
                                                                     @RequestParam(required = false) String ruleName,
                                                                     @RequestParam(required = false) String metricKey,
                                                                     @RequestParam(required = false) String level,
                                                                     @RequestParam(required = false) Boolean enabled) {
        return ApiResponse.success(monitorService.getAlarmRulePage(current, size, ruleName, metricKey, level, enabled));
    }

    @PostMapping("/alarm-rules")
    @AuditLog(module = "监控中心", businessType = "CREATE_ALARM_RULE")
    public ApiResponse<Long> createAlarmRule(@Valid @RequestBody AlarmRuleSaveRequest request) {
        return ApiResponse.success(monitorService.createAlarmRule(request));
    }

    @PutMapping("/alarm-rules/{id}")
    @AuditLog(module = "监控中心", businessType = "UPDATE_ALARM_RULE")
    public ApiResponse<Boolean> updateAlarmRule(@PathVariable Long id, @Valid @RequestBody AlarmRuleSaveRequest request) {
        return ApiResponse.success(monitorService.updateAlarmRule(id, request));
    }

    @PatchMapping("/alarm-rules/{id}/enabled")
    @AuditLog(module = "监控中心", businessType = "UPDATE_ALARM_RULE_ENABLED")
    public ApiResponse<Boolean> updateAlarmRuleEnabled(@PathVariable Long id, @Valid @RequestBody AlarmRuleEnabledRequest request) {
        return ApiResponse.success(monitorService.updateAlarmRuleEnabled(id, request));
    }

    @GetMapping("/alarm-events")
    @Operation(summary = "告警事件分页")
    public ApiResponse<PageResponse<AlarmEventPageItemVO>> alarmEvents(@RequestParam(defaultValue = "1") long current,
                                                                       @RequestParam(defaultValue = "20") long size,
                                                                       @RequestParam(required = false) String metricKey,
                                                                       @RequestParam(required = false) String ruleName,
                                                                       @RequestParam(required = false) String level,
                                                                       @RequestParam(required = false) String status) {
        return ApiResponse.success(monitorService.getAlarmEventPage(current, size, metricKey, ruleName, level, status));
    }

    @PatchMapping("/alarm-events/{id}/ack")
    @AuditLog(module = "监控中心", businessType = "ACK_ALARM_EVENT")
    public ApiResponse<Boolean> ackAlarmEvent(@PathVariable Long id, @Valid @RequestBody AlarmEventHandleRequest request) {
        return ApiResponse.success(monitorService.ackAlarmEvent(id, request));
    }

    @PatchMapping("/alarm-events/{id}/close")
    @AuditLog(module = "监控中心", businessType = "CLOSE_ALARM_EVENT")
    public ApiResponse<Boolean> closeAlarmEvent(@PathVariable Long id, @Valid @RequestBody AlarmEventHandleRequest request) {
        return ApiResponse.success(monitorService.closeAlarmEvent(id, request));
    }
}