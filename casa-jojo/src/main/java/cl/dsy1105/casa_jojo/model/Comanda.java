package cl.dsy1105.casa_jojo.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import cl.dsy1105.casa_jojo.model.enums.EstadoPago;
import cl.dsy1105.casa_jojo.model.enums.EstadoPedido;
import cl.dsy1105.casa_jojo.model.enums.MetodoPago;

@Entity
@Table(name = "comandas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Comanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idComanda;

    /** Token de idempotencia: mismo token = mismo pedido (doble toque, reintento). */
    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @Column(nullable = false, length = 100)
    private String nombreCliente;

    @Column(nullable = false, length = 20)
    private String telefonoCliente;

    @Column(nullable = false)
    private LocalTime horaRetiro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MetodoPago metodoPago;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estadoPedido = EstadoPedido.RECIBIDO;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPago estadoPago = EstadoPago.PENDIENTE;

    @Column(nullable = false)
    private Integer total;

    @Column(length = 255)
    private String observaciones;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(nullable = false)
    private LocalDateTime fechaActualizacion;

    @Builder.Default
    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComandaItem> items = new ArrayList<>();

    @PrePersist
    void alCrear() {
        LocalDateTime ahora = LocalDateTime.now();
        fechaCreacion = ahora;
        fechaActualizacion = ahora;
    }

    @PreUpdate
    void alActualizar() {
        fechaActualizacion = LocalDateTime.now();
    }

    /** RF-12: solo se puede modificar o cancelar mientras esté RECIBIDO. */
    public boolean isModificable() {
        return estadoPedido == EstadoPedido.RECIBIDO;
    }

    /** Mantiene sincronizados ambos lados de la relación. */
    public void agregarItem(ComandaItem item) {
        item.setComanda(this);
        items.add(item);
    }
}
