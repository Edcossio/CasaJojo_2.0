package cl.dsy1105.casa_jojo.model;

import cl.dsy1105.casa_jojo.model.enums.CategoriaProducto;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "productos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idProducto;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaProducto categoria;

    /** Precio INDIVIDUAL (a la carta). El precio del combo vive en Menu. */
    @Column(nullable = false)
    private Integer precio;

    @Builder.Default
    private boolean disponible = true;

    /** Solo las proteínas se asocian a un menú; null = solo a la carta. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id")
    private Menu menu;
}