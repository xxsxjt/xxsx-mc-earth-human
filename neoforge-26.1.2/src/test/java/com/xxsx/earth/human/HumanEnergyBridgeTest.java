package com.xxsx.earth.human;

import com.xxsx.earth.core.api.v1.EarthCoreApi;
import com.xxsx.earth.core.energy.EnergyInteractionContext;
import com.xxsx.earth.core.energy.EnergyRegistry;
import com.xxsx.earth.core.energy.EnergyTransferResult;
import com.xxsx.earth.core.energy.SimpleEnergyStorage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HumanEnergyBridgeTest {
    @Test
    void registersMetabolicAtpAndBodyThermogenesis() {
        HumanEnergyBridge.register();
        assertTrue(EarthCoreApi.energies().findType(HumanEnergyBridge.METABOLIC_ATP_ID).isPresent());
        SimpleEnergyStorage reserves = new SimpleEnergyStorage(HumanEnergyBridge.METABOLIC_ATP_ID, 500, 500, 500, 100);
        SimpleEnergyStorage bodyHeat = new SimpleEnergyStorage(EnergyRegistry.THERMAL_HEAT_ID, 1000, 1000, 1000, 0);
        EnergyTransferResult res = EarthCoreApi.energyTransfer().interactContextually(
                reserves, bodyHeat, 10, EnergyInteractionContext.simple("human_body_thermoregulation", 0.5D), false);
        assertTrue(res.allowed());
        assertEquals(21, res.targetInserted());
    }
}
