package cl.dsy1105.casa_jojo.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "comanda_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComandaItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comanda_id", nullable = false)
    private Comanda comanda;

    @Column(nullable = false, length = 100)
    private String titulo;

    @Column(length = 255)
    private String detalle;

    @Builder.Default
    @Column(nullable = false)
    private int cantidad = 1;

    /** Snapshot del precio al momento de la compra (combo o individual). */
    @Column(nullable = false)
    private Integer precioUnitario;

    @Builder.Default
    @ElementCollection
    @CollectionTable(name = "comanda_item_productos", joinColumns = @JoinColumn(name = "item_id"))
    @Column(name = "producto_id", nullable = false)
    private List<Long> productoIds = new ArrayList<>();

    /** null = compra a la carta; distinto de null = combo armado con ese tipo de menú. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id")
    private Menu menu;

    public int getSubtotal() {
        return cantidad * precioUnitario;
    }
}
