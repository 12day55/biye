package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.SysDept;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DeptMapper {

    List<SysDept> findAll();
}