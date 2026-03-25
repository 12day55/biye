package edu.nuc.powerimsback.vo;

import java.time.LocalDateTime;

public class TicketArchivePageItemVO {

    private Long id;
    private Long ticketId;
    private String ticketNo;
    private String ticketType;
    private LocalDateTime archiveTime;
    private String archiverName;
    private String archiveSnapshot;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTicketId() { return ticketId; }
    public void setTicketId(Long ticketId) { this.ticketId = ticketId; }
    public String getTicketNo() { return ticketNo; }
    public void setTicketNo(String ticketNo) { this.ticketNo = ticketNo; }
    public String getTicketType() { return ticketType; }
    public void setTicketType(String ticketType) { this.ticketType = ticketType; }
    public LocalDateTime getArchiveTime() { return archiveTime; }
    public void setArchiveTime(LocalDateTime archiveTime) { this.archiveTime = archiveTime; }
    public String getArchiverName() { return archiverName; }
    public void setArchiverName(String archiverName) { this.archiverName = archiverName; }
    public String getArchiveSnapshot() { return archiveSnapshot; }
    public void setArchiveSnapshot(String archiveSnapshot) { this.archiveSnapshot = archiveSnapshot; }
}