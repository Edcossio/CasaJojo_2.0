package cl.dsy1105.casa_jojo.config;

import cl.dsy1105.casa_jojo.model.Menu;
import cl.dsy1105.casa_jojo.model.Operador;
import cl.dsy1105.casa_jojo.model.Producto;
import cl.dsy1105.casa_jojo.model.enums.CategoriaProducto;
import cl.dsy1105.casa_jojo.model.enums.Rol;
import cl.dsy1105.casa_jojo.repository.MenuRepository;
import cl.dsy1105.casa_jojo.repository.OperadorRepository;
import cl.dsy1105.casa_jojo.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

import static cl.dsy1105.casa_jojo.model.enums.CategoriaProducto.*;

/** Datos FICTICIOS para desarrollo y demo (RNF-07). */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final MenuRepository menuRepository;
    private final ProductoRepository productoRepository;
    private final OperadorRepository operadorRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.operador.username}")
    private String usuarioDemo;

    @Value("${app.seed.operador.password}")
    private String claveDemo;

    @Override
    public void run(ApplicationArguments args) {
        sembrarCatalogo();
        sembrarOperador();
    }

    private void sembrarCatalogo() {
        if (menuRepository.count() > 0 || productoRepository.count() > 0) {
            return;
        }
        Menu menu1 = menuRepository.save(Menu.builder().nombre("Menú 1").precio(4600).build());
        Menu menu2 = menuRepository.save(Menu.builder().nombre("Menú 2").precio(4800).build());

        productoRepository.saveAll(List.of(
                producto("Cerdo mongoliano", PROTEINA, 3000, true, menu1),
                producto("Pollo al horno", PROTEINA, 3000, true, menu2),
                producto("Carne mechada", PROTEINA, 3000, false, menu2),

                producto("Arroz", AGREGADO, 1500, true, null),
                producto("Puré", AGREGADO, 1500, true, null),
                producto("Fideos", AGREGADO, 1500, true, null),
                producto("Verduras", AGREGADO, 1500, true, null),

                producto("Mix", ENSALADA, 1500, true, null),
                producto("Tomate", ENSALADA, 1500, true, null),

                producto("Flan casero", POSTRE, 1500, true, null),
                producto("Fruta del día", POSTRE, 1200, true, null),
                producto("Bebida individual", BEBIDA, 1000, true, null)));
        log.info("Catálogo inicial cargado (2 menús, 12 productos)");
    }

    private void sembrarOperador() {
        if (operadorRepository.findByUsername(usuarioDemo).isPresent()) {
            return;
        }
        operadorRepository.save(Operador.builder()
                .username(usuarioDemo)
                .passwordHash(passwordEncoder.encode(claveDemo))
                .rol(Rol.OPERADOR)
                .build());
        log.info("Operador demo '{}' creado", usuarioDemo);
    }

    private Producto producto(String nombre, CategoriaProducto categoria, int precio,
            boolean disponible, Menu menu) {
        return Producto.builder()
                .nombre(nombre)
                .categoria(categoria)
                .precio(precio)
                .disponible(disponible)
                .menu(menu)
                .build();
    }
}
