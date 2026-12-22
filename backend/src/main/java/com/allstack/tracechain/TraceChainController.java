package com.allstack.tracechain;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;

@RestController
@CrossOrigin(origins = {"http://localhost:13306", "http://127.0.0.1:13306"})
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
        return Map.of("status", "ok", "service", "tracechain-api", "lots", lotRepo.count());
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
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public MaterialLot createLot(@RequestBody Map<String, String> body) {
        String lotCode = Optional.ofNullable(body.get("lot_code")).map(String::trim).orElse("");
        String materialName = Optional.ofNullable(body.get("material_name")).map(String::trim).orElse("");
        if (lotCode.isEmpty() || materialName.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "lot_code and material_name are required");
        }
        if (lotRepo.findByLotCode(lotCode).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Lot " + lotCode + " already exists");
        }
        String parentLotCode = Optional.ofNullable(body.get("parent_lot_code")).map(String::trim).filter(s -> !s.isEmpty()).orElse(null);
        if (lotCode.equals(parentLotCode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Lot cannot reference itself as parent");
        }

        MaterialLot lot = new MaterialLot();
        lot.setLotCode(lotCode);
        lot.setMaterialName(materialName);
        lot.setStage(Optional.ofNullable(body.get("stage")).filter(s -> !s.isBlank()).orElse("SUPPLIER_INTAKE"));
        lot.setParentLotCode(parentLotCode);
        lot.setSupplierName(Optional.ofNullable(body.get("supplier_name")).filter(s -> !s.isBlank()).orElse("Apex Metals"));
        lot.setCertificateRef(Optional.ofNullable(body.get("certificate_ref")).filter(s -> !s.isBlank()).orElse("CERT-ISO-9001"));
        lot.setCheckpointStatus(Optional.ofNullable(body.get("checkpoint_status")).filter(s -> !s.isBlank()).orElse("PASSED"));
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
    @Transactional
    public Map<String, Object> simulateRecall(@PathVariable String lotCode) {
        if (lotRepo.findByLotCode(lotCode).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Lot " + lotCode + " not found");
        }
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
        String summary = "Impacted genealogy chain: " + String.join(", ", impacted);
        ev.setPayloadSummary(summary.length() > 1950 ? summary.substring(0, 1950) : summary);
        auditRepo.save(ev);

        return Map.of("root_lot", lotCode, "impacted_lots", impacted);
    }

    @GetMapping("/trace/lookup/{lotCode}")
    public Map<String, Object> lookup(@PathVariable String lotCode) {
        MaterialLot lot = lotRepo.findByLotCode(lotCode)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lot " + lotCode + " not found"));
        List<MaterialLot> children = lotRepo.findByParentLotCode(lotCode);
        return Map.of("found", true, "lot", lot, "downstream_lots", children);
    }
}
