package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysLogMapper {

    int insert(SysLog log);

    List<SysLog> findPage(@Param("logType") String logType,
                          @Param("userName") String userName,
                          @Param("status") String status,
                          @Param("offset") long offset,
                          @Param("size") long size);

    long count(@Param("logType") String logType,
               @Param("userName") String userName,
               @Param("status") String status);
}