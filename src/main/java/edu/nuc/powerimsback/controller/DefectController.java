package edu.nuc.powerimsback.controller;

import edu.nuc.powerimsback.common.ApiResponse;
import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.DefectSaveRequest;
import edu.nuc.powerimsback.dto.DefectStatusUpdateRequest;
import edu.nuc.powerimsback.dto.WorkOrderAcceptSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderMaterialSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderProgressSaveRequest;
import edu.nuc.powerimsback.dto.WorkOrderStatusUpdateRequest;
import edu.nuc.powerimsback.service.DefectService;
import edu.nuc.powerimsback.support.annotation.AuditLog;
import edu.nuc.powerimsback.vo.DefectFlowItemVO;
import edu.nuc.powerimsback.vo.DefectPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderAcceptPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderMaterialItemVO;
import edu.nuc.powerimsback.vo.WorkOrderPageItemVO;
import edu.nuc.powerimsback.vo.WorkOrderProgressPageItemVO;
import io.swagger.v3.oas.annotations.Operation;
import cn.dev33.satoken.annotation.SaCheckPermission;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/defect")
public class DefectController {

    private final DefectService defectService;

    public DefectController(DefectService defectService) {
        this.defectService = defectService;
    }

    @GetMapping("/defects")
    @Operation(summary = "缺陷分页")
    public ApiResponse<PageResponse<DefectPageItemVO>> defects(@RequestParam(defaultValue = "1") long current,
                                                               @RequestParam(defaultValue = "20") long size,
                                                               @RequestParam(required = false) String defectNo,
                                                               @RequestParam(required = false) String equipmentName,
                                                               @RequestParam(required = false) String urgencyLevel,
                                                               @RequestParam(required = false) String status) {
        return ApiResponse.success(defectService.getDefectPage(current, size, defectNo, equipmentName, urgencyLevel, status));
    }

    @PostMapping("/defects")
    @AuditLog(module = "缺陷维修", businessType = "CREATE_DEFECT")
    public ApiResponse<Long> createDefect(@Valid @RequestBody DefectSaveRequest request) {
        return ApiResponse.success(defectService.createDefect(request));
    }

    @PutMapping("/defects/{id}")
    @AuditLog(module = "缺陷维修", businessType = "UPDATE_DEFECT")
    public ApiResponse<Boolean> updateDefect(@PathVariable Long id, @Valid @RequestBody DefectSaveRequest request) {
        return ApiResponse.success(defectService.updateDefect(id, request));
    }

    @PatchMapping("/defects/{id}/status")
    @AuditLog(module = "缺陷维修", businessType = "UPDATE_DEFECT_STATUS")
    public ApiResponse<Boolean> updateDefectStatus(@PathVariable Long id, @Valid @RequestBody DefectStatusUpdateRequest request) {
        return ApiResponse.success(defectService.updateDefectStatus(id, request));
    }

    @GetMapping("/defects/{id}/flows")
    @Operation(summary = "缺陷流转记录")
    public ApiResponse<List<DefectFlowItemVO>> defectFlows(@PathVariable Long id) {
        return ApiResponse.success(defectService.getDefectFlows(id));
    }

    @GetMapping("/work-orders")
    @Operation(summary = "工单分页")
    public ApiResponse<PageResponse<WorkOrderPageItemVO>> workOrders(@RequestParam(defaultValue = "1") long current,
                                                                     @RequestParam(defaultValue = "20") long size,
                                                                     @RequestParam(required = false) String workOrderNo,
                                                                     @RequestParam(required = false) String equipmentName,
                                                                     @RequestParam(required = false) String status) {
        return ApiResponse.success(defectService.getWorkOrderPage(current, size, workOrderNo, equipmentName, status));
    }

    @PatchMapping("/work-orders/{id}/status")
    @AuditLog(module = "缺陷维修", businessType = "UPDATE_WORK_ORDER_STATUS")
    public ApiResponse<Boolean> updateWorkOrderStatus(@PathVariable Long id, @Valid @RequestBody WorkOrderStatusUpdateRequest request) {
        return ApiResponse.success(defectService.updateWorkOrderStatus(id, request));
    }

    @GetMapping("/work-orders/{id}/materials")
    @Operation(summary = "工单耗材列表")
    public ApiResponse<List<WorkOrderMaterialItemVO>> workOrderMaterials(@PathVariable Long id) {
        return ApiResponse.success(defectService.getWorkOrderMaterials(id));
    }

    @GetMapping("/work-order-progress")
    @Operation(summary = "工单进度分页")
    public ApiResponse<PageResponse<WorkOrderProgressPageItemVO>> workOrderProgress(@RequestParam(defaultValue = "1") long current,
                                                                                    @RequestParam(defaultValue = "20") long size,
                                                                                    @RequestParam(required = false) String workOrderNo,
                                                                                    @RequestParam(required = false) String progressDesc) {
        return ApiResponse.success(defectService.getWorkOrderProgressPage(current, size, workOrderNo, progressDesc));
    }

    @PostMapping("/work-order-progress")
    @AuditLog(module = "缺陷维修", businessType = "CREATE_WORK_ORDER_PROGRESS")
    public ApiResponse<Long> createWorkOrderProgress(@Valid @RequestBody WorkOrderProgressSaveRequest request) {
        return ApiResponse.success(defectService.createWorkOrderProgress(request));
    }

    @PostMapping("/work-order-materials")
    @AuditLog(module = "缺陷维修", businessType = "CREATE_WORK_ORDER_MATERIAL")
    public ApiResponse<Long> createWorkOrderMaterial(@Valid @RequestBody WorkOrderMaterialSaveRequest request) {
        return ApiResponse.success(defectService.createWorkOrderMaterial(request));
    }

    @GetMapping("/work-order-accepts")
    @Operation(summary = "工单验收分页")
    public ApiResponse<PageResponse<WorkOrderAcceptPageItemVO>> workOrderAccepts(@RequestParam(defaultValue = "1") long current,
                                                                                  @RequestParam(defaultValue = "20") long size,
                                                                                  @RequestParam(required = false) String workOrderNo,
                                                                                  @RequestParam(required = false) String acceptResult) {
        return ApiResponse.success(defectService.getWorkOrderAcceptPage(current, size, workOrderNo, acceptResult));
    }

    @PostMapping("/work-order-accepts")
    @SaCheckPermission("ticket:work:approve")
    @AuditLog(module = "缺陷维修", businessType = "CREATE_WORK_ORDER_ACCEPT")
    public ApiResponse<Long> createWorkOrderAccept(@Valid @RequestBody WorkOrderAcceptSaveRequest request) {
        return ApiResponse.success(defectService.createWorkOrderAccept(request));
    }
}
