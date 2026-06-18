package bg.kaloyan.pcpartpicker.repository;

import bg.kaloyan.pcpartpicker.domain.PcBuild;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PcBuildRepository extends JpaRepository<PcBuild, Long> {

    Optional<PcBuild> findByPublicId(String publicId);

    Optional<PcBuild> findFirstBySessionIdOrderByUpdatedAtDesc(String sessionId);

    List<PcBuild> findByUserIdOrderByUpdatedAtDesc(Long userId);
}
