package edu.nuc.powerimsback.service.impl;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.AssetCategorySaveRequest;
import edu.nuc.powerimsback.dto.AssetDeviceSaveRequest;
import edu.nuc.powerimsback.dto.AssetDocSaveRequest;
import edu.nuc.powerimsback.entity.AssetCategory;
import edu.nuc.powerimsback.entity.AssetChangeLog;
import edu.nuc.powerimsback.entity.AssetDevice;
import edu.nuc.powerimsback.entity.AssetDoc;
import edu.nuc.powerimsback.enums.ErrorCode;
import edu.nuc.powerimsback.exception.BusinessException;
import edu.nuc.powerimsback.mapper.AssetMapper;
import edu.nuc.powerimsback.service.AssetService;
import edu.nuc.powerimsback.util.SecurityUtils;
import edu.nuc.powerimsback.vo.AssetCategoryItemVO;
import edu.nuc.powerimsback.vo.AssetChangeLogPageItemVO;
import edu.nuc.powerimsback.vo.AssetDevicePageItemVO;
import edu.nuc.powerimsback.vo.AssetDocPageItemVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class AssetServiceImpl implements AssetService {

    private static final Set<String> SUPPORTED_DEVICE_STATUS = new LinkedHashSet<String>(Arrays.asList("RUNNING", "STOPPED", "MAINTENANCE"));
    private static final Set<String> SUPPORTED_DOC_TYPE = new LinkedHashSet<String>(Arrays.asList("MANUAL", "DRAWING", "REPORT", "OTHER"));
    private static final Set<String> SUPPORTED_CHANGE_TYPE = new LinkedHashSet<String>(Arrays.asList("STATUS", "INFO"));

    private final AssetMapper assetMapper;

    public AssetServiceImpl(AssetMapper assetMapper) {
        this.assetMapper = assetMapper;
    }

    @Override
    public List<AssetCategoryItemVO> getDeviceCategories() {
        List<AssetCategory> categories = assetMapper.findAllCategories();
        List<AssetCategoryItemVO> records = new ArrayList<AssetCategoryItemVO>();
        for (AssetCategory category : categories) {
            AssetCategoryItemVO item = new AssetCategoryItemVO();
            item.setId(category.getId());
            item.setParentId(category.getParentId());
            item.setCategoryName(category.getCategoryName());
            item.setOrderNum(category.getSortNo());
            item.setCreateTime(category.getCreateTime());
            records.add(item);
        }
        return records;
    }

    @Override
    public Long createDeviceCategory(AssetCategorySaveRequest request) {
        validateCategoryRequest(request, null);
        AssetCategory category = new AssetCategory();
        category.setParentId(request.getParentId());
        category.setCategoryName(request.getCategoryName().trim());
        category.setSortNo(defaultSortNo(request.getOrderNum()));
        category.setEnabled(Boolean.TRUE);
        assetMapper.insertCategory(category);
        return category.getId();
    }

    @Override
    public boolean updateDeviceCategory(Long id, AssetCategorySaveRequest request) {
        validateCategoryRequest(request, id);
        AssetCategory category = new AssetCategory();
        category.setId(id);
        category.setParentId(request.getParentId());
        category.setCategoryName(request.getCategoryName().trim());
        category.setSortNo(defaultSortNo(request.getOrderNum()));
        if (assetMapper.updateCategory(category) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return true;
    }

    @Override
    public PageResponse<AssetDevicePageItemVO> getDevicePage(long current, long size, String kksCode, String equipmentName, String status, Long categoryId) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedStatus = normalizeDeviceStatus(status, false);
        List<AssetDevicePageItemVO> records = assetMapper.findDevicePage(trimToNull(kksCode), trimToNull(equipmentName), normalizedStatus, categoryId, offset, pageSize);
        long total = assetMapper.countDevices(trimToNull(kksCode), trimToNull(equipmentName), normalizedStatus, categoryId);
        return new PageResponse<AssetDevicePageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createDevice(AssetDeviceSaveRequest request) {
        validateDeviceRequest(request, null);
        AssetDevice device = buildDeviceEntity(null, request);
        assetMapper.insertDevice(device);
        return device.getId();
    }

    @Override
    public boolean updateDevice(Long id, AssetDeviceSaveRequest request) {
        AssetDevice existing = requireDevice(id);
        validateDeviceRequest(request, id);
        AssetDevice updated = buildDeviceEntity(id, request);
        if (assetMapper.updateDevice(updated) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        writeDeviceChangeLogs(existing, updated);
        return true;
    }

    @Override
    public PageResponse<AssetDocPageItemVO> getDeviceDocumentPage(long current, long size, String equipmentName, String docName, String docType) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedDocType = normalizeDocType(docType, false);
        List<AssetDocPageItemVO> records = assetMapper.findDocPage(trimToNull(equipmentName), trimToNull(docName), normalizedDocType, offset, pageSize);
        long total = assetMapper.countDocs(trimToNull(equipmentName), trimToNull(docName), normalizedDocType);
        return new PageResponse<AssetDocPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public Long createDeviceDocument(AssetDocSaveRequest request) {
        validateDocRequest(request);
        AssetDoc doc = new AssetDoc();
        doc.setDeviceId(request.getEquipmentId());
        doc.setDocName(request.getDocName().trim());
        doc.setDocType(normalizeDocType(request.getDocType(), true));
        doc.setFileUrl(request.getFileUrl().trim());
        doc.setUploaderId(SecurityUtils.getLoginUserIdOrNull());
        assetMapper.insertDoc(doc);
        return doc.getId();
    }

    @Override
    public boolean updateDeviceDocument(Long id, AssetDocSaveRequest request) {
        validateDocRequest(request);
        if (assetMapper.countDocById(id) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        AssetDoc doc = new AssetDoc();
        doc.setId(id);
        doc.setDeviceId(request.getEquipmentId());
        doc.setDocName(request.getDocName().trim());
        doc.setDocType(normalizeDocType(request.getDocType(), true));
        doc.setFileUrl(request.getFileUrl().trim());
        return assetMapper.updateDoc(doc) > 0;
    }

    @Override
    public PageResponse<AssetChangeLogPageItemVO> getDeviceChangePage(long current, long size, String equipmentName, String changeType) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedChangeType = normalizeChangeType(changeType, false);
        List<AssetChangeLogPageItemVO> records = assetMapper.findChangePage(trimToNull(equipmentName), normalizedChangeType, offset, pageSize);
        long total = assetMapper.countChanges(trimToNull(equipmentName), normalizedChangeType);
        return new PageResponse<AssetChangeLogPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    public List<AssetDocPageItemVO> getDeviceDocuments(Long deviceId) {
        requireDevice(deviceId);
        return assetMapper.findDocsByDeviceId(deviceId);
    }

    @Override
    public List<AssetChangeLogPageItemVO> getDeviceChangeTimeline(Long deviceId) {
        requireDevice(deviceId);
        return assetMapper.findChangesByDeviceId(deviceId);
    }

    private void validateCategoryRequest(AssetCategorySaveRequest request, Long id) {
        if (request.getParentId().longValue() != 0L && assetMapper.countCategoryById(request.getParentId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "父分类不存在");
        }
        if (id != null && id.equals(request.getParentId())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "父分类不能是自己");
        }
    }

    private void validateDeviceRequest(AssetDeviceSaveRequest request, Long id) {
        if (assetMapper.countCategoryById(request.getCategoryId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "设备分类不存在");
        }
        long count = id == null ? assetMapper.countDeviceByKks(request.getKksCode().trim()) : assetMapper.countDeviceByKksExcludeId(request.getKksCode().trim(), id);
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "kksCode已存在");
        }
        normalizeDeviceStatus(request.getStatus(), true);
    }

    private void validateDocRequest(AssetDocSaveRequest request) {
        if (assetMapper.countDeviceById(request.getEquipmentId()) == 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "设备不存在");
        }
        normalizeDocType(request.getDocType(), true);
    }

    private AssetDevice buildDeviceEntity(Long id, AssetDeviceSaveRequest request) {
        AssetDevice device = new AssetDevice();
        device.setId(id);
        device.setCategoryId(request.getCategoryId());
        device.setDeviceName(request.getEquipmentName().trim());
        device.setKksCode(request.getKksCode().trim());
        device.setModel(trimToNull(request.getModelNumber()));
        device.setManufacturer(trimToNull(request.getManufacturer()));
        device.setLocation(trimToNull(request.getInstallLocation()));
        device.setCommissionDate(request.getCommissionDate());
        device.setStatus(normalizeDeviceStatus(request.getStatus(), true));
        return device;
    }

    private AssetDevice requireDevice(Long id) {
        AssetDevice device = assetMapper.findDeviceById(id);
        if (device == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return device;
    }

    private void writeDeviceChangeLogs(AssetDevice existing, AssetDevice updated) {
        if (!Objects.equals(existing.getStatus(), updated.getStatus())) {
            insertChangeLog(existing.getId(), "STATUS", existing.getStatus(), updated.getStatus());
        }
        String oldSnapshot = buildInfoSnapshot(existing);
        String newSnapshot = buildInfoSnapshot(updated);
        if (!Objects.equals(oldSnapshot, newSnapshot)) {
            insertChangeLog(existing.getId(), "INFO", oldSnapshot, newSnapshot);
        }
    }

    private void insertChangeLog(Long deviceId, String changeType, String oldValue, String newValue) {
        AssetChangeLog changeLog = new AssetChangeLog();
        changeLog.setDeviceId(deviceId);
        changeLog.setChangeType(changeType);
        changeLog.setOldValue(oldValue);
        changeLog.setNewValue(newValue);
        changeLog.setOperatorId(SecurityUtils.getLoginUserIdOrNull());
        assetMapper.insertChangeLog(changeLog);
    }

    private String buildInfoSnapshot(AssetDevice device) {
        return new StringBuilder()
            .append("设备名称=").append(nullSafe(device.getDeviceName()))
            .append(",分类ID=").append(device.getCategoryId() == null ? "" : device.getCategoryId())
            .append(",KKS=").append(nullSafe(device.getKksCode()))
            .append(",型号=").append(nullSafe(device.getModel()))
            .append(",厂家=").append(nullSafe(device.getManufacturer()))
            .append(",位置=").append(nullSafe(device.getLocation()))
            .append(",投运日期=").append(device.getCommissionDate() == null ? "" : device.getCommissionDate())
            .toString();
    }

    private String normalizeDeviceStatus(String status, boolean required) {
        String normalized = trimToNull(status);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "status不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!SUPPORTED_DEVICE_STATUS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "status只支持RUNNING、STOPPED、MAINTENANCE");
        }
        return upper;
    }

    private String normalizeDocType(String docType, boolean required) {
        String normalized = trimToNull(docType);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "docType不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!SUPPORTED_DOC_TYPE.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "docType只支持MANUAL、DRAWING、REPORT、OTHER");
        }
        return upper;
    }

    private String normalizeChangeType(String changeType, boolean required) {
        String normalized = trimToNull(changeType);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "changeType不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!SUPPORTED_CHANGE_TYPE.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "changeType只支持STATUS、INFO");
        }
        return upper;
    }

    private long normalizePageNum(long current) {
        return current <= 0 ? 1 : current;
    }

    private long normalizePageSize(long size) {
        return size <= 0 ? 20 : size;
    }

    private Integer defaultSortNo(Integer sortNo) {
        return sortNo == null ? 0 : sortNo;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}