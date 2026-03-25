package edu.nuc.powerimsback.controller;

import edu.nuc.powerimsback.common.ApiResponse;
import edu.nuc.powerimsback.common.PageResponse;
import edu.nuc.powerimsback.dto.TicketSaveRequest;
import edu.nuc.powerimsback.dto.TicketStatusUpdateRequest;
import edu.nuc.powerimsback.dto.TicketTemplateSaveRequest;
import edu.nuc.powerimsback.service.TicketService;
import edu.nuc.powerimsback.support.annotation.AuditLog;
import edu.nuc.powerimsback.vo.TicketArchivePageItemVO;
import edu.nuc.powerimsback.vo.TicketFlowItemVO;
import edu.nuc.powerimsback.vo.TicketPageItemVO;
import edu.nuc.powerimsback.vo.TicketTemplatePageItemVO;
import io.swagger.v3.oas.annotations.Operation;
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
import java.util.Map;

@RestController
@RequestMapping("/api/ticket")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/templates")
    @Operation(summary = "模板分页")
    public ApiResponse<PageResponse<TicketTemplatePageItemVO>> templates(@RequestParam(defaultValue = "1") long current,
                                                                         @RequestParam(defaultValue = "20") long size,
                                                                         @RequestParam(required = false) String templateName,
                                                                         @RequestParam(required = false) String ticketType) {
        return ApiResponse.success(ticketService.getTemplatePage(current, size, templateName, ticketType));
    }

    @PostMapping("/templates")
    @AuditLog(module = "两票管理", businessType = "CREATE_TICKET_TEMPLATE")
    public ApiResponse<Long> createTemplate(@Valid @RequestBody TicketTemplateSaveRequest request) {
        return ApiResponse.success(ticketService.createTemplate(request));
    }

    @PutMapping("/templates/{id}")
    @AuditLog(module = "两票管理", businessType = "UPDATE_TICKET_TEMPLATE")
    public ApiResponse<Boolean> updateTemplate(@PathVariable Long id, @Valid @RequestBody TicketTemplateSaveRequest request) {
        return ApiResponse.success(ticketService.updateTemplate(id, request));
    }

    @GetMapping("/templates/{id}/apply")
    @Operation(summary = "套用模板")
    public ApiResponse<Map<String, Object>> applyTemplate(@PathVariable Long id) {
        return ApiResponse.success(ticketService.applyTemplate(id));
    }

    @GetMapping("/tickets")
    @Operation(summary = "票据分页")
    public ApiResponse<PageResponse<TicketPageItemVO>> tickets(@RequestParam(defaultValue = "1") long current,
                                                               @RequestParam(defaultValue = "20") long size,
                                                               @RequestParam(required = false) String ticketNo,
                                                               @RequestParam(required = false) String ticketType,
                                                               @RequestParam(required = false) String status) {
        return ApiResponse.success(ticketService.getTicketPage(current, size, ticketNo, ticketType, status));
    }

    @PostMapping("/tickets")
    @AuditLog(module = "两票管理", businessType = "CREATE_TICKET")
    public ApiResponse<Long> createTicket(@Valid @RequestBody TicketSaveRequest request) {
        return ApiResponse.success(ticketService.createTicket(request));
    }

    @PutMapping("/tickets/{id}")
    @AuditLog(module = "两票管理", businessType = "UPDATE_TICKET")
    public ApiResponse<Boolean> updateTicket(@PathVariable Long id, @Valid @RequestBody TicketSaveRequest request) {
        return ApiResponse.success(ticketService.updateTicket(id, request));
    }

    @PatchMapping("/tickets/{id}/status")
    @AuditLog(module = "两票管理", businessType = "UPDATE_TICKET_STATUS")
    public ApiResponse<Boolean> updateTicketStatus(@PathVariable Long id, @Valid @RequestBody TicketStatusUpdateRequest request) {
        return ApiResponse.success(ticketService.updateTicketStatus(id, request));
    }

    @GetMapping("/tickets/{id}/flows")
    @Operation(summary = "票据流转记录")
    public ApiResponse<List<TicketFlowItemVO>> ticketFlows(@PathVariable Long id) {
        return ApiResponse.success(ticketService.getTicketFlows(id));
    }

    @GetMapping("/archives")
    @Operation(summary = "归档分页")
    public ApiResponse<PageResponse<TicketArchivePageItemVO>> archives(@RequestParam(defaultValue = "1") long current,
                                                                       @RequestParam(defaultValue = "20") long size,
                                                                       @RequestParam(required = false) String ticketNo,
                                                                       @RequestParam(required = false) String keyword,
                                                                       @RequestParam(required = false) String ticketType,
                                                                       @RequestParam(required = false) List<String> archiveDateRange) {
        return ApiResponse.success(ticketService.getArchivePage(current, size, ticketNo, keyword, ticketType, archiveDateRange));
    }
}