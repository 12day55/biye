package edu.nuc.powerimsback.service;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.AssetCategorySaveRequest;
import edu.nuc.powerimsback.dto.AssetDeviceSaveRequest;
import edu.nuc.powerimsback.dto.AssetDocSaveRequest;
import edu.nuc.powerimsback.vo.AssetCategoryItemVO;
import edu.nuc.powerimsback.vo.AssetChangeLogPageItemVO;
import edu.nuc.powerimsback.vo.AssetDevicePageItemVO;
import edu.nuc.powerimsback.vo.AssetDocPageItemVO;

import java.util.List;

public interface AssetService {

    List<AssetCategoryItemVO> getDeviceCategories();

    Long createDeviceCategory(AssetCategorySaveRequest request);

    boolean updateDeviceCategory(Long id, AssetCategorySaveRequest request);

    PageResponse<AssetDevicePageItemVO> getDevicePage(long current, long size, String kksCode, String equipmentName, String status, Long categoryId);

    Long createDevice(AssetDeviceSaveRequest request);

    boolean updateDevice(Long id, AssetDeviceSaveRequest request);

    PageResponse<AssetDocPageItemVO> getDeviceDocumentPage(long current, long size, String equipmentName, String docName, String docType);

    Long createDeviceDocument(AssetDocSaveRequest request);

    boolean updateDeviceDocument(Long id, AssetDocSaveRequest request);

    PageResponse<AssetChangeLogPageItemVO> getDeviceChangePage(long current, long size, String equipmentName, String changeType);

    List<AssetDocPageItemVO> getDeviceDocuments(Long deviceId);

    List<AssetChangeLogPageItemVO> getDeviceChangeTimeline(Long deviceId);
}