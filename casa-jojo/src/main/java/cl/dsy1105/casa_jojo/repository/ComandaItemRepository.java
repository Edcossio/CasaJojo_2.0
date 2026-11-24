package cl.dsy1105.casa_jojo.repository;

import cl.dsy1105.casa_jojo.model.ComandaItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ComandaItemRepository extends JpaRepository<ComandaItem, Long> {

    boolean existsByMenuIdMenu(Long idMenu);
}
