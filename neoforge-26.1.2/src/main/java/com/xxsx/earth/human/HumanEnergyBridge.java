package com.xxsx.earth.human;

import com.xxsx.earth.core.api.v1.EarthCoreApi;
import com.xxsx.earth.core.energy.ContextualEnergyInteraction;
import com.xxsx.earth.core.energy.EnergyConservationPolicy;
import com.xxsx.earth.core.energy.EnergyDomain;
import com.xxsx.earth.core.energy.EnergyRegistry;
import com.xxsx.earth.core.energy.EnergyTypeSpec;

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Registers human metabolic energy and physiological thermogenesis with {@code earth_core v0.7.0}.
 */
public final class HumanEnergyBridge {

    public static final String METABOLIC_ATP_ID = "earth_human:metabolic_atp";
    public static final String THERMOGENESIS_ID = "earth_human:metabolic_thermogenesis";
    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);

    private HumanEnergyBridge() {}

    public static void register() {
        if (!REGISTERED.compareAndSet(false, true)) {
            return;
        }
        EarthCoreApi.energies().registerType(new EnergyTypeSpec(
                METABOLIC_ATP_ID,
                EnergyDomain.CHEMICAL,
                "kcal",
                EnergyConservationPolicy.STRICT_CONSERVED,
                0xEF5350,
                "energy.earth_human.metabolic_atp",
                Set.of("physical", "biological", "metabolic")
        ));
        EarthCoreApi.energyInteractions().register(new ContextualEnergyInteraction(
                THERMOGENESIS_ID,
                METABOLIC_ATP_ID,
                EnergyRegistry.THERMAL_HEAT_ID,
                "human_body_thermoregulation",
                "energy_interaction.earth_human.metabolic_thermogenesis",
                (consumed, ctx) -> Math.max(0L, Math.round(consumed * 4.184D * ctx.couplingEfficiency()))
        ));
    }
}
