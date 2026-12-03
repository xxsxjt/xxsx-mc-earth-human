package com.xxsx.earth.human;

import com.xxsx.earth.core.api.v1.EarthCoreApi;
import com.xxsx.earth.core.component.SolutionComposition;
import com.xxsx.earth.core.energy.EnergyInteractionContext;
import com.xxsx.earth.core.energy.EnergyRegistry;
import com.xxsx.earth.core.energy.EnergyTransferResult;
import com.xxsx.earth.core.energy.SimpleEnergyStorage;
import com.xxsx.earth.core.matter.SubstanceRegistry;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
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

    @Test
    void appliesSalinityOilThermalAndRestorativeBathPhysiology() {
        HumanStatus status = new HumanStatus(80.0D, 37.0D, 25.0D, 0L);
        SolutionComposition hotBrineOil = new SolutionComposition(
                "minecraft:water",
                Map.of(SubstanceRegistry.SALT, 35, SubstanceRegistry.CRUDE_OIL, 20),
                1000,
                345
        );
        assertTrue(HumanEnergyBridge.applyImmersionPhysiology(status, hotBrineOil));
        assertTrue(status.hydration < 80.0D);
        assertTrue(status.fatigue > 25.0D);
        assertTrue(status.bodyTemperature > 37.0D);

        double beforeFatigue = status.fatigue;
        SolutionComposition spiritBath = SolutionComposition.singleSolute(
                "minecraft:water", SubstanceRegistry.SPIRIT_QI, 30, 1000, 305);
        assertTrue(HumanEnergyBridge.applyImmersionPhysiology(status, spiritBath));
        assertTrue(status.fatigue < beforeFatigue);
    }

    @Test
    void allBlockTexturesStrictlyEnforce16x16PixelDensity() throws IOException {
        Path blockTexDir = Path.of("src/main/resources/assets/earth_human/textures/block");
        assertTrue(Files.isDirectory(blockTexDir));
        List<Path> pngs;
        try (var stream = Files.walk(blockTexDir)) {
            pngs = stream.filter(p -> p.toString().endsWith(".png")).toList();
        }
        assertFalse(pngs.isEmpty());
        for (Path png : pngs) {
            byte[] header = Files.readAllBytes(png);
            assertTrue(header.length >= 24, "Truncated PNG: " + png);
            int width = ByteBuffer.wrap(header, 16, 4).getInt();
            int height = ByteBuffer.wrap(header, 20, 4).getInt();
            assertEquals(16, width, "Non-16px width in " + png.getFileName());
            assertEquals(16, height, "Non-16px height in " + png.getFileName());
        }
    }
}
