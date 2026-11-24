package cl.dsy1105.casa_jojo.dto;

public record MenuResponse(
        Long idMenu,
        String nombre,
        Integer precio,
        boolean disponible,
        int minAgregados,
        int maxAgregados,
        boolean incluyeEnsalada,
        boolean incluyePostre,
        boolean incluyeBebida) {
}
