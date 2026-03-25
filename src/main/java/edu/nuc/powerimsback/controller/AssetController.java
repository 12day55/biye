package edu.nuc.powerimsback.controller;

import edu.nuc.powerimsback.common.ApiResponse;
import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.AssetCategorySaveRequest;
import edu.nuc.powerimsback.dto.AssetDeviceSaveRequest;
import edu.nuc.powerimsback.dto.AssetDocSaveRequest;
import edu.nuc.powerimsback.service.AssetService;
import edu.nuc.powerimsback.support.annotation.AuditLog;
import edu.nuc.powerimsback.vo.AssetCategoryItemVO;
import edu.nuc.powerimsback.vo.AssetChangeLogPageItemVO;
import edu.nuc.powerimsback.vo.AssetDevicePageItemVO;
import edu.nuc.powerimsback.vo.AssetDocPageItemVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/asset")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping("/device-categories")
    @Operation(summary = "设备分类列表")
    public ApiResponse<List<AssetCategoryItemVO>> deviceCategories() {
        return ApiResponse.success(assetService.getDeviceCategories());
    }

    @PostMapping("/device-categories")
    @AuditLog(module = "设备资产", businessType = "CREATE_DEVICE_CATEGORY")
    public ApiResponse<Long> createDeviceCategory(@Valid @RequestBody AssetCategorySaveRequest request) {
        return ApiResponse.success(assetService.createDeviceCategory(request));
    }

    @PutMapping("/device-categories/{id}")
    @AuditLog(module = "设备资产", businessType = "UPDATE_DEVICE_CATEGORY")
    public ApiResponse<Boolean> updateDeviceCategory(@PathVariable Long id, @Valid @RequestBody AssetCategorySaveRequest request) {
        return ApiResponse.success(assetService.updateDeviceCategory(id, request));
    }

    @GetMapping("/devices")
    @Operation(summary = "设备分页")
    public ApiResponse<PageResponse<AssetDevicePageItemVO>> devices(@RequestParam(defaultValue = "1") long current,
                                                                    @RequestParam(defaultValue = "20") long size,
                                                                    @RequestParam(required = false) String kksCode,
                                                                    @RequestParam(required = false) String equipmentName,
                                                                    @RequestParam(required = false) String status,
                                                                    @RequestParam(required = false) Long categoryId) {
        return ApiResponse.success(assetService.getDevicePage(current, size, kksCode, equipmentName, status, categoryId));
    }

    @PostMapping("/devices")
    @AuditLog(module = "设备资产", businessType = "CREATE_DEVICE")
    public ApiResponse<Long> createDevice(@Valid @RequestBody AssetDeviceSaveRequest request) {
        return ApiResponse.success(assetService.createDevice(request));
    }

    @PutMapping("/devices/{id}")
    @AuditLog(module = "设备资产", businessType = "UPDATE_DEVICE")
    public ApiResponse<Boolean> updateDevice(@PathVariable Long id, @Valid @RequestBody AssetDeviceSaveRequest request) {
        return ApiResponse.success(assetService.updateDevice(id, request));
    }

    @GetMapping("/device-documents")
    @Operation(summary = "设备文档分页")
    public ApiResponse<PageResponse<AssetDocPageItemVO>> deviceDocuments(@RequestParam(defaultValue = "1") long current,
                                                                         @RequestParam(defaultValue = "20") long size,
                                                                         @RequestParam(required = false) String equipmentName,
                                                                         @RequestParam(required = false) String docName,
                                                                         @RequestParam(required = false) String docType) {
        return ApiResponse.success(assetService.getDeviceDocumentPage(current, size, equipmentName, docName, docType));
    }

    @PostMapping("/device-documents")
    @AuditLog(module = "设备资产", businessType = "CREATE_DEVICE_DOCUMENT")
    public ApiResponse<Long> createDeviceDocument(@Valid @RequestBody AssetDocSaveRequest request) {
        return ApiResponse.success(assetService.createDeviceDocument(request));
    }

    @PutMapping("/device-documents/{id}")
    @AuditLog(module = "设备资产", businessType = "UPDATE_DEVICE_DOCUMENT")
    public ApiResponse<Boolean> updateDeviceDocument(@PathVariable Long id, @Valid @RequestBody AssetDocSaveRequest request) {
        return ApiResponse.success(assetService.updateDeviceDocument(id, request));
    }

    @GetMapping("/device-changes")
    @Operation(summary = "设备变更记录分页")
    public ApiResponse<PageResponse<AssetChangeLogPageItemVO>> deviceChanges(@RequestParam(defaultValue = "1") long current,
                                                                             @RequestParam(defaultValue = "20") long size,
                                                                             @RequestParam(required = false) String equipmentName,
                                                                             @RequestParam(required = false) String changeType) {
        return ApiResponse.success(assetService.getDeviceChangePage(current, size, equipmentName, changeType));
    }

    @GetMapping("/devices/{deviceId}/documents")
    @Operation(summary = "设备关联文档")
    public ApiResponse<List<AssetDocPageItemVO>> deviceDocumentList(@PathVariable Long deviceId) {
        return ApiResponse.success(assetService.getDeviceDocuments(deviceId));
    }

    @GetMapping("/devices/{deviceId}/changes/timeline")
    @Operation(summary = "设备变更时间线")
    public ApiResponse<List<AssetChangeLogPageItemVO>> deviceChangeTimeline(@PathVariable Long deviceId) {
        return ApiResponse.success(assetService.getDeviceChangeTimeline(deviceId));
    }
}