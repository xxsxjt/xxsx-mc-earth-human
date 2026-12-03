package com.xxsx.earth.human;

import com.xxsx.earth.core.api.v1.EarthCoreApi;
import com.xxsx.earth.core.component.SolutionComposition;
import com.xxsx.earth.core.energy.ContextualEnergyInteraction;
import com.xxsx.earth.core.energy.EnergyConservationPolicy;
import com.xxsx.earth.core.energy.EnergyDomain;
import com.xxsx.earth.core.energy.EnergyRegistry;
import com.xxsx.earth.core.energy.EnergyTypeSpec;
import com.xxsx.earth.core.matter.SubstanceRegistry;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Registers human metabolic energy, physiological thermogenesis, and zero-coupling world-fluid
 * immersion physiology hooks (salinity dehydration, crude oil drag fatigue, thermal bathing,
 * and spiritual/holy water restorative baths) with {@code earth_core v0.7.1+}.
 */
public final class HumanEnergyBridge {
    public static final String METABOLIC_ATP_ID = "earth_human:metabolic_atp";
    public static final String THERMOGENESIS_ID = "earth_human:metabolic_thermogenesis";
    private static final String HOLY_WATER_ID = "earth_theology:holy_water";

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

        EarthCoreApi.fluids().registerImmersionHook((level, player, pos, sparseCell, effectiveComposition) -> {
            if (level == null || player == null || effectiveComposition == null) {
                return;
            }
            if (player.isCreative() || player.isSpectator() || level.getGameTime() % 20L != 0L) {
                return;
            }
            HumanStatus status = HumanStatus.get(player);
            if (applyImmersionPhysiology(status, effectiveComposition)) {
                status.save(player);
            }
        });
    }

    /**
     * Pure physiological response to 1 second of immersion in a world fluid mixture.
     * Uses only solute string IDs so {@code earth_human} never hard-couples to magic/theology/xuanxue.
     *
     * @return true if any physiological vital changed
     */
    public static boolean applyImmersionPhysiology(HumanStatus status, SolutionComposition composition) {
        if (status == null || composition == null) {
            return false;
        }
        boolean changed = false;

        int saltPermille = composition.concentrationOf(SubstanceRegistry.SALT);
        if (saltPermille >= 30) {
            status.hydration = HumanStatus.clamp(status.hydration - 0.35D, 0.0D, 100.0D);
            changed = true;
        }

        int oilPermille = composition.concentrationOf(SubstanceRegistry.CRUDE_OIL);
        if (oilPermille >= 10) {
            status.fatigue = HumanStatus.clamp(status.fatigue + 0.60D, 0.0D, 100.0D);
            changed = true;
        }

        int tempK = composition.temperatureK();
        if (tempK >= 360) {
            status.bodyTemperature = HumanStatus.clamp(status.bodyTemperature + 0.45D, 32.0D, 42.5D);
            changed = true;
        } else if (tempK >= 335) {
            status.bodyTemperature = HumanStatus.clamp(status.bodyTemperature + 0.18D, 32.0D, 42.5D);
            changed = true;
        } else if (tempK <= 280) {
            status.bodyTemperature = HumanStatus.clamp(status.bodyTemperature - 0.12D, 32.0D, 42.5D);
            changed = true;
        }

        int qiPermille = composition.concentrationOf(SubstanceRegistry.SPIRIT_QI);
        int holyPermille = composition.concentrationOf(HOLY_WATER_ID);
        if (qiPermille >= 20 || holyPermille >= 20) {
            status.fatigue = HumanStatus.clamp(status.fatigue - 0.50D, 0.0D, 100.0D);
            changed = true;
        }

        return changed;
    }
}
