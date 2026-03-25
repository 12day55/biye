package edu.nuc.powerimsback.service.impl;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.AlarmEventHandleRequest;
import edu.nuc.powerimsback.dto.AlarmRuleEnabledRequest;
import edu.nuc.powerimsback.dto.AlarmRuleSaveRequest;
import edu.nuc.powerimsback.entity.AlarmEvent;
import edu.nuc.powerimsback.entity.AlarmRule;
import edu.nuc.powerimsback.enums.ErrorCode;
import edu.nuc.powerimsback.exception.BusinessException;
import edu.nuc.powerimsback.mapper.MonitorMapper;
import edu.nuc.powerimsback.service.MonitorService;
import edu.nuc.powerimsback.util.SecurityUtils;
import edu.nuc.powerimsback.vo.AlarmEventPageItemVO;
import edu.nuc.powerimsback.vo.AlarmRulePageItemVO;
import edu.nuc.powerimsback.vo.MetricTrendVO;
import edu.nuc.powerimsback.vo.MonitorSummaryVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class MonitorServiceImpl implements MonitorService {

    private static final Set<String> SUPPORTED_LEVELS = new LinkedHashSet<String>(Arrays.asList("INFO", "WARN", "ERROR"));
    private static final Set<String> SUPPORTED_EVENT_STATUS = new LinkedHashSet<String>(Arrays.asList("OPEN", "ACK", "CLOSED"));
    private static final Set<String> SUPPORTED_METRIC_KEYS = new LinkedHashSet<String>(Arrays.asList("load_value", "voltage", "boiler_temp", "steam_pressure"));
    private static final DateTimeFormatter DEFAULT_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DEFAULT_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final MonitorMapper monitorMapper;

    public MonitorServiceImpl(MonitorMapper monitorMapper) {
        this.monitorMapper = monitorMapper;
    }

    @Override
    public MonitorSummaryVO getDashboardSummary() {
        MonitorSummaryVO summary = new MonitorSummaryVO();
        summary.setUnitLoad(defaultDecimal(monitorMapper.findLatestUnitLoad()));
        summary.setTotalGeneration(defaultDecimal(monitorMapper.sumLoadValue()));
        summary.setRunDays(defaultLong(monitorMapper.calculateRunDays()));
        summary.setOpenAlarms(defaultLong(monitorMapper.countOpenAlarms()));
        summary.setRunningDevices(defaultLong(monitorMapper.countRunningDevices()));
        return summary;
    }

    @Override
    public List<MetricTrendVO> getMetrics(String startTime, String endTime) {
        LocalDateTime start = parseDateTime(startTime, false);
        LocalDateTime end = parseDateTime(endTime, true);
        if (start != null && end != null && start.isAfter(end)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "startTime不能晚于endTime");
        }
        return monitorMapper.findMetrics(start, end);
    }

    @Override
    public PageResponse<AlarmRulePageItemVO> getAlarmRulePage(long current, long size, String ruleName, String metricKey, String level, Boolean enabled) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedMetricKey = trimToNull(metricKey);
        String normalizedLevel = normalizeLevel(level, false);
        List<AlarmRulePageItemVO> records = monitorMapper.findAlarmRulePage(trimToNull(ruleName), normalizedMetricKey, normalizedLevel, enabled, offset, pageSize);
        long total = monitorMapper.countAlarmRules(trimToNull(ruleName), normalizedMetricKey, normalizedLevel, enabled);
        return new PageResponse<AlarmRulePageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createAlarmRule(AlarmRuleSaveRequest request) {
        AlarmRule alarmRule = buildAlarmRule(null, request);
        monitorMapper.insertAlarmRule(alarmRule);
        return alarmRule.getId();
    }

    @Override
    public boolean updateAlarmRule(Long id, AlarmRuleSaveRequest request) {
        requireAlarmRule(id);
        AlarmRule alarmRule = buildAlarmRule(id, request);
        if (monitorMapper.updateAlarmRule(alarmRule) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public boolean updateAlarmRuleEnabled(Long id, AlarmRuleEnabledRequest request) {
        requireAlarmRule(id);
        if (monitorMapper.updateAlarmRuleEnabled(id, request.getEnabled()) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public PageResponse<AlarmEventPageItemVO> getAlarmEventPage(long current, long size, String metricKey, String ruleName, String level, String status) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedMetricKey = trimToNull(metricKey);
        String normalizedLevel = normalizeLevel(level, false);
        String normalizedStatus = normalizeEventStatus(status, false);
        List<AlarmEventPageItemVO> records = monitorMapper.findAlarmEventPage(normalizedMetricKey, trimToNull(ruleName), normalizedLevel, normalizedStatus, offset, pageSize);
        long total = monitorMapper.countAlarmEvents(normalizedMetricKey, trimToNull(ruleName), normalizedLevel, normalizedStatus);
        return new PageResponse<AlarmEventPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public boolean ackAlarmEvent(Long id, AlarmEventHandleRequest request) {
        AlarmEvent alarmEvent = requireAlarmEvent(id);
        if (!"OPEN".equalsIgnoreCase(alarmEvent.getStatus())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "仅OPEN状态允许确认");
        }
        return updateAlarmEventStatus(alarmEvent, request, "ACK");
    }

    @Override
    public boolean closeAlarmEvent(Long id, AlarmEventHandleRequest request) {
        AlarmEvent alarmEvent = requireAlarmEvent(id);
        if (!"OPEN".equalsIgnoreCase(alarmEvent.getStatus()) && !"ACK".equalsIgnoreCase(alarmEvent.getStatus())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "仅OPEN或ACK状态允许关闭");
        }
        return updateAlarmEventStatus(alarmEvent, request, "CLOSED");
    }

    private boolean updateAlarmEventStatus(AlarmEvent alarmEvent, AlarmEventHandleRequest request, String targetStatus) {
        AlarmEvent updateEntity = new AlarmEvent();
        updateEntity.setId(alarmEvent.getId());
        updateEntity.setStatus(targetStatus);
        updateEntity.setHandlerId(SecurityUtils.getLoginUserIdOrNull());
        updateEntity.setHandleNote(request.getHandleNote().trim());
        updateEntity.setHandleTime(LocalDateTime.now());
        return monitorMapper.updateAlarmEventHandle(updateEntity) > 0;
    }

    private AlarmRule buildAlarmRule(Long id, AlarmRuleSaveRequest request) {
        validateAlarmRuleRequest(request);
        AlarmRule alarmRule = new AlarmRule();
        alarmRule.setId(id);
        alarmRule.setRuleName(request.getRuleName().trim());
        alarmRule.setEquipmentId(request.getEquipmentId());
        alarmRule.setMetricKey(normalizeMetricKey(request.getMetricKey(), true));
        alarmRule.setMinValue(request.getMinValue());
        alarmRule.setMaxValue(request.getMaxValue());
        alarmRule.setLevel(normalizeLevel(request.getLevel(), true));
        alarmRule.setEnabled(request.getEnabled());
        alarmRule.setTriggerCondition(resolveTriggerCondition(request));
        alarmRule.setResponsibleDept(trimToNull(request.getResponsibleDept()));
        alarmRule.setRemark(trimToNull(request.getRemark()));
        return alarmRule;
    }

    private void validateAlarmRuleRequest(AlarmRuleSaveRequest request) {
        if (request.getMinValue() == null && request.getMaxValue() == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "minValue和maxValue不能同时为空");
        }
        if (request.getMinValue() != null && request.getMaxValue() != null && request.getMinValue().compareTo(request.getMaxValue()) > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "minValue不能大于maxValue");
        }
        if (request.getEquipmentId() != null && monitorMapper.countAssetDeviceById(request.getEquipmentId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "设备不存在");
        }
        normalizeMetricKey(request.getMetricKey(), true);
        normalizeLevel(request.getLevel(), true);
    }

    private String resolveTriggerCondition(AlarmRuleSaveRequest request) {
        String value = trimToNull(request.getTriggerCondition());
        if (StringUtils.hasText(value)) {
            return value;
        }
        if (request.getMinValue() != null && request.getMaxValue() != null) {
            return ">= " + request.getMaxValue() + " 或 <= " + request.getMinValue();
        }
        if (request.getMaxValue() != null) {
            return ">= " + request.getMaxValue();
        }
        if (request.getMinValue() != null) {
            return "<= " + request.getMinValue();
        }
        return null;
    }

    private AlarmRule requireAlarmRule(Long id) {
        AlarmRule alarmRule = monitorMapper.findAlarmRuleById(id);
        if (alarmRule == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return alarmRule;
    }

    private AlarmEvent requireAlarmEvent(Long id) {
        AlarmEvent alarmEvent = monitorMapper.findAlarmEventById(id);
        if (alarmEvent == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return alarmEvent;
    }

    private String normalizeMetricKey(String metricKey, boolean required) {
        String normalized = trimToNull(metricKey);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "metricKey不能为空");
            }
            return null;
        }
        if (!SUPPORTED_METRIC_KEYS.contains(normalized)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "metricKey不支持: " + normalized);
        }
        return normalized;
    }

    private String normalizeLevel(String level, boolean required) {
        String normalized = trimToNull(level);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "level不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!SUPPORTED_LEVELS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "level只支持INFO、WARN、ERROR");
        }
        return upper;
    }

    private String normalizeEventStatus(String status, boolean required) {
        String normalized = trimToNull(status);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "status不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!SUPPORTED_EVENT_STATUS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "status只支持OPEN、ACK、CLOSED");
        }
        return upper;
    }

    private LocalDateTime parseDateTime(String text, boolean endOfDayIfDateOnly) {
        String normalized = trimToNull(text);
        if (!StringUtils.hasText(normalized)) {
            return null;
        }
        List<DateTimeFormatter> formatters = Arrays.asList(DateTimeFormatter.ISO_LOCAL_DATE_TIME, DEFAULT_DATE_TIME_FORMATTER);
        for (DateTimeFormatter formatter : formatters) {
            try {
                return LocalDateTime.parse(normalized, formatter);
            } catch (DateTimeParseException exception) {
                // continue
            }
        }
        try {
            LocalDate date = LocalDate.parse(normalized, DEFAULT_DATE_FORMATTER);
            return endOfDayIfDateOnly ? LocalDateTime.of(date, LocalTime.of(23, 59, 59)) : date.atStartOfDay();
        } catch (DateTimeParseException exception) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "时间格式错误，支持yyyy-MM-dd HH:mm:ss或yyyy-MM-dd'T'HH:mm:ss");
        }
    }

    private long normalizePageNum(long current) {
        return current <= 0 ? 1 : current;
    }

    private long normalizePageSize(long size) {
        return size <= 0 ? 20 : size;
    }

    private BigDecimal defaultDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}