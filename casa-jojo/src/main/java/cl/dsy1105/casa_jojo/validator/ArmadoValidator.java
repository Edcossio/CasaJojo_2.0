package cl.dsy1105.casa_jojo.validator;

import cl.dsy1105.casa_jojo.model.Menu;

/** Reglas puras de negocio: sin Spring ni JPA, testeables en JVM. */
public final class ArmadoValidator {

    private ArmadoValidator() {
    }

    /** ¿La combinación respeta lo que lleva el menú? (mismo criterio que la app) */
    public static boolean esComposicionValida(Menu menu, long proteinas, long agregados,
            long ensaladas, long postres, long bebidas) {
        return proteinas == 1
                && agregados >= menu.getMinAgregados()
                && agregados <= menu.getMaxAgregados()
                && ensaladas == (menu.isIncluyeEnsalada() ? 1 : 0)
                && postres == (menu.isIncluyePostre() ? 1 : 0)
                && bebidas == (menu.isIncluyeBebida() ? 1 : 0);
    }
}
