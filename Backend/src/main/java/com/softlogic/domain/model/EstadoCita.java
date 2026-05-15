package com.softlogic.domain.model;

public enum EstadoCita {
    PROGRAMADA,
    CONFIRMADA,
    ATENDIDA,
    CANCELADA,
    NO_SHOW;

    public boolean esEstadoFinal() {
        return this == ATENDIDA || this == CANCELADA || this == NO_SHOW;
    }
}
