package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.AssetCategory;
import edu.nuc.powerimsback.entity.AssetChangeLog;
import edu.nuc.powerimsback.entity.AssetDevice;
import edu.nuc.powerimsback.entity.AssetDoc;
import edu.nuc.powerimsback.vo.AssetChangeLogPageItemVO;
import edu.nuc.powerimsback.vo.AssetDevicePageItemVO;
import edu.nuc.powerimsback.vo.AssetDocPageItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AssetMapper {

    List<AssetCategory> findAllCategories();
    long countCategoryById(@Param("id") Long id);
    int insertCategory(AssetCategory category);
    int updateCategory(AssetCategory category);
    AssetDevice findDeviceById(@Param("id") Long id);
    long countDeviceById(@Param("id") Long id);
    long countDeviceByKks(@Param("kksCode") String kksCode);
    long countDeviceByKksExcludeId(@Param("kksCode") String kksCode, @Param("id") Long id);
    List<AssetDevicePageItemVO> findDevicePage(@Param("kksCode") String kksCode,
                                               @Param("equipmentName") String equipmentName,
                                               @Param("status") String status,
                                               @Param("categoryId") Long categoryId,
                                               @Param("offset") long offset,
                                               @Param("size") long size);
    long countDevices(@Param("kksCode") String kksCode,
                      @Param("equipmentName") String equipmentName,
                      @Param("status") String status,
                      @Param("categoryId") Long categoryId);
    int insertDevice(AssetDevice device);
    int updateDevice(AssetDevice device);
    int insertChangeLog(AssetChangeLog changeLog);
    long countDocById(@Param("id") Long id);
    int insertDoc(AssetDoc doc);
    int updateDoc(AssetDoc doc);
    List<AssetDocPageItemVO> findDocPage(@Param("equipmentName") String equipmentName,
                                         @Param("docName") String docName,
                                         @Param("docType") String docType,
                                         @Param("offset") long offset,
                                         @Param("size") long size);
    long countDocs(@Param("equipmentName") String equipmentName,
                   @Param("docName") String docName,
                   @Param("docType") String docType);
    List<AssetDocPageItemVO> findDocsByDeviceId(@Param("deviceId") Long deviceId);
    List<AssetChangeLogPageItemVO> findChangePage(@Param("equipmentName") String equipmentName,
                                                  @Param("changeType") String changeType,
                                                  @Param("offset") long offset,
                                                  @Param("size") long size);
    long countChanges(@Param("equipmentName") String equipmentName,
                      @Param("changeType") String changeType);
    List<AssetChangeLogPageItemVO> findChangesByDeviceId(@Param("deviceId") Long deviceId);
}