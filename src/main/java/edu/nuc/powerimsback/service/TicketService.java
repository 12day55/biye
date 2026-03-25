package edu.nuc.powerimsback.service;

import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.TicketSaveRequest;
import edu.nuc.powerimsback.dto.TicketStatusUpdateRequest;
import edu.nuc.powerimsback.dto.TicketTemplateSaveRequest;
import edu.nuc.powerimsback.vo.TicketArchivePageItemVO;
import edu.nuc.powerimsback.vo.TicketFlowItemVO;
import edu.nuc.powerimsback.vo.TicketPageItemVO;
import edu.nuc.powerimsback.vo.TicketTemplatePageItemVO;

import java.util.List;
import java.util.Map;

public interface TicketService {

    PageResponse<TicketTemplatePageItemVO> getTemplatePage(long current, long size, String templateName, String ticketType);
    Long createTemplate(TicketTemplateSaveRequest request);
    boolean updateTemplate(Long id, TicketTemplateSaveRequest request);
    Map<String, Object> applyTemplate(Long id);
    PageResponse<TicketPageItemVO> getTicketPage(long current, long size, String ticketNo, String ticketType, String status);
    Long createTicket(TicketSaveRequest request);
    boolean updateTicket(Long id, TicketSaveRequest request);
    boolean updateTicketStatus(Long id, TicketStatusUpdateRequest request);
    List<TicketFlowItemVO> getTicketFlows(Long id);
    PageResponse<TicketArchivePageItemVO> getArchivePage(long current, long size, String ticketNo, String keyword, String ticketType, List<String> archiveDateRange);
}