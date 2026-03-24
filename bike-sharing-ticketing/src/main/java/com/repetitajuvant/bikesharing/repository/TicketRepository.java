package com.repetitajuvant.bikesharing.repository;

import com.repetitajuvant.bikesharing.model.Ticket;
import com.repetitajuvant.bikesharing.model.TicketStatus;
import com.repetitajuvant.bikesharing.model.IssueType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByStatus(TicketStatus status);
    
    List<Ticket> findByBikeId(Long bikeId);
    
    List<Ticket> findByAssignedTechnicianId(Long technicianId);
    
    @Query("SELECT t FROM Ticket t WHERE t.assignedTechnician.id = :technicianId " +
           "AND DATE(t.assignedAt) = DATE(:date) " +
           "AND t.status IN ('ASSIGNED', 'IN_PROGRESS')")
    List<Ticket> findTodayActiveTicketsByTechnician(
        @Param("technicianId") Long technicianId, 
        @Param("date") LocalDateTime date
    );
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.assignedTechnician.id = :technicianId " +
           "AND DATE(t.assignedAt) = DATE(:date) " +
           "AND t.status IN ('ASSIGNED', 'IN_PROGRESS')")
    long countTodayActiveTicketsByTechnician(
        @Param("technicianId") Long technicianId, 
        @Param("date") LocalDateTime date
    );
    
    @Query("SELECT t FROM Ticket t WHERE t.reportedAt BETWEEN :startDate AND :endDate")
    List<Ticket> findByReportedAtBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT t FROM Ticket t WHERE t.status = 'OPEN' ORDER BY t.priority DESC, t.reportedAt ASC")
    List<Ticket> findOpenTicketsOrderedByPriority();
    
    long countByStatus(TicketStatus status);
    
    long countByIssueType(IssueType issueType);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.completedAt BETWEEN :startDate AND :endDate")
    long countCompletedBetween(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate
    );
}
