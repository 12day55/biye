package edu.nuc.powerimsback.service;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.DefectSaveRequest;
import edu.nuc.powerimsback.dto.DefectStatusUpdateRequest;
import edu.nuc.powerimsback.dto.WorkOrderAcceptSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderMaterialSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderProgressSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderStatusUpdateRequest;
import edu.nuc.powerimsback.vo.DefectFlowItemVO;
import edu.nuc.powerimsback.vo.DefectPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderAcceptPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderMaterialItemVO;
import edu.nuc.powerimsback.vo.WorkOrderPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderProgressPageItemVO;

import java.util.List;

public interface DefectService {

    PageResponse<DefectPageItemVO> getDefectPage(long current, long size, String defectNo, String equipmentName, String urgencyLevel, String status);
    Long createDefect(DefectSaveRequest request);
    boolean updateDefect(Long id, DefectSaveRequest request);
    boolean updateDefectStatus(Long id, DefectStatusUpdateRequest request);
    List<DefectFlowItemVO> getDefectFlows(Long id);
    PageResponse<WorkOrderPageItemVO> getWorkOrderPage(long current, long size, String workOrderNo, String equipmentName, String status);
    boolean updateWorkOrderStatus(Long id, WorkOrderStatusUpdateRequest request);
    List<WorkOrderMaterialItemVO> getWorkOrderMaterials(Long id);
    PageResponse<WorkOrderProgressPageItemVO> getWorkOrderProgressPage(long current, long size, String workOrderNo, String progressDesc);
    Long createWorkOrderProgress(WorkOrderProgressSaveRequest request);
    Long createWorkOrderMaterial(WorkOrderMaterialSaveRequest request);
    PageResponse<WorkOrderAcceptPageItemVO> getWorkOrderAcceptPage(long current, long size, String workOrderNo, String acceptResult);
    Long createWorkOrderAccept(WorkOrderAcceptSaveRequest request);
}