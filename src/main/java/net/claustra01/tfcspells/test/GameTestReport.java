package net.claustra01.tfcspells.test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.parsers.ParserConfigurationException;

import net.minecraft.gametest.framework.GlobalTestReporter;
import net.minecraft.gametest.framework.JUnitLikeTestReporter;
import net.neoforged.neoforge.gametest.GameTestHooks;

public final class GameTestReport {
    public static final String REPORT_PATH = "build/test-results/gametest/TEST-tfcspells.xml";

    private GameTestReport() {
    }

    public static void install() {
        if (!GameTestHooks.isGametestServer()) {
            return;
        }
        try {
            Path report = Path.of(REPORT_PATH);
            Files.createDirectories(report.getParent());
            GlobalTestReporter.replaceWith(new JUnitLikeTestReporter(new File(REPORT_PATH)));
        } catch (ParserConfigurationException | java.io.IOException exception) {
            throw new IllegalStateException("Unable to configure the GameTest report", exception);
        }
    }
}
