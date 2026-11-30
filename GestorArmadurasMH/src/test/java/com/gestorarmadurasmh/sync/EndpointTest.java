package com.gestorarmadurasmh.sync;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EndpointTest {

    @Test
    @DisplayName("El orden de importación respeta las dependencias entre entidades")
    void importOrderRespectsDependencies() {
        List<Endpoint> order = Endpoint.importOrder();

        assertEquals(List.of(
                Endpoint.SKILLS,
                Endpoint.ITEMS,
                Endpoint.ARMOR_SETS,
                Endpoint.ARMOR,
                Endpoint.CHARMS,
                Endpoint.ARMOR_SETS_BONUS), order);
        assertTrue(order.indexOf(Endpoint.SKILLS) < order.indexOf(Endpoint.ARMOR));
        assertTrue(order.indexOf(Endpoint.ARMOR_SETS) < order.indexOf(Endpoint.ARMOR_SETS_BONUS));
    }
}
