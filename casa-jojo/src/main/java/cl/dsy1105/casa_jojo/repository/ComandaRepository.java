package cl.dsy1105.casa_jojo.repository;

import cl.dsy1105.casa_jojo.model.Comanda;
import cl.dsy1105.casa_jojo.model.enums.EstadoPedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ComandaRepository extends JpaRepository<Comanda, Long> {

    Optional<Comanda> findByToken(String token);

    /** SELECT ... FOR UPDATE: serializa las mutaciones sobre una misma comanda. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Comanda c where c.idComanda = :id")
    Optional<Comanda> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Comanda c where c.token = :token")
    Optional<Comanda> findByTokenForUpdate(@Param("token") String token);

    /** Modo Cocina (RF-10). */
    @EntityGraph(attributePaths = "items")
    List<Comanda> findByEstadoPedidoInOrderByHoraRetiroAscIdComandaAsc(List<EstadoPedido> estados);

    /**
     * Monitor del operador (RF-09): orden por hora de retiro + filtros opcionales.
     */
    @Query("""
            select distinct c from Comanda c left join fetch c.items
            where (:estado is null or c.estadoPedido = :estado)
              and (:idComanda is null or c.idComanda = :idComanda)
              and (:desde is null or c.fechaCreacion >= :desde)
              and (:hasta is null or c.fechaCreacion < :hasta)
              and (:totalMin is null or c.total >= :totalMin)
              and (:totalMax is null or c.total <= :totalMax)
            order by c.horaRetiro asc, c.idComanda asc
            """)
    List<Comanda> buscarMonitor(@Param("estado") EstadoPedido estado,
            @Param("idComanda") Long idComanda,
            @Param("desde") LocalDateTime desde,
            @Param("hasta") LocalDateTime hasta,
            @Param("totalMin") Integer totalMin,
            @Param("totalMax") Integer totalMax);
}