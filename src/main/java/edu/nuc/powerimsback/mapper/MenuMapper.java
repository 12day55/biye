package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MenuMapper {

    List<SysMenu> findMenusByUserId(@Param("userId") Long userId);

    List<String> findButtonPermissionsByUserId(@Param("userId") Long userId);

    List<String> findPermissionCodesByUserId(@Param("userId") Long userId);
}
