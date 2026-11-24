package cl.dsy1105.casa_jojo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
import cl.dsy1105.casa_jojo.model.Producto;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findAllByOrderByIdProductoAsc();

    /**
     * Al eliminar un menú, sus platos quedan "solo a la carta" (igual que en Room).
     */
    @Modifying
    @Query("UPDATE Producto p SET p.menu = null WHERE p.menu.idMenu = :idMenu")
    void desvincularMenu(@Param("idMenu") Long idMenu);
}