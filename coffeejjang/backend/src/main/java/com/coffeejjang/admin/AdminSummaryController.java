package com.coffeejjang.admin;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.coffeejjang.inquiry.InquiryRepository;
import com.coffeejjang.inquiry.InquiryStatus;
import com.coffeejjang.inquiry.dto.AdminInquiryListItem;
import com.coffeejjang.machine.MachineRepository;
import com.coffeejjang.product.ProductRepository;

/** 관리자 홈: 한눈에 보는 숫자 + 최근 문의 */
@RestController
public class AdminSummaryController {

    public record Summary(long waitingInquiries, long inProgressInquiries, long todayInquiries,
                          long visibleProducts, long hiddenProducts, long visibleMachines, long hiddenMachines,
                          List<AdminInquiryListItem> recentInquiries) {}

    private final InquiryRepository inquiryRepository;
    private final ProductRepository productRepository;
    private final MachineRepository machineRepository;

    public AdminSummaryController(InquiryRepository inquiryRepository, ProductRepository productRepository,
                                  MachineRepository machineRepository) {
        this.inquiryRepository = inquiryRepository;
        this.productRepository = productRepository;
        this.machineRepository = machineRepository;
    }

    @GetMapping("/api/admin/summary")
    @Transactional(readOnly = true)
    public Summary summary() {
        return new Summary(
                inquiryRepository.countByStatus(InquiryStatus.RECEIVED),
                inquiryRepository.countByStatus(InquiryStatus.IN_PROGRESS),
                inquiryRepository.countByCreatedAtGreaterThanEqual(LocalDate.now().atStartOfDay()),
                productRepository.countByVisible(true),
                productRepository.countByVisible(false),
                machineRepository.countByVisible(true),
                machineRepository.countByVisible(false),
                inquiryRepository.findAllByOrderByIdDesc(PageRequest.of(0, 5))
                        .map(AdminInquiryListItem::from).getContent());
    }
}
