package com.coffeejjang.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coffeejjang.domain.Machine;
import com.coffeejjang.domain.RentalInquiry;
import com.coffeejjang.dto.RentalRequest;
import com.coffeejjang.dto.RentalResponse;
import com.coffeejjang.exception.NotFoundException;
import com.coffeejjang.repository.MachineRepository;
import com.coffeejjang.repository.RentalInquiryRepository;

@Service
@Transactional(readOnly = true)
public class RentalService {

    private final RentalInquiryRepository rentalRepository;
    private final MachineRepository machineRepository;

    public RentalService(RentalInquiryRepository rentalRepository, MachineRepository machineRepository) {
        this.rentalRepository = rentalRepository;
        this.machineRepository = machineRepository;
    }

    @Transactional
    public RentalResponse create(RentalRequest req) {
        Machine machine = machineRepository.findById(req.machineId())
                .orElseThrow(() -> new NotFoundException("머신이 없습니다"));
        RentalInquiry saved = rentalRepository.save(new RentalInquiry(machine, req.company(), req.phone(),
                req.region(), req.cups(), req.message()));
        return RentalResponse.from(saved);
    }

    public List<RentalResponse> list() {
        return rentalRepository.findAll(Sort.by(Sort.Direction.DESC, "id")).stream()
                .map(RentalResponse::from).toList();
    }
}
