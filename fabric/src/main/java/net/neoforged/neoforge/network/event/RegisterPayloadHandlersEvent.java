package net.neoforged.neoforge.network.event;

import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** 通信の登録 */
public class RegisterPayloadHandlersEvent extends Event {
    private final PayloadRegistrar registrar = new PayloadRegistrar();

    public PayloadRegistrar registrar(String version) {
        return registrar;
    }

    public PayloadRegistrar registrar() {
        return registrar;
    }
}
