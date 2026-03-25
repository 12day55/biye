package edu.nuc.powerimsback.mapper;

import edu.nuc.powerimsback.entity.Ticket;
import edu.nuc.powerimsback.entity.TicketOperateDetail;
import edu.nuc.powerimsback.entity.TicketTemplate;
import edu.nuc.powerimsback.entity.TicketWorkDetail;
import edu.nuc.powerimsback.vo.TicketArchivePageItemVO;
import edu.nuc.powerimsback.vo.TicketFlowItemVO;
import edu.nuc.powerimsback.vo.TicketPageItemVO;
import edu.nuc.powerimsback.vo.TicketTemplatePageItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface TicketMapper {

    List<TicketTemplatePageItemVO> findTemplatePage(@Param("templateName") String templateName,
                                                    @Param("ticketType") String ticketType,
                                                    @Param("offset") long offset,
                                                    @Param("size") long size);
    long countTemplates(@Param("templateName") String templateName,
                        @Param("ticketType") String ticketType);
    TicketTemplate findTemplateById(@Param("id") Long id);
    int insertTemplate(TicketTemplate template);
    int updateTemplate(TicketTemplate template);
    long countTicketByNo(@Param("ticketNo") String ticketNo);
    long countTicketByNoExcludeId(@Param("ticketNo") String ticketNo, @Param("id") Long id);
    Ticket findTicketById(@Param("id") Long id);
    int insertTicket(Ticket ticket);
    int updateTicket(Ticket ticket);
    TicketWorkDetail findWorkDetailByTicketId(@Param("ticketId") Long ticketId);
    int insertWorkDetail(TicketWorkDetail detail);
    int updateWorkDetail(TicketWorkDetail detail);
    TicketOperateDetail findOperateDetailByTicketId(@Param("ticketId") Long ticketId);
    int insertOperateDetail(TicketOperateDetail detail);
    int updateOperateDetail(TicketOperateDetail detail);
    List<TicketPageItemVO> findTicketPage(@Param("ticketNo") String ticketNo,
                                          @Param("ticketType") String ticketType,
                                          @Param("status") String status,
                                          @Param("offset") long offset,
                                          @Param("size") long size);
    long countTickets(@Param("ticketNo") String ticketNo,
                      @Param("ticketType") String ticketType,
                      @Param("status") String status);
    int insertTicketFlow(@Param("ticketId") Long ticketId,
                         @Param("action") String action,
                         @Param("fromStatus") String fromStatus,
                         @Param("toStatus") String toStatus,
                         @Param("operatorId") Long operatorId,
                         @Param("opinion") String opinion);
    List<TicketFlowItemVO> findTicketFlows(@Param("ticketId") Long ticketId);
    int insertArchive(@Param("ticketId") Long ticketId,
                      @Param("ticketNo") String ticketNo,
                      @Param("ticketType") String ticketType,
                      @Param("archiveSnapshot") String archiveSnapshot,
                      @Param("archiverId") Long archiverId,
                      @Param("archiveTime") LocalDateTime archiveTime);
    List<TicketArchivePageItemVO> findArchivePage(@Param("ticketNo") String ticketNo,
                                                  @Param("keyword") String keyword,
                                                  @Param("ticketType") String ticketType,
                                                  @Param("archiveStart") LocalDateTime archiveStart,
                                                  @Param("archiveEnd") LocalDateTime archiveEnd,
                                                  @Param("offset") long offset,
                                                  @Param("size") long size);
    long countArchives(@Param("ticketNo") String ticketNo,
                       @Param("keyword") String keyword,
                       @Param("ticketType") String ticketType,
                       @Param("archiveStart") LocalDateTime archiveStart,
                       @Param("archiveEnd") LocalDateTime archiveEnd);
}