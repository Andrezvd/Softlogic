package com.softlogic.domain.model;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MaquinaEstadosCita {

    private static final Map<EstadoCita, List<EstadoCita>> TRANSICIONES_VALIDAS = new EnumMap<>(EstadoCita.class);

    static {
        TRANSICIONES_VALIDAS.put(EstadoCita.PROGRAMADA, List.of(EstadoCita.CONFIRMADA, EstadoCita.CANCELADA));
        TRANSICIONES_VALIDAS.put(EstadoCita.CONFIRMADA, List.of(EstadoCita.ATENDIDA, EstadoCita.NO_SHOW, EstadoCita.CANCELADA));
        TRANSICIONES_VALIDAS.put(EstadoCita.ATENDIDA, List.of());
        TRANSICIONES_VALIDAS.put(EstadoCita.CANCELADA, List.of());
        TRANSICIONES_VALIDAS.put(EstadoCita.NO_SHOW, List.of());
    }

    public static boolean esTransicionValida(EstadoCita desde, EstadoCita hacia) {
        return TRANSICIONES_VALIDAS.getOrDefault(desde, List.of()).contains(hacia);
    }
}
