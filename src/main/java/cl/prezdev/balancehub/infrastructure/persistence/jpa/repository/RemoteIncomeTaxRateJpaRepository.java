package cl.prezdev.balancehub.infrastructure.persistence.jpa.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.prezdev.balancehub.infrastructure.persistence.jpa.entity.RemoteIncomeTaxRateJpaEntity;

public interface RemoteIncomeTaxRateJpaRepository extends JpaRepository<RemoteIncomeTaxRateJpaEntity, String> {
    List<RemoteIncomeTaxRateJpaEntity> findByUserIdOrderByEffectiveMonthAsc(String userId);
    Optional<RemoteIncomeTaxRateJpaEntity> findFirstByUserIdAndEffectiveMonthLessThanEqualOrderByEffectiveMonthDesc(String userId, LocalDate month);
    Optional<RemoteIncomeTaxRateJpaEntity> findByUserIdAndEffectiveMonth(String userId, LocalDate month);
}
