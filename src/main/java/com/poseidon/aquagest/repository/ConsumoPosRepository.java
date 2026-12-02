package com.poseidon.aquagest.repository;

import com.poseidon.aquagest.model.ConsumoPos;
import com.poseidon.aquagest.model.Manilla;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.math.BigDecimal;
import java.util.List;

public interface ConsumoPosRepository extends JpaRepository<ConsumoPos, Long> {
    List<ConsumoPos> findByManillaOrderByFechaHoraDesc(Manilla manilla);

    @Query("SELECT COALESCE(SUM(c.valorTotal), 0) FROM ConsumoPos c")
    BigDecimal sumarTotalConsumos();
}
