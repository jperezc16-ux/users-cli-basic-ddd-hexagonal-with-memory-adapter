package com.jcaa.udec.collections.domain.port.out;

import com.jcaa.udec.collections.domain.core.model.EmailDestinationModel;

public interface EmailSenderPort {

    void enviar(EmailDestinationModel correo);
}