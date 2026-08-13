package com.example.demo.domain.ports.out;

import java.util.UUID;

public interface CustomerLookup {

    boolean existsActive(UUID clienteId);
}
