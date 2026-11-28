package cl.prezdev.balancehub.infrastructure.persistence.jpa.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import cl.prezdev.balancehub.infrastructure.persistence.jpa.entity.RemoteIncomePaymentJpaEntity;

public interface RemoteIncomePaymentJpaRepository extends JpaRepository<RemoteIncomePaymentJpaEntity, String> {
    List<RemoteIncomePaymentJpaEntity> findByUserIdOrderByPaymentDateDescCreatedAtDescIdDesc(String userId);
}
