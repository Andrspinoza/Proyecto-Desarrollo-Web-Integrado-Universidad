package com.utp.quesale.connections.application.dtos;

import java.util.List;

public record AdmirersDto(int count, boolean unlocked, List<AdmirerDto> admirers) {
    public AdmirersDto {
        admirers = List.copyOf(admirers);
    }
}
