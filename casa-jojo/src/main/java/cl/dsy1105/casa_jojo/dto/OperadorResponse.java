package cl.dsy1105.casa_jojo.dto;

import cl.dsy1105.casa_jojo.model.enums.Rol;

public record OperadorResponse(Long idOperador, String username, Rol rol, boolean activo) {
}
