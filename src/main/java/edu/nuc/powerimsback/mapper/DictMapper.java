package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.SysDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DictMapper {

    List<SysDict> findPage(@Param("dictType") String dictType,
                           @Param("dictLabel") String dictLabel,
                           @Param("enabled") Boolean enabled,
                           @Param("offset") long offset,
                           @Param("size") long size);

    long count(@Param("dictType") String dictType,
               @Param("dictLabel") String dictLabel,
               @Param("enabled") Boolean enabled);

    SysDict findById(@Param("id") Long id);

    long countByTypeAndCode(@Param("dictType") String dictType, @Param("dictCode") String dictCode);

    long countByTypeAndCodeExcludeId(@Param("dictType") String dictType, @Param("dictCode") String dictCode, @Param("id") Long id);

    int insert(SysDict dict);

    int update(SysDict dict);
}