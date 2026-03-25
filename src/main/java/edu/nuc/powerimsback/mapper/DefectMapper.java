package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.Defect;
import edu.nuc.powerimsback.entity.WorkOrder;
import edu.nuc.powerimsback.vo.DefectFlowItemVO;
import edu.nuc.powerimsback.vo.DefectPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderAcceptPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderMaterialItemVO;
import edu.nuc.powerimsback.vo.WorkOrderPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderProgressPageItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface DefectMapper {

    Defect findDefectById(@Param("id") Long id);

    long countAssetDeviceById(@Param("id") Long id);

    List<DefectPageItemVO> findDefectPage(@Param("defectNo") String defectNo,
                                          @Param("equipmentName") String equipmentName,
                                          @Param("urgencyLevel") String urgencyLevel,
                                          @Param("status") String status,
                                          @Param("offset") long offset,
                                          @Param("size") long size);

    long countDefects(@Param("defectNo") String defectNo,
                      @Param("equipmentName") String equipmentName,
                      @Param("urgencyLevel") String urgencyLevel,
                      @Param("status") String status);

    int insertDefect(Defect defect);

    int updateDefect(Defect defect);

    int updateDefectStatusFields(Defect defect);

    WorkOrder findWorkOrderById(@Param("id") Long id);

    WorkOrder findLatestWorkOrderByDefectId(@Param("defectId") Long defectId);

    int insertWorkOrder(WorkOrder workOrder);

    int updateWorkOrder(WorkOrder workOrder);

    List<WorkOrderPageItemVO> findWorkOrderPage(@Param("workOrderNo") String workOrderNo,
                                                @Param("equipmentName") String equipmentName,
                                                @Param("status") String status,
                                                @Param("offset") long offset,
                                                @Param("size") long size);

    long countWorkOrders(@Param("workOrderNo") String workOrderNo,
                         @Param("equipmentName") String equipmentName,
                         @Param("status") String status);

    List<WorkOrderMaterialItemVO> findMaterialsByWorkOrderId(@Param("workOrderId") Long workOrderId);

    int insertMaterial(@Param("workOrderId") Long workOrderId,
                       @Param("materialName") String materialName,
                       @Param("quantity") java.math.BigDecimal quantity,
                       @Param("unit") String unit,
                       @Param("remark") String remark);

    List<WorkOrderProgressPageItemVO> findProgressPage(@Param("workOrderNo") String workOrderNo,
                                                       @Param("progressDesc") String progressDesc,
                                                       @Param("offset") long offset,
                                                       @Param("size") long size);

    long countProgress(@Param("workOrderNo") String workOrderNo,
                       @Param("progressDesc") String progressDesc);

    int insertProgress(@Param("workOrderId") Long workOrderId,
                       @Param("progressDesc") String progressDesc,
                       @Param("measureDesc") String measureDesc,
                       @Param("causeDesc") String causeDesc,
                       @Param("operatorId") Long operatorId);

    List<WorkOrderAcceptPageItemVO> findAcceptPage(@Param("workOrderNo") String workOrderNo,
                                                   @Param("acceptResult") String acceptResult,
                                                   @Param("offset") long offset,
                                                   @Param("size") long size);

    long countAccepts(@Param("workOrderNo") String workOrderNo,
                      @Param("acceptResult") String acceptResult);

    int insertAccept(@Param("workOrderId") Long workOrderId,
                     @Param("accepterId") Long accepterId,
                     @Param("acceptResult") String acceptResult,
                     @Param("score") Integer score,
                     @Param("comment") String comment,
                     @Param("acceptTime") LocalDateTime acceptTime);

    long countPassAcceptByWorkOrderId(@Param("workOrderId") Long workOrderId);

    int insertDefectFlow(@Param("defectId") Long defectId,
                         @Param("defectNo") String defectNo,
                         @Param("action") String action,
                         @Param("fromStatus") String fromStatus,
                         @Param("toStatus") String toStatus,
                         @Param("operatorId") Long operatorId,
                         @Param("operatorName") String operatorName,
                         @Param("opinion") String opinion);

    List<DefectFlowItemVO> findDefectFlows(@Param("defectId") Long defectId);
}