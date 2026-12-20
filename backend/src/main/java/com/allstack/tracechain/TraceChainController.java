package com.allstack.tracechain;

import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.*;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api")
public class TraceChainController {
    private final LotRepository lotRepo;
    private final AuditEventRepository auditRepo;

    public TraceChainController(LotRepository lotRepo, AuditEventRepository auditRepo) {
        this.lotRepo = lotRepo;
        this.auditRepo = auditRepo;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status", "ok",
            "service", "tracechain-api",
            "lots", lotRepo.count()
        );
    }

    @GetMapping("/trace/overview")
    public Map<String, Object> overview() {
        List<MaterialLot> lots = lotRepo.findAll();
        long recalled = lots.stream().filter(l -> "RECALLED".equals(l.getStage())).count();
        long finished = lots.stream().filter(l -> "FINISHED_GOODS".equals(l.getStage())).count();
        return Map.of(
            "metrics", Map.of(
                "total_lots", lots.size(),
                "finished_goods", finished,
                "recalled_lots", recalled,
                "audit_events", auditRepo.count()
            ),
            "lots", lots,
            "audit_events", auditRepo.findTop30ByOrderByCreatedAtDesc()
        );
    }

    @PostMapping("/trace/lots")
    public MaterialLot createLot(@RequestBody Map<String, String> body) {
        MaterialLot lot = new MaterialLot();
        lot.setLotCode(body.getOrDefault("lot_code", "LOT-" + System.currentTimeMillis()));
        lot.setMaterialName(body.getOrDefault("material_name", "Alloy Component"));
        lot.setStage(body.getOrDefault("stage", "SUPPLIER_INTAKE"));
        lot.setParentLotCode(body.get("parent_lot_code"));
        lot.setSupplierName(body.getOrDefault("supplier_name", "Apex Metals"));
        lot.setCertificateRef(body.getOrDefault("certificate_ref", "CERT-ISO-9001"));
        lot.setCheckpointStatus(body.getOrDefault("checkpoint_status", "PASSED"));
        lot.setUpdatedAt(Instant.now());
        MaterialLot saved = lotRepo.save(lot);

        AuditEvent ev = new AuditEvent();
        ev.setLotCode(saved.getLotCode());
        ev.setEventType("LOT_REGISTERED");
        ev.setActor("quality-engineer");
        ev.setPayloadSummary("Registered " + saved.getMaterialName() + " at stage " + saved.getStage());
        auditRepo.save(ev);
        return saved;
    }

    @PostMapping("/trace/recall/{lotCode}")
    public Map<String, Object> simulateRecall(@PathVariable String lotCode) {
        List<String> impacted = new ArrayList<>();
        Queue<String> queue = new LinkedList<>();
        queue.add(lotCode);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            lotRepo.findByLotCode(current).ifPresent(lot -> {
                lot.setStage("RECALLED");
                lot.setCheckpointStatus("RECALL_HOLD");
                lot.setUpdatedAt(Instant.now());
                lotRepo.save(lot);
                impacted.add(lot.getLotCode());
            });
            for (MaterialLot child : lotRepo.findByParentLotCode(current)) {
                if (!impacted.contains(child.getLotCode())) {
                    queue.add(child.getLotCode());
                }
            }
        }

        AuditEvent ev = new AuditEvent();
        ev.setLotCode(lotCode);
        ev.setEventType("RECALL_EXECUTED");
        ev.setActor("qa-director");
        ev.setPayloadSummary("Impacted genealogy chain: " + String.join(", ", impacted));
        auditRepo.save(ev);

        return Map.of("root_lot", lotCode, "impacted_lots", impacted);
    }

    @GetMapping("/trace/lookup/{lotCode}")
    public Map<String, Object> lookup(@PathVariable String lotCode) {
        Optional<MaterialLot> lotOpt = lotRepo.findByLotCode(lotCode);
        if (lotOpt.isEmpty()) {
            return Map.of("found", false, "lot_code", lotCode);
        }
        MaterialLot lot = lotOpt.get();
        List<MaterialLot> children = lotRepo.findByParentLotCode(lotCode);
        return Map.of("found", true, "lot", lot, "downstream_lots", children);
    }
}
