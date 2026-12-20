package com.allstack.tracechain;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TraceChainApplication {
    public static void main(String[] args) {
        SpringApplication.run(TraceChainApplication.class, args);
    }

    @Bean
    CommandLineRunner seedTraceChain(LotRepository lotRepo, AuditEventRepository auditRepo) {
        return args -> {
            if (lotRepo.count() > 0) return;

            MaterialLot raw = new MaterialLot();
            raw.setLotCode("RAW-AL-100");
            raw.setMaterialName("Aerospace Aluminum Billet");
            raw.setStage("SUPPLIER_INTAKE");
            raw.setSupplierName("Nordic Alloys AB");
            raw.setCertificateRef("MTR-2026-881");
            raw.setCheckpointStatus("PASSED");
            lotRepo.save(raw);

            MaterialLot sub = new MaterialLot();
            sub.setLotCode("SUB-CNC-204");
            sub.setMaterialName("CNC Machined Housing");
            sub.setStage("PROCESSING");
            sub.setParentLotCode("RAW-AL-100");
            sub.setSupplierName("Internal Plant 2");
            sub.setCertificateRef("QC-INSP-412");
            sub.setCheckpointStatus("PASSED");
            lotRepo.save(sub);

            MaterialLot fg = new MaterialLot();
            fg.setLotCode("FG-VALVE-900");
            fg.setMaterialName("Precision Control Valve");
            fg.setStage("FINISHED_GOODS");
            fg.setParentLotCode("SUB-CNC-204");
            fg.setSupplierName("Final Assembly B");
            fg.setCertificateRef("COC-900-2026");
            fg.setCheckpointStatus("RELEASED");
            lotRepo.save(fg);

            AuditEvent ev = new AuditEvent();
            ev.setLotCode("FG-VALVE-900");
            ev.setEventType("GENEALOGY_LINKED");
            ev.setActor("mes-sync");
            ev.setPayloadSummary("Linked RAW-AL-100 -> SUB-CNC-204 -> FG-VALVE-900");
            auditRepo.save(ev);
        };
    }
}
