package com.coffeejjang.inquiry;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coffeejjang.global.exception.NotFoundException;
import com.coffeejjang.inquiry.dto.InquiryRequest;
import com.coffeejjang.inquiry.dto.InquiryResponse;
import com.coffeejjang.machine.Machine;
import com.coffeejjang.machine.MachineRepository;
import com.coffeejjang.product.Product;
import com.coffeejjang.product.ProductRepository;

@Service
@Transactional(readOnly = true)
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final MachineRepository machineRepository;
    private final ProductRepository productRepository;

    public InquiryService(InquiryRepository inquiryRepository, MachineRepository machineRepository,
                          ProductRepository productRepository) {
        this.inquiryRepository = inquiryRepository;
        this.machineRepository = machineRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public InquiryResponse create(InquiryRequest req) {
        Machine machine = req.machineId() == null ? null : machineRepository.findById(req.machineId())
                .orElseThrow(() -> new NotFoundException("머신이 없습니다"));
        Product product = req.productId() == null ? null : productRepository.findById(req.productId())
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));

        // TODO: 로그인 기능 추가 후 회원이면 member 연결
        Inquiry inquiry = new Inquiry(req.type(), null, machine, product, req.name(), req.phone(), req.email(),
                req.company(), req.region(), req.dailyCups(), req.content(), req.privacyAgreed());
        return InquiryResponse.from(inquiryRepository.save(inquiry));
    }
}
