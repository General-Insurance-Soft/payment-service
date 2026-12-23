package app.g_agent.payment_service.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import app.g_agent.payment_service.model.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long>, JpaSpecificationExecutor<Payment>{
    Optional<Payment> findByIdAndCompanyId(Long id, Long companyId);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.companyId = :companyId "
            + "AND p.paymentDate >= :from AND p.paymentDate <= :to")
    BigDecimal sumAmountsByCompanyIdAndPaymentDateRange(
            @Param("companyId") Long companyId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.companyId = :companyId "
            + "AND p.paymentDate >= :from")
    BigDecimal sumAmountsByCompanyIdAndPaymentDateAfter(
            @Param("companyId") Long companyId,
            @Param("from") LocalDate from);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.companyId = :companyId "
            + "AND p.paymentDate <= :to")
    BigDecimal sumAmountsByCompanyIdAndPaymentDateBefore(
            @Param("companyId") Long companyId,
            @Param("to") LocalDate to);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.companyId = :companyId")
    BigDecimal sumAmountsByCompanyId(@Param("companyId") Long companyId);

    // Get all payments for a specific company with paging
    Page<Payment> findByCompanyId(Long companyId, Pageable pageable);

    // Get all payments for a specific contact with paging
    Page<Payment> findByContactId(Long contactId, Pageable pageable);

    // Get payments filtered by payment mode with paging
    Page<Payment> findByPaymentMode(String paymentMode, Pageable pageable);

    // Get payments filtered by SMS sent status with paging
    Page<Payment> findBySmsSent(boolean smsSent, Pageable pageable);

    // Combine filters: company + contact + payment mode with paging
    Page<Payment> findByCompanyIdAndContactIdAndPaymentMode(
            Long companyId,
            Long contactId,
            String paymentMode,
            Pageable pageable
    );

    @Query("SELECT p FROM Payment p WHERE p.contactId IN :contactIds AND p.companyId = :companyId")
    List<Payment> findByContactIdInAndCompanyId(@Param("contactIds") List<Long> contactIds,
            @Param("companyId") int companyId);
}
