package edu.nuc.powerimsback.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.TicketSaveRequest;
import edu.nuc.powerimsback.dto.TicketStatusUpdateRequest;
import edu.nuc.powerimsback.dto.TicketTemplateSaveRequest;
import edu.nuc.powerimsback.entity.SysUser;
import edu.nuc.powerimsback.entity.Ticket;
import edu.nuc.powerimsback.entity.TicketOperateDetail;
import edu.nuc.powerimsback.entity.TicketTemplate;
import edu.nuc.powerimsback.entity.TicketWorkDetail;
import edu.nuc.powerimsback.enums.ErrorCode;
import edu.nuc.powerimsback.exception.BusinessException;
import edu.nuc.powerimsback.mapper.TicketMapper;
import edu.nuc.powerimsback.mapper.UserMapper;
import edu.nuc.powerimsback.service.TicketService;
import edu.nuc.powerimsback.util.SecurityUtils;
import edu.nuc.powerimsback.vo.TicketArchivePageItemVO;
import edu.nuc.powerimsback.vo.TicketFlowItemVO;
import edu.nuc.powerimsback.vo.TicketPageItemVO;
import edu.nuc.powerimsback.vo.TicketTemplatePageItemVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class TicketServiceImpl implements TicketService {

    private static final Set<String> TICKET_TYPES = new LinkedHashSet<String>(Arrays.asList("WORK", "OPERATE"));
    private static final Set<String> TICKET_STATUS = new LinkedHashSet<String>(Arrays.asList("DRAFT", "PENDING", "APPROVED", "PERMITTED", "EXECUTING", "FINISHED", "ARCHIVED"));
    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final TicketMapper ticketMapper;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    public TicketServiceImpl(TicketMapper ticketMapper, UserMapper userMapper, ObjectMapper objectMapper) {
        this.ticketMapper = ticketMapper;
        this.userMapper = userMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public PageResponse<TicketTemplatePageItemVO> getTemplatePage(long current, long size, String templateName, String ticketType) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedType = normalizeTicketType(ticketType, false);
        List<TicketTemplatePageItemVO> records = ticketMapper.findTemplatePage(trimToNull(templateName), normalizedType, offset, pageSize);
        long total = ticketMapper.countTemplates(trimToNull(templateName), normalizedType);
        return new PageResponse<TicketTemplatePageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    @Transactional
    public Long createTemplate(TicketTemplateSaveRequest request) {
        TicketTemplate template = new TicketTemplate();
        template.setTemplateName(request.getTemplateName().trim());
        template.setTicketType(normalizeTicketType(request.getTicketType(), true));
        template.setEnabled(request.getEnabled());
        template.setTemplateJson(validateJson(request.getTemplateJson()));
        template.setCreatorId(SecurityUtils.getLoginUserIdOrNull());
        ticketMapper.insertTemplate(template);
        return template.getId();
    }

    @Override
    @Transactional
    public boolean updateTemplate(Long id, TicketTemplateSaveRequest request) {
        requireTemplate(id);
        TicketTemplate template = new TicketTemplate();
        template.setId(id);
        template.setTemplateName(request.getTemplateName().trim());
        template.setTicketType(normalizeTicketType(request.getTicketType(), true));
        template.setEnabled(request.getEnabled());
        template.setTemplateJson(validateJson(request.getTemplateJson()));
        return ticketMapper.updateTemplate(template) > 0;
    }

    @Override
    public Map<String, Object> applyTemplate(Long id) {
        TicketTemplate template = requireTemplate(id);
        Map<String, Object> data = parseJsonToMap(template.getTemplateJson());
        if ("WORK".equals(template.getTicketType())) {
            ensureKey(data, "ticketKind");
            ensureKey(data, "workContent");
            ensureKey(data, "safetyMeasures");
            ensureKey(data, "teamMembers");
        } else {
            ensureKey(data, "taskName");
            ensureKey(data, "opType");
            ensureKey(data, "stepsSummary");
        }
        return data;
    }

    @Override
    public PageResponse<TicketPageItemVO> getTicketPage(long current, long size, String ticketNo, String ticketType, String status) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedType = normalizeTicketType(ticketType, false);
        String normalizedStatus = normalizeTicketStatus(status, false);
        List<TicketPageItemVO> records = ticketMapper.findTicketPage(trimToNull(ticketNo), normalizedType, normalizedStatus, offset, pageSize);
        long total = ticketMapper.countTickets(trimToNull(ticketNo), normalizedType, normalizedStatus);
        return new PageResponse<TicketPageItemVO>(records, pageNum, pageSize, total);
    }

    @Override
    @Transactional
    public Long createTicket(TicketSaveRequest request) {
        validateTicketRequest(request);
        Ticket ticket = buildTicketEntity(null, request);
        ticket.setCreatorId(SecurityUtils.getLoginUserIdOrNull());
        SysUser currentUser = currentUser();
        ticket.setDeptId(currentUser == null ? null : currentUser.getDeptId());
        ticket.setArchived(Boolean.FALSE);
        ticketMapper.insertTicket(ticket);
        saveTicketDetail(ticket.getId(), request);
        recordTicketFlow(ticket.getId(), "CREATE", null, ticket.getStatus(), null);
        return ticket.getId();
    }

    @Override
    @Transactional
    public boolean updateTicket(Long id, TicketSaveRequest request) {
        Ticket existing = requireTicket(id);
        validateTicketRequest(request);
        if (!existing.getTicketType().equalsIgnoreCase(request.getTicketType().trim())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "票据类型不允许修改");
        }
        Ticket ticket = buildTicketEntity(id, request);
        ticket.setArchived(Boolean.TRUE.equals(existing.getArchived()));
        if (ticketMapper.updateTicket(ticket) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        saveTicketDetail(id, request);
        return true;
    }

    @Override
    @Transactional
    public boolean updateTicketStatus(Long id, TicketStatusUpdateRequest request) {
        Ticket ticket = requireTicket(id);
        String targetStatus = normalizeTicketStatus(request.getStatus(), true);
        String fromStatus = ticket.getStatus();
        validateStatusTransition(ticket.getTicketType(), fromStatus, targetStatus);
        ticket.setStatus(targetStatus);
        if ("ARCHIVED".equals(targetStatus)) {
            ticket.setArchived(Boolean.TRUE);
        }
        ticketMapper.updateTicket(ticket);
        recordTicketFlow(id, actionByStatus(targetStatus), fromStatus, targetStatus, request.getOpinion());
        if ("ARCHIVED".equals(targetStatus)) {
            createArchive(ticket);
        }
        return true;
    }

    @Override
    public List<TicketFlowItemVO> getTicketFlows(Long id) {
        requireTicket(id);
        return ticketMapper.findTicketFlows(id);
    }

    @Override
    public PageResponse<TicketArchivePageItemVO> getArchivePage(long current, long size, String ticketNo, String keyword, String ticketType, List<String> archiveDateRange) {
        long pageNum = normalizePageNum(current);
        long pageSize = normalizePageSize(size);
        long offset = (pageNum - 1) * pageSize;
        String normalizedType = normalizeTicketType(ticketType, false);
        LocalDateTime archiveStart = null;
        LocalDateTime archiveEnd = null;
        if (archiveDateRange != null && !archiveDateRange.isEmpty()) {
            if (archiveDateRange.size() > 0 && StringUtils.hasText(archiveDateRange.get(0))) {
                archiveStart = LocalDate.parse(archiveDateRange.get(0)).atStartOfDay();
            }
            if (archiveDateRange.size() > 1 && StringUtils.hasText(archiveDateRange.get(1))) {
                archiveEnd = LocalDateTime.of(LocalDate.parse(archiveDateRange.get(1)), LocalTime.of(23, 59, 59));
            }
        }
        List<TicketArchivePageItemVO> records = ticketMapper.findArchivePage(trimToNull(ticketNo), trimToNull(keyword), normalizedType, archiveStart, archiveEnd, offset, pageSize);
        long total = ticketMapper.countArchives(trimToNull(ticketNo), trimToNull(keyword), normalizedType, archiveStart, archiveEnd);
        return new PageResponse<TicketArchivePageItemVO>(records, pageNum, pageSize, total);
    }

    private void validateTicketRequest(TicketSaveRequest request) {
        String ticketType = normalizeTicketType(request.getTicketType(), true);
        String ticketStatus = normalizeTicketStatus(request.getStatus(), true);
        if (!"DRAFT".equals(ticketStatus) && !"PENDING".equals(ticketStatus) && !"APPROVED".equals(ticketStatus) && !"PERMITTED".equals(ticketStatus) && !"EXECUTING".equals(ticketStatus) && !"FINISHED".equals(ticketStatus)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "新建或编辑票据不支持ARCHIVED状态");
        }
        if ("WORK".equals(ticketType)) {
            requireField(request.getTicketKind(), "ticketKind");
            requireField(request.getWorkContent(), "workContent");
        } else {
            requireField(request.getTaskName(), "taskName");
            requireField(request.getOpType(), "opType");
            requireField(request.getStepsSummary(), "stepsSummary");
        }
    }

    private Ticket buildTicketEntity(Long id, TicketSaveRequest request) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setTicketNo(resolveTicketNo(request.getTicketNo(), id));
        ticket.setTicketType(normalizeTicketType(request.getTicketType(), true));
        ticket.setStatus(normalizeTicketStatus(request.getStatus(), true));
        ticket.setWorkPlace(trimToNull(request.getWorkPlace()));
        ticket.setPlanStartTime(request.getPlanStartTime());
        ticket.setPlanEndTime(request.getPlanEndTime());
        return ticket;
    }

    private void saveTicketDetail(Long ticketId, TicketSaveRequest request) {
        if ("WORK".equals(normalizeTicketType(request.getTicketType(), true))) {
            ObjectNode node = objectMapper.createObjectNode();
            node.put("ticketKind", trimToNull(request.getTicketKind()));
            node.put("workContent", trimToNull(request.getWorkContent()));
            node.put("teamMembers", trimToNull(request.getTeamMembers()));
            TicketWorkDetail detail = new TicketWorkDetail();
            detail.setTicketId(ticketId);
            detail.setResponsibleId(resolveUserIdByName(request.getResponsibleName()));
            detail.setPermitterId(resolveUserIdByName(request.getPermitterName()));
            detail.setSafetyMeasures(trimToNull(request.getSafetyMeasures()));
            detail.setExtraJson(writeJson(node));
            if (ticketMapper.findWorkDetailByTicketId(ticketId) == null) {
                ticketMapper.insertWorkDetail(detail);
            } else {
                ticketMapper.updateWorkDetail(detail);
            }
        } else {
            ObjectNode node = objectMapper.createObjectNode();
            node.put("taskName", trimToNull(request.getTaskName()));
            node.put("opType", trimToNull(request.getOpType()));
            node.put("guardianName", trimToNull(request.getGuardianName()));
            node.put("dutyManagerName", trimToNull(request.getDutyManagerName()));
            ObjectNode stepsNode = objectMapper.createObjectNode();
            stepsNode.put("stepsSummary", trimToNull(request.getStepsSummary()));
            TicketOperateDetail detail = new TicketOperateDetail();
            detail.setTicketId(ticketId);
            detail.setOperatorId(resolveUserIdByName(request.getOperatorName()));
            detail.setStepsJson(writeJson(stepsNode));
            detail.setExtraJson(writeJson(node));
            if (ticketMapper.findOperateDetailByTicketId(ticketId) == null) {
                ticketMapper.insertOperateDetail(detail);
            } else {
                ticketMapper.updateOperateDetail(detail);
            }
        }
    }

    private void validateStatusTransition(String ticketType, String currentStatus, String targetStatus) {
        if (currentStatus.equals(targetStatus)) {
            return;
        }
        if ("WORK".equals(ticketType)) {
            if (!("DRAFT".equals(currentStatus) && "PENDING".equals(targetStatus))
                && !("PENDING".equals(currentStatus) && "APPROVED".equals(targetStatus))
                && !("APPROVED".equals(currentStatus) && "PERMITTED".equals(targetStatus))
                && !("PERMITTED".equals(currentStatus) && "FINISHED".equals(targetStatus))
                && !("FINISHED".equals(currentStatus) && "ARCHIVED".equals(targetStatus))) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "工作票状态流转不合法");
            }
            return;
        }
        if (!("DRAFT".equals(currentStatus) && "PENDING".equals(targetStatus))
            && !("PENDING".equals(currentStatus) && "APPROVED".equals(targetStatus))
            && !("APPROVED".equals(currentStatus) && "EXECUTING".equals(targetStatus))
            && !("EXECUTING".equals(currentStatus) && "FINISHED".equals(targetStatus))
            && !("FINISHED".equals(currentStatus) && "ARCHIVED".equals(targetStatus))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "操作票状态流转不合法");
        }
    }

    private void createArchive(Ticket ticket) {
        Map<String, Object> snapshot = new LinkedHashMap<String, Object>();
        snapshot.put("ticket", ticket);
        snapshot.put("workDetail", ticketMapper.findWorkDetailByTicketId(ticket.getId()));
        snapshot.put("operateDetail", ticketMapper.findOperateDetailByTicketId(ticket.getId()));
        snapshot.put("flows", ticketMapper.findTicketFlows(ticket.getId()));
        ticketMapper.insertArchive(ticket.getId(), ticket.getTicketNo(), ticket.getTicketType(), writeJson(snapshot), SecurityUtils.getLoginUserIdOrNull(), LocalDateTime.now());
    }

    private void recordTicketFlow(Long ticketId, String action, String fromStatus, String toStatus, String opinion) {
        ticketMapper.insertTicketFlow(ticketId, action, fromStatus, toStatus, SecurityUtils.getLoginUserIdOrNull(), trimToNull(opinion));
    }

    private TicketTemplate requireTemplate(Long id) {
        TicketTemplate template = ticketMapper.findTemplateById(id);
        if (template == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return template;
    }

    private Ticket requireTicket(Long id) {
        Ticket ticket = ticketMapper.findTicketById(id);
        if (ticket == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
        return ticket;
    }

    private String resolveTicketNo(String ticketNo, Long id) {
        String normalized = trimToNull(ticketNo);
        String resolved = StringUtils.hasText(normalized) ? normalized : generateTicketNo();
        long count = id == null ? ticketMapper.countTicketByNo(resolved) : ticketMapper.countTicketByNoExcludeId(resolved, id);
        if (count > 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "ticketNo已存在");
        }
        return resolved;
    }

    private String normalizeTicketType(String ticketType, boolean required) {
        String normalized = trimToNull(ticketType);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "ticketType不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!TICKET_TYPES.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "ticketType只支持WORK、OPERATE");
        }
        return upper;
    }

    private String normalizeTicketStatus(String status, boolean required) {
        String normalized = trimToNull(status);
        if (!StringUtils.hasText(normalized)) {
            if (required) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "status不能为空");
            }
            return null;
        }
        String upper = normalized.toUpperCase();
        if (!TICKET_STATUS.contains(upper)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "票据状态不支持: " + upper);
        }
        return upper;
    }

    private void requireField(String value, String fieldName) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, fieldName + "不能为空");
        }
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

    private SysUser currentUser() {
        Long userId = SecurityUtils.getLoginUserIdOrNull();
        return userId == null ? null : userMapper.findById(userId);
    }

    private Map<String, Object> parseJsonToMap(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() { });
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "templateJson格式错误");
        }
    }

    private String validateJson(String json) {
        try {
            objectMapper.readTree(json);
            return json;
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "JSON格式错误");
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "JSON序列化失败");
        }
    }

    private void ensureKey(Map<String, Object> data, String key) {
        if (!data.containsKey(key)) {
            data.put(key, null);
        }
    }

    private String actionByStatus(String targetStatus) {
        if ("PENDING".equals(targetStatus)) {
            return "SUBMIT";
        }
        if ("APPROVED".equals(targetStatus)) {
            return "APPROVE";
        }
        if ("PERMITTED".equals(targetStatus)) {
            return "PERMIT";
        }
        if ("EXECUTING".equals(targetStatus)) {
            return "EXECUTE";
        }
        if ("FINISHED".equals(targetStatus)) {
            return "FINISH";
        }
        if ("ARCHIVED".equals(targetStatus)) {
            return "ARCHIVE";
        }
        return "CREATE";
    }

    private String generateTicketNo() {
        return "TK" + LocalDateTime.now().format(NO_FORMATTER);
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
}