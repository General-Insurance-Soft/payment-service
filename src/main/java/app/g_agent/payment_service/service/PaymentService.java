package app.g_agent.payment_service.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;

import app.g_agent.payment_service.dto.ContactAddressWrapper;
import app.g_agent.payment_service.dto.ContactDto;
import app.g_agent.payment_service.dto.PaymentDto;
import app.g_agent.payment_service.dto.UserDto;
import app.g_agent.payment_service.model.Payment;
import app.g_agent.payment_service.repository.PaymentRepository;
import app.g_agent.payment_service.repository.PaymentSpecification;
import app.g_agent.payment_service.system.DuplicatePaymentException;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ContactsDataClient contactsDataClient;

    @Autowired
    private UsersDataClient usersDataClient;

    @Autowired
    private JwtService jwtService;

    public PaymentDto getPaymentById(HttpServletRequest request, Long id) throws Exception {
        Long orgId = Long.parseLong(jwtService.getTokenValue(jwtService.getJWT(request), "organization-id").toString());

        Optional<Payment> paymentOpt = paymentRepository.findByIdAndCompanyId(id, orgId);

        if (paymentOpt.isPresent()) {
            Payment payment = paymentOpt.get();
            PaymentDto paymentDto = new PaymentDto();
            paymentDto.setId(payment.getId());
            paymentDto.setCompanyId(payment.getCompanyId());
            paymentDto.setContactId(payment.getContactId());
            paymentDto.setPolicyId(payment.getPolicyId());
            paymentDto.setUpdatedBy(payment.getUpdatedBy());
            paymentDto.setCreatedAt(payment.getCreatedAt());
            paymentDto.setUpdatedAt(payment.getUpdatedAt());
            paymentDto.setReferenceNumber(payment.getReferenceNumber());
            paymentDto.setPaymentDate(payment.getPaymentDate());
            paymentDto.setAmount(payment.getAmount());
            paymentDto.setSmsSent(payment.getSmsSent());

            return paymentDto;
        } else {
            throw new Exception("The payment does not exist");
        }

    }

    @Transactional
    public void createPayment(HttpServletRequest request, PaymentDto paymentDto) throws Exception {

        Long userId = Long.parseLong(jwtService.getTokenValue(jwtService.getJWT(request), "user-id").toString());
        Long orgId = Long.parseLong(jwtService.getTokenValue(jwtService.getJWT(request), "organization-id").toString());

        Payment payment = new Payment();
        payment.setCompanyId(orgId);
        payment.setContactId(paymentDto.getContactId());
        payment.setPolicyId(paymentDto.getPolicyId());
        payment.setReferenceNumber(paymentDto.getReferenceNumber());
        payment.setPaymentMode(paymentDto.getPaymentMode());
        payment.setAmount(paymentDto.getAmount());
        payment.setPaymentDate(paymentDto.getPaymentDate());
        payment.setSmsSent(paymentDto.getSmsSent());
        payment.setCreatedAt(paymentDto.getCreatedAt());
        payment.setUpdatedAt(paymentDto.getUpdatedAt());
        payment.setUpdatedBy(userId);

        try {
            paymentRepository.save(payment);
            // paymentRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
                logger.info("Payment error ==========> id: " + ex.getMessage());

                throw new DuplicatePaymentException("This payment already exists.");
            }
            throw ex; // Rethrow if not related to constraint violation
        }
    }

    @Transactional
    public void updatePayment(HttpServletRequest request, PaymentDto paymentDto, Long id)
            throws Exception {

        Long userId = Long.parseLong(jwtService.getTokenValue(jwtService.getJWT(request), "user-id").toString());
        Long orgId = Long.parseLong(jwtService.getTokenValue(jwtService.getJWT(request), "organization-id").toString());

        Optional<Payment> paymentOpt = paymentRepository.findByIdAndCompanyId(id, orgId);

        if (paymentOpt.isEmpty()) {
            throw new Exception("The payment cannot be found");
        }

        Payment payment = paymentOpt.get();

        payment.setPaymentMode(paymentDto.getPaymentMode());
        payment.setPolicyId(paymentDto.getPolicyId());
        payment.setAmount(paymentDto.getAmount());
        payment.setPaymentDate(paymentDto.getPaymentDate());
        payment.setSmsSent(paymentDto.getSmsSent());
        payment.setUpdatedBy(userId);

        try {
            paymentRepository.save(payment);
        } catch (Exception ex) {
            if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
                logger.info("Payment error ==========> id: " + ex.getMessage());
                throw new Exception(ex.getMessage());
            }
        }
    }

    @Transactional
    public void deletePayment(HttpServletRequest request, Long id) throws Exception {

        Long orgId = Long.parseLong(jwtService.getTokenValue(jwtService.getJWT(request), "organization-id").toString());
        Optional<Payment> paymentOpt = paymentRepository.findByIdAndCompanyId(id, orgId);
        if (paymentOpt.isPresent()) {
            paymentRepository.delete(paymentOpt.get());
        } else {
            throw new Exception("Payment not found");
        }

    }

    public Map<String, Object> getPayments(HttpServletRequest request, MultiValueMap<String, String> headers, int page,
            int size) throws Exception {
        Long orgId = Long.parseLong(jwtService.getTokenValue(jwtService.getJWT(request), "organization-id").toString());
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Payment> paymentPage = paymentRepository.findByCompanyId(orgId, pageable);
        Set<Long> contacts = new HashSet<Long>();
        Set<Long> updatedByUsers = new HashSet<Long>();
        Set<Long> claimIds = new HashSet<>();
        List<PaymentDto> dtoList = new ArrayList<>();

        for (Payment payment : paymentPage.getContent()) {
            PaymentDto paymentDto = new PaymentDto();

            paymentDto.setId(payment.getId());
            paymentDto.setReferenceNumber(payment.getReferenceNumber());
            paymentDto.setPaymentMode(payment.getPaymentMode());
            paymentDto.setCompanyId(payment.getCompanyId());
            paymentDto.setContactId(payment.getContactId());
            paymentDto.setPolicyId(payment.getPolicyId());
            paymentDto.setUpdatedBy(payment.getUpdatedBy());
            paymentDto.setAmount(payment.getAmount());
            paymentDto.setPaymentDate(payment.getPaymentDate());
            paymentDto.setSmsSent(payment.getSmsSent());
            paymentDto.setCreatedAt(payment.getCreatedAt());
            paymentDto.setUpdatedAt(payment.getUpdatedAt());

            contacts.add(payment.getContactId());
            updatedByUsers.add(payment.getUpdatedBy());

            dtoList.add(paymentDto);
        }

        Page<PaymentDto> payments = new PageImpl<>(dtoList, paymentPage.getPageable(),
                paymentPage.getTotalElements());

        ContactAddressWrapper contactsData = getAdministrativeAreasData(contacts, headers);
        List<UserDto> updatedByUsersData = getUpdatedByData(updatedByUsers, headers);

        Map<String, Object> response = new HashMap<>();

        response.put("totalElements", payments.getTotalElements());
        response.put("totalPages", payments.getTotalPages());
        response.put("currentPage", payments.getNumber());

        response.put("payments", payments.getContent());
        response.put("contact", contactsData.contacts);
        response.put("updatedBy", updatedByUsersData);
        response.put("administrative_areas", contactsData.localityMapper);

        return response;
    }

    public Map<String, BigDecimal> getDashboardMetrics(HttpServletRequest request, LocalDate from, LocalDate to)
            throws Exception {
        Long orgId = Long.parseLong(jwtService.getTokenValue(
                jwtService.getJWT(request), "organization-id").toString());
        BigDecimal totalPaid;
        if (from != null && to != null) {
            totalPaid = paymentRepository.sumAmountsByCompanyIdAndPaymentDateRange(orgId, from, to);
        } else if (from != null) {
            totalPaid = paymentRepository.sumAmountsByCompanyIdAndPaymentDateAfter(orgId, from);
        } else if (to != null) {
            totalPaid = paymentRepository.sumAmountsByCompanyIdAndPaymentDateBefore(orgId, to);
        } else {
            totalPaid = paymentRepository.sumAmountsByCompanyId(orgId);
        }
        return Map.of("totalPaid", totalPaid == null ? BigDecimal.ZERO : totalPaid);
    }

    public List<PaymentDto> searchPayments(HttpServletRequest request,
            MultiValueMap<String, String> headers, String keyword) throws Exception {

        int orgId = (int) jwtService.getTokenValue(jwtService.getJWT(request), "organization-id");
        logger.info("The org id ==============> " + orgId);
        List<Payment> payments = paymentRepository.findAll(PaymentSpecification.matchesKeyword(keyword, orgId));

        if (payments.size() != 0) {
            return payments.stream().map(
                    payment -> {
                        PaymentDto paymentDto = new PaymentDto();

                        paymentDto.setId(payment.getId());
                        paymentDto.setContactId(payment.getContactId());
                        paymentDto.setPolicyId(payment.getPolicyId());
                        paymentDto.setReferenceNumber(payment.getReferenceNumber());
                        paymentDto.setPaymentMode(payment.getPaymentMode());
                        paymentDto.setAmount(payment.getAmount());
                        paymentDto.setPaymentDate(payment.getPaymentDate());
                        paymentDto.setSmsSent(payment.getSmsSent());
                        paymentDto.setCreatedAt(payment.getCreatedAt());
                        paymentDto.setUpdatedAt(payment.getUpdatedAt());

                        return paymentDto;
                    }).collect(Collectors.toList());
        } else {
            headers.add("Content-Type", "application/json");

            Map<String, String> flattenedHeaders = new HashMap<>();
            headers.forEach((key, values) -> {
                flattenedHeaders.put(key, String.join(",", values));
            });

            try {

                List<ContactDto> results = contactsDataClient.getContactsByKeyword(keyword, flattenedHeaders);

                List<Long> contactIds = results.stream()
                        .map(ContactDto::getId)
                        .collect(Collectors.toList());
                logger.info("Got contactIds of size ==============> " + contactIds.size());
                // find proposal by contact ids
                List<PaymentDto> paymentResults = paymentRepository
                        .findByContactIdInAndCompanyId(contactIds, orgId)
                        .stream()
                        .map(payment -> {
                            PaymentDto paymentDto = new PaymentDto();

                            paymentDto.setId(payment.getId());
                            paymentDto.setContactId(payment.getContactId());
                            paymentDto.setPolicyId(payment.getPolicyId());
                            paymentDto.setReferenceNumber(payment.getReferenceNumber());
                            paymentDto.setPaymentMode(payment.getPaymentMode());
                            paymentDto.setAmount(payment.getAmount());
                            paymentDto.setPaymentDate(payment.getPaymentDate());
                            paymentDto.setSmsSent(payment.getSmsSent());
                            paymentDto.setCreatedAt(payment.getCreatedAt());
                            paymentDto.setUpdatedAt(payment.getUpdatedAt());

                            return paymentDto;
                        }).collect(Collectors.toList());

                return paymentResults;

            } catch (Exception e) {
                logger.error("Error occurred while fetching users: {}",
                        e.getMessage());
                List<PaymentDto> results = new ArrayList<>();
                return results;
            }
        }

    }

    private ContactAddressWrapper getAdministrativeAreasData(Set<Long> ids,
            MultiValueMap<String, String> headers) {
        logger.info("Number of admin area IDs============>: {}", ids.size());

        headers.add("Content-Type", "application/json");

        Map<String, String> flattenedHeaders = new HashMap<>();
        headers.forEach((key, values) -> {
            flattenedHeaders.put(key, String.join(",", values));
        });

        try {
            String contactIds = this.getStringFromList(ids);

            logger.info("Request body as a string ============>: {}", ids);

            ContactAddressWrapper results = contactsDataClient.getContactsByIds(contactIds, flattenedHeaders);

            return results;

        } catch (Exception e) {
            logger.error("Error occurred while fetching administrative areas: {}",
                    e.getMessage());
            ContactAddressWrapper results = new ContactAddressWrapper();
            return results;
        }

    }

    private List<UserDto> getUpdatedByData(Set<Long> ids,
            MultiValueMap<String, String> headers) {
        logger.info("Get update by IDs, size is============>: {}", ids.size());

        headers.add("Content-Type", "application/json");

        Map<String, String> flattenedHeaders = new HashMap<>();
        headers.forEach((key, values) -> {
            flattenedHeaders.put(key, String.join(",", values));
        });

        try {
            String stringIds = this.getStringFromList(ids);

            logger.info("Request body as a string ============>: {}", stringIds);

            List<UserDto> results = usersDataClient.getUsersByIds(stringIds, flattenedHeaders);

            return results;

        } catch (Exception e) {
            logger.error("Error occurred while fetching users: {}",
                    e.getMessage());
            List<UserDto> results = new ArrayList<>();
            return results;
        }

    }

    private String getStringFromList(Set<Long> ids) {
        return ids.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));
    }
}
