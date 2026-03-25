package edu.nuc.powerimsback.service.impl;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.DefectSaveRequest;
import edu.nuc.powerimsback.dto.DefectStatusUpdateRequest;
import edu.nuc.powerimsback.dto.WorkOrderAcceptSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderMaterialSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderProgressSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderStatusUpdateRequest;
import edu.nuc.powerimsback.entity.Defect;
import edu.nuc.powerimsback.entity.SysUser;
import edu.nuc.powerimsback.entity.WorkOrder;
import edu.nuc.powerimsback.enums.ErrorCode;
import edu.nuc.powerimsback.exception.BusinessException;
import edu.nuc.powerimsback.mapper.DefectMapper;
import edu.nuc.powerimsback.mapper.UserMapper;
import edu.nuc.powerimsback.service.DefectService;
import edu.nuc.powerimsback.util.SecurityUtils;
import edu.nuc.powerimsback.vo.DefectFlowItemVO;
import edu.nuc.powerimsback.vo.DefectPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderAcceptPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderMaterialItemVO;
import edu.nuc.powerimsback.vo.WorkOrderPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderProgressPageItemVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class DefectServiceImpl implements DefectService {

    private static final Set<String> DEFECT_LEVELS = new LinkedHashSet<String>(Arrays.asList("NORMAL", "IMPORTANT", "URGENT"));
    private static final Set<String> DEFECT_STATUS = new LinkedHashSet<String>(Arrays.asList("DRAFT", "SUBMITTED", "ASSIGNED", "PROCESSING", "WAIT_ACCEPT", "DONE"));
    private static final Set<String> WORK_ORDER_STATUS = new LinkedHashSet<String>(Arrays.asList("PROCESSING", "WAIT_ACCEPT", "DONE"));
    private static final Set<String> ACCEPT_RESULTS = new LinkedHashSet<String>(Arrays.asList("PASS", "REJECT"));
    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final DefectMapper defectMapper;
    private final UserMapper userMapper;

    public DefectServiceImpl(DefectMapper defectMapper, UserMapper userMapper) {
        this.defectMapper = defectMapper;
        this.userMapper = userMapper;
    }

    @Override
    public PageResponse<DefectPageItemVO> getDefectPage(long current, long size, String defectNo, String equipmentName, String urgencyLevel, String status) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedLevel = normalizeDefectLevel(urgencyLevel, false);
        String normalizedStatus = normalizeDefectStatus(status, false);
        List<DefectPageItemVO> records = defectMapper.findDefectPage(trimToNull(defectNo), trimToNull(equipmentName), normalizedLevel, normalizedStatus, offset, pageSize);
        long total = defectMapper.countDefects(trimToNull(defectNo), trimToNull(equipmentName), normalizedLevel, normalizedStatus);
        return new PageResponse<DefectPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createDefect(DefectSaveRequest request) {
        validateDefectRequest(request);
        Long currentUserId = SecurityUtils.getLoginUserIdOrNull();
        Defect defect = new Defect();
        defect.setDefectNo(generateDefectNo());
        defect.setDeviceId(request.getEquipmentId());
        defect.setTitle(buildDefectTitle(request.getDefectDesc()));
        defect.setDescription(request.getDefectDesc().trim());
        defect.setLocationDesc(trimToNull(request.getLocationDesc()));
        defect.setHandleSuggestion(trimToNull(request.getHandleSuggestion()));
        defect.setDiscovererId(currentUserId);
        defect.setDiscoverTime(LocalDateTime.now());
        defect.setLevel(normalizeDefectLevel(request.getUrgencyLevel(), true));
        defect.setStatus(normalizeDefectStatus(request.getStatus(), true));
        defectMapper.insertDefect(defect);
        recordDefectFlow(defect, null, defect.getStatus(), "REPORT", defect.getHandleSuggestion());
        return defect.getId();
    }

    @Override
    public boolean updateDefect(Long id, DefectSaveRequest request) {
        validateDefectRequest(request);
        Defect existing = requireDefect(id);
        String sourceStatus = existing.getStatus();
        Defect defect = new Defect();
        defect.setId(id);
        defect.setDeviceId(request.getEquipmentId());
        defect.setTitle(buildDefectTitle(request.getDefectDesc()));
        defect.setDescription(request.getDefectDesc().trim());
        defect.setLocationDesc(trimToNull(request.getLocationDesc()));
        defect.setHandleSuggestion(trimToNull(request.getHandleSuggestion()));
        defect.setLevel(normalizeDefectLevel(request.getUrgencyLevel(), true));
        defect.setStatus(normalizeDefectStatus(request.getStatus(), true));
        boolean updated = defectMapper.updateDefect(defect) > 0;
        if (updated && !sourceStatus.equals(defect.getStatus())) {
            existing.setStatus(defect.getStatus());
            recordDefectFlow(existing, sourceStatus, defect.getStatus(), actionByDefectStatus(defect.getStatus()), request.getHandleSuggestion());
        }
        return updated;
    }

    @Override
    public boolean updateDefectStatus(Long id, DefectStatusUpdateRequest request) {
        Defect defect = requireDefect(id);
        String sourceStatus = defect.getStatus();
        String targetStatus = normalizeDefectStatus(request.getStatus(), true);
        WorkOrder workOrder = defectMapper.findLatestWorkOrderByDefectId(id);
        if ("ASSIGNED".equals(targetStatus) || "PROCESSING".equals(targetStatus)) {
            if (workOrder == null) {
                workOrder = autoCreateWorkOrder(defect, request);
            } else {
                applyAssignInfoToWorkOrder(workOrder, request);
            }
        }
        if ("WAIT_ACCEPT".equals(targetStatus) && workOrder != null) {
            updateWorkOrderStatusInternal(workOrder, "WAIT_ACCEPT");
        }
        if ("DONE".equals(targetStatus)) {
            if (workOrder == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "缺陷未关联工单，不能完成");
            }
            if (defectMapper.countPassAcceptByWorkOrderId(workOrder.getId()) == 0) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "缺陷完成前必须存在一条PASS验收记录");
            }
            updateWorkOrderStatusInternal(workOrder, "DONE");
        }
        Defect updateEntity = buildStatusUpdateEntity(defect, targetStatus, request, workOrder);
        defectMapper.updateDefectStatusFields(updateEntity);
        defect.setStatus(targetStatus);
        defect.setAssignerId(updateEntity.getAssignerId());
        defect.setWorkerId(updateEntity.getWorkerId());
        defect.setPlanFinishTime(updateEntity.getPlanFinishTime());
        defect.setCloseTime(updateEntity.getCloseTime());
        recordDefectFlow(defect, sourceStatus, targetStatus, actionByDefectStatus(targetStatus), firstNonBlank(request.getOpinion(), request.getAssignRemark(), request.getCloseRemark()));
        return true;
    }

    @Override
    public List<DefectFlowItemVO> getDefectFlows(Long id) {
        requireDefect(id);
        return defectMapper.findDefectFlows(id);
    }

    @Override
    public PageResponse<WorkOrderPageItemVO> getWorkOrderPage(long current, long size, String workOrderNo, String equipmentName, String status) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedStatus = normalizeWorkOrderStatus(status, false);
        List<WorkOrderPageItemVO> records = defectMapper.findWorkOrderPage(trimToNull(workOrderNo), trimToNull(equipmentName), normalizedStatus, offset, pageSize);
        long total = defectMapper.countWorkOrders(trimToNull(workOrderNo), trimToNull(equipmentName), normalizedStatus);
        return new PageResponse<WorkOrderPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public boolean updateWorkOrderStatus(Long id, WorkOrderStatusUpdateRequest request) {
        WorkOrder workOrder = requireWorkOrder(id);
        Defect defect = requireDefect(workOrder.getDefectId());
        String sourceStatus = defect.getStatus();
        String targetStatus = normalizeWorkOrderStatus(request.getStatus(), true);
        updateWorkOrderStatusInternal(workOrder, targetStatus);
        String targetDefectStatus = defectStatusByWorkOrderStatus(targetStatus);
        Defect updateEntity = new Defect();
        updateEntity.setId(defect.getId());
        updateEntity.setStatus(targetDefectStatus);
        if ("DONE".equals(targetDefectStatus)) {
            updateEntity.setCloseTime(LocalDateTime.now());
        }
        defectMapper.updateDefectStatusFields(updateEntity);
        defect.setStatus(targetDefectStatus);
        recordDefectFlow(defect, sourceStatus, targetDefectStatus, actionByDefectStatus(targetDefectStatus), "工单状态同步: " + targetStatus);
        return true;
    }

    @Override
    public List<WorkOrderMaterialItemVO> getWorkOrderMaterials(Long id) {
        requireWorkOrder(id);
        return defectMapper.findMaterialsByWorkOrderId(id);
    }

    @Override
    public PageResponse<WorkOrderProgressPageItemVO> getWorkOrderProgressPage(long current, long size, String workOrderNo, String progressDesc) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        List<WorkOrderProgressPageItemVO> records = defectMapper.findProgressPage(trimToNull(workOrderNo), trimToNull(progressDesc), offset, pageSize);
        long total = defectMapper.countProgress(trimToNull(workOrderNo), trimToNull(progressDesc));
        return new PageResponse<WorkOrderProgressPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createWorkOrderProgress(WorkOrderProgressSaveRequest request) {
        requireWorkOrder(request.getWorkOrderId());
        Long operatorId = SecurityUtils.getLoginUserIdOrNull();
        defectMapper.insertProgress(request.getWorkOrderId(), request.getProgressDesc().trim(), trimToNull(request.getMeasureDesc()), trimToNull(request.getCauseDesc()), operatorId);
        return 1L;
    }

    @Override
    public Long createWorkOrderMaterial(WorkOrderMaterialSaveRequest request) {
        requireWorkOrder(request.getWorkOrderId());
        defectMapper.insertMaterial(request.getWorkOrderId(), request.getMaterialName().trim(), request.getQuantity(), request.getUnit().trim(), trimToNull(request.getRemark()));
        return 1L;
    }

    @Override
    public PageResponse<WorkOrderAcceptPageItemVO> getWorkOrderAcceptPage(long current, long size, String workOrderNo, String acceptResult) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalized = normalizeAcceptResult(acceptResult, false);
        List<WorkOrderAcceptPageItemVO> records = defectMapper.findAcceptPage(trimToNull(workOrderNo), normalized, offset, pageSize);
        long total = defectMapper.countAccepts(trimToNull(workOrderNo), normalized);
        return new PageResponse<WorkOrderAcceptPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createWorkOrderAccept(WorkOrderAcceptSaveRequest request) {
        WorkOrder workOrder = requireWorkOrder(request.getWorkOrderId());
        Defect defect = requireDefect(workOrder.getDefectId());
        String sourceStatus = defect.getStatus();
        String acceptResult = normalizeAcceptResult(request.getAcceptResult(), true);
        if (request.getScore() != null && (request.getScore().intValue() < 1 || request.getScore().intValue() > 5)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "score只支持1到5");
        }
        defectMapper.insertAccept(request.getWorkOrderId(), SecurityUtils.getLoginUserIdOrNull(), acceptResult, request.getScore(), trimToNull(request.getComment()), LocalDateTime.now());
        String targetWorkOrderStatus = "PASS".equals(acceptResult) ? "DONE" : "PROCESSING";
        String targetDefectStatus = "PASS".equals(acceptResult) ? "DONE" : "PROCESSING";
        updateWorkOrderStatusInternal(workOrder, targetWorkOrderStatus);
        Defect updateEntity = new Defect();
        updateEntity.setId(defect.getId());
        updateEntity.setStatus(targetDefectStatus);
        updateEntity.setReviewOpinion(trimToNull(request.getComment()));
        if ("PASS".equals(acceptResult)) {
            updateEntity.setCloseTime(LocalDateTime.now());
        }
        defectMapper.updateDefectStatusFields(updateEntity);
        defect.setStatus(targetDefectStatus);
        recordDefectFlow(defect, sourceStatus, targetDefectStatus, "PASS".equals(acceptResult) ? "ACCEPT_PASS" : "ACCEPT_REJECT", request.getComment());
        return 1L;
    }

    private void validateDefectRequest(DefectSaveRequest request) {
        if (defectMapper.countAssetDeviceById(request.getEquipmentId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "设备不存在");
        }
        normalizeDefectLevel(request.getUrgencyLevel(), true);
        normalizeDefectStatus(request.getStatus(), true);
    }

    private Defect requireDefect(Long id) {
        Defect defect = defectMapper.findDefectById(id);
        if (defect == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return defect;
    }

    private WorkOrder requireWorkOrder(Long id) {
        WorkOrder workOrder = defectMapper.findWorkOrderById(id);
        if (workOrder == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return workOrder;
    }

    private WorkOrder autoCreateWorkOrder(Defect defect, DefectStatusUpdateRequest request) {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setWorkOrderNo(generateWorkOrderNo());
        workOrder.setDefectId(defect.getId());
        workOrder.setAssignerId(resolveUserIdByNameOrCurrent(request.getAssignerName()));
        workOrder.setWorkerId(resolveUserIdByName(request.getWorkerName()));
        workOrder.setPlanFinishTime(request.getPlanFinishTime());
        workOrder.setStatus("PROCESSING");
        workOrder.setRemark(trimToNull(request.getAssignRemark()));
        defectMapper.insertWorkOrder(workOrder);
        return workOrder;
    }

    private void updateWorkOrderStatusInternal(WorkOrder workOrder, String targetStatus) {
        workOrder.setStatus(targetStatus);
        defectMapper.updateWorkOrder(workOrder);
    }

    private void applyAssignInfoToWorkOrder(WorkOrder workOrder, DefectStatusUpdateRequest request) {
        Long assignerId = resolveUserIdByNameOrCurrent(request.getAssignerName());
        Long workerId = resolveUserIdByName(request.getWorkerName());
        if (assignerId != null) {
            workOrder.setAssignerId(assignerId);
        }
        if (workerId != null) {
            workOrder.setWorkerId(workerId);
        }
        if (request.getPlanFinishTime() != null) {
            workOrder.setPlanFinishTime(request.getPlanFinishTime());
        }
        if (StringUtils.hasText(request.getAssignRemark())) {
            workOrder.setRemark(request.getAssignRemark().trim());
        }
        defectMapper.updateWorkOrder(workOrder);
    }

    private Defect buildStatusUpdateEntity(Defect defect, String targetStatus, DefectStatusUpdateRequest request, WorkOrder workOrder) {
        Defect updateEntity = new Defect();
        updateEntity.setId(defect.getId());
        updateEntity.setStatus(targetStatus);
        updateEntity.setReviewOpinion(trimToNull(request.getOpinion()));
        if (workOrder != null) {
            updateEntity.setAssignerId(workOrder.getAssignerId());
            updateEntity.setWorkerId(workOrder.getWorkerId());
            updateEntity.setPlanFinishTime(workOrder.getPlanFinishTime());
            updateEntity.setAssignRemark(workOrder.getRemark());
        } else {
            updateEntity.setAssignRemark(trimToNull(request.getAssignRemark()));
        }
        if ("DONE".equals(targetStatus)) {
            updateEntity.setCloseRemark(trimToNull(request.getCloseRemark()));
            updateEntity.setCloseTime(LocalDateTime.now());
        }
        return updateEntity;
    }

    private void recordDefectFlow(Defect defect, String fromStatus, String toStatus, String action, String opinion) {
        SysUser currentUser = currentLoginUser();
        defectMapper.insertDefectFlow(defect.getId(), defect.getDefectNo(), action, fromStatus, toStatus, currentUser == null ? null : currentUser.getId(), currentUser == null ? null : currentUser.getRealName(), trimToNull(opinion));
    }

    private SysUser currentLoginUser() {
        Long userId = SecurityUtils.getLoginUserIdOrNull();
        return userId == null ? null : userMapper.findById(userId);
    }

    private Long resolveUserIdByName(String realName) {
        String normalized = trimToNull(realName);
        if (!StringUtils.hasText(normalized)) {
            return null;
        }
        SysUser user = userMapper.findByRealName(normalized);
        if (user == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户不存在: " + normalized);
        }
        return user.getId();
    }

    private Long resolveUserIdByNameOrCurrent(String realName) {
        Long resolved = resolveUserIdByName(realName);
        return resolved != null ? resolved : SecurityUtils.getLoginUserIdOrNull();
    }

    private String normalizeDefectLevel(String level, boolean required) {
        String normalized = trimToNull(level);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "urgencyLevel不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!DEFECT_LEVELS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "urgencyLevel只支持NORMAL、IMPORTANT、URGENT");
        }
        return upper;
    }

    private String normalizeDefectStatus(String status, boolean required) {
        String normalized = trimToNull(status);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "status不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!DEFECT_STATUS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "缺陷状态不支持: " + upper);
        }
        return upper;
    }

    private String normalizeWorkOrderStatus(String status, boolean required) {
        String normalized = trimToNull(status);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "status不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!WORK_ORDER_STATUS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "工单状态只支持PROCESSING、WAIT_ACCEPT、DONE");
        }
        return upper;
    }

    private String normalizeAcceptResult(String result, boolean required) {
        String normalized = trimToNull(result);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "acceptResult不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!ACCEPT_RESULTS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "acceptResult只支持PASS、REJECT");
        }
        return upper;
    }

    private String defectStatusByWorkOrderStatus(String workOrderStatus) {
        if ("WAIT_ACCEPT".equals(workOrderStatus)) {
            return "WAIT_ACCEPT";
        }
        if ("DONE".equals(workOrderStatus)) {
            return "DONE";
        }
        return "PROCESSING";
    }

    private String actionByDefectStatus(String defectStatus) {
        if ("SUBMITTED".equals(defectStatus)) {
            return "SUBMIT";
        }
        if ("ASSIGNED".equals(defectStatus)) {
            return "ASSIGN";
        }
        if ("PROCESSING".equals(defectStatus) || "WAIT_ACCEPT".equals(defectStatus)) {
            return "PROCESS";
        }
        if ("DONE".equals(defectStatus)) {
            return "CLOSE";
        }
        return "REPORT";
    }

    private String buildDefectTitle(String defectDesc) {
        String text = defectDesc.trim();
        return text.length() > 120 ? text.substring(0, 120) : text;
    }

    private String generateDefectNo() {
        return "DF" + LocalDateTime.now().format(NO_FORMATTER);
    }

    private String generateWorkOrderNo() {
        return "WO" + LocalDateTime.now().format(NO_FORMATTER);
    }

    private long normalizePageNum(long current) {
        return current <= 0 ? 1 : current;
    }

    private long normalizePageSize(long size) {
        return size <= 0 ? 20 : size;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.hasText(value)) {
                return value.trim();
            }
        }
        return null;
    }
}