package cl.dsy1105.casa_jojo.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "menus")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idMenu;

    @Column(nullable = false, length = 40)
    private String nombre;

    @Column(nullable = false)
    private Integer precio;

    @Builder.Default
    private boolean disponible = true;

    @Builder.Default
    private int minAgregados = 1;

    @Builder.Default
    private int maxAgregados = 2;

    @Builder.Default
    private boolean incluyeEnsalada = true;

    private boolean incluyePostre;

    private boolean incluyeBebida;
}