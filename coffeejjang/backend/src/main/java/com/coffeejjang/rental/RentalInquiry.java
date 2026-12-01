package com.coffeejjang.rental;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import com.coffeejjang.machine.Machine;

/** 임대 상담 신청 */
@Entity
public class RentalInquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Machine machine;

    @Column(nullable = false)
    private String company;

    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private String region;

    private String cups;

    @Column(length = 1000)
    private String message;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected RentalInquiry() {}

    public RentalInquiry(Machine machine, String company, String phone, String region, String cups, String message) {
        this.machine = machine;
        this.company = company;
        this.phone = phone;
        this.region = region;
        this.cups = cups;
        this.message = message;
    }

    public Long getId() { return id; }
    public Machine getMachine() { return machine; }
    public String getCompany() { return company; }
    public String getPhone() { return phone; }
    public String getRegion() { return region; }
    public String getCups() { return cups; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
