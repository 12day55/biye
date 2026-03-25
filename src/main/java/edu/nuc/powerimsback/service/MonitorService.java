package edu.nuc.powerimsback.service;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.AlarmEventHandleRequest;
import edu.nuc.powerimsback.dto.AlarmRuleEnabledRequest;
import edu.nuc.powerimsback.dto.AlarmRuleSaveRequest;
import edu.nuc.powerimsback.vo.AlarmEventPageItemVO;
import edu.nuc.powerimsback.vo.AlarmRulePageItemVO;
import edu.nuc.powerimsback.vo.MetricTrendVO;
import edu.nuc.powerimsback.vo.MonitorSummaryVO;

import java.util.List;

public interface MonitorService {

    MonitorSummaryVO getDashboardSummary();

    List<MetricTrendVO> getMetrics(String startTime, String endTime);

    PageResponse<AlarmRulePageItemVO> getAlarmRulePage(long current, long size, String ruleName, String metricKey, String level, Boolean enabled);

    Long createAlarmRule(AlarmRuleSaveRequest request);

    boolean updateAlarmRule(Long id, AlarmRuleSaveRequest request);

    boolean updateAlarmRuleEnabled(Long id, AlarmRuleEnabledRequest request);

    PageResponse<AlarmEventPageItemVO> getAlarmEventPage(long current, long size, String metricKey, String ruleName, String level, String status);

    boolean ackAlarmEvent(Long id, AlarmEventHandleRequest request);

    boolean closeAlarmEvent(Long id, AlarmEventHandleRequest request);
}