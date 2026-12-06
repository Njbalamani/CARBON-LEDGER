package com.carbonledger.factors;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface EmissionFactorVersionRepository extends JpaRepository<EmissionFactorVersion, UUID> {
    List<EmissionFactorVersion> findByFactorIdOrderByVersionNumberDesc(UUID factorId);
}
