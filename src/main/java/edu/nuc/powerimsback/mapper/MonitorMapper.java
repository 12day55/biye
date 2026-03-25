package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.AlarmEvent;
import edu.nuc.powerimsback.entity.AlarmRule;
import edu.nuc.powerimsback.vo.AlarmEventPageItemVO;
import edu.nuc.powerimsback.vo.AlarmRulePageItemVO;
import edu.nuc.powerimsback.vo.MetricTrendVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MonitorMapper {

    BigDecimal findLatestUnitLoad();

    BigDecimal sumLoadValue();

    Long calculateRunDays();

    Long countOpenAlarms();

    Long countRunningDevices();

    long countAssetDeviceById(@Param("id") Long id);

    List<MetricTrendVO> findMetrics(@Param("startTime") LocalDateTime startTime,
                                    @Param("endTime") LocalDateTime endTime);

    List<AlarmRulePageItemVO> findAlarmRulePage(@Param("ruleName") String ruleName,
                                                @Param("metricKey") String metricKey,
                                                @Param("level") String level,
                                                @Param("enabled") Boolean enabled,
                                                @Param("offset") long offset,
                                                @Param("size") long size);

    long countAlarmRules(@Param("ruleName") String ruleName,
                         @Param("metricKey") String metricKey,
                         @Param("level") String level,
                         @Param("enabled") Boolean enabled);

    int insertAlarmRule(AlarmRule alarmRule);

    int updateAlarmRule(AlarmRule alarmRule);

    int updateAlarmRuleEnabled(@Param("id") Long id, @Param("enabled") Boolean enabled);

    AlarmRule findAlarmRuleById(@Param("id") Long id);

    List<AlarmEventPageItemVO> findAlarmEventPage(@Param("metricKey") String metricKey,
                                                  @Param("ruleName") String ruleName,
                                                  @Param("level") String level,
                                                  @Param("status") String status,
                                                  @Param("offset") long offset,
                                                  @Param("size") long size);

    long countAlarmEvents(@Param("metricKey") String metricKey,
                          @Param("ruleName") String ruleName,
                          @Param("level") String level,
                          @Param("status") String status);

    AlarmEvent findAlarmEventById(@Param("id") Long id);

    int updateAlarmEventHandle(AlarmEvent alarmEvent);
}