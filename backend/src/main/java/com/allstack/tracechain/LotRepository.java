package com.allstack.tracechain;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface LotRepository extends JpaRepository<MaterialLot, Long> {
    Optional<MaterialLot> findByLotCode(String lotCode);
    List<MaterialLot> findByParentLotCode(String parentLotCode);
}
