package com.onclass.tecnologia.domain.exception;

import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import lombok.Getter;

@Getter
public class TechnicalException extends RuntimeException {

    private final TechnicalMessage technicalMessage;

    public TechnicalException(TechnicalMessage technicalMessage) {
        super(technicalMessage.getMessage());
        this.technicalMessage = technicalMessage;
    }
}
