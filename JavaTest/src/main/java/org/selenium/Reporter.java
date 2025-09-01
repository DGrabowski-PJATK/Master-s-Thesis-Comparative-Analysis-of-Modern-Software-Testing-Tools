package org.selenium;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Reporter {

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    public static Path takeAScreenshot(WebDriver driver, String nazwaPlikuBezRozszerzenia) {
        if (!(driver instanceof TakesScreenshot ts)) {
            throw new IllegalArgumentException("Ten WebDriver nie wspiera zrzutów ekranu (TakesScreenshot).");
        }
        try {
            File src = ts.getScreenshotAs(OutputType.FILE);
            String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS").format(LocalDateTime.now());
            Path outDir = Path.of("screenshots");
            Files.createDirectories(outDir);
            Path dest = outDir.resolve(nazwaPlikuBezRozszerzenia + "_" + timestamp + ".png");
            Files.copy(src.toPath(), dest);
            return dest;
        } catch (IOException e) {
            throw new RuntimeException("Nie udało się zapisać zrzutu ekranu.", e);
        }
    }

    public static Path takeAScreenshot(WebDriver driver) {
        return takeAScreenshot(driver, "screenshot");
    }

    public static Path takeAScreenshot(WebDriver driver, String nazwaPlikuBezRozszerzenia, Path katalog) {
        if (!(driver instanceof TakesScreenshot ts)) {
            throw new IllegalArgumentException("Ten WebDriver nie wspiera zrzutów ekranu (TakesScreenshot).");
        }
        try {
            File src = ts.getScreenshotAs(OutputType.FILE);
            String timestamp = TS_FMT.format(LocalDateTime.now());
            Files.createDirectories(katalog);
            Path dest = katalog.resolve(nazwaPlikuBezRozszerzenia + "_" + timestamp + ".png");
            Files.copy(src.toPath(), dest);
            return dest;
        } catch (IOException e) {
            throw new RuntimeException("Nie udało się zapisać zrzutu ekranu.", e);
        }
    }

    public static Path takeElementScreenshot(WebElement element, String nazwaPlikuBezRozszerzenia) {
        try {
            File src = element.getScreenshotAs(OutputType.FILE);
            String timestamp = TS_FMT.format(LocalDateTime.now());
            Path outDir = Path.of("screenshots");
            Files.createDirectories(outDir);
            Path dest = outDir.resolve(nazwaPlikuBezRozszerzenia + "_" + timestamp + ".png");
            Files.copy(src.toPath(), dest);
            return dest;
        } catch (IOException e) {
            throw new RuntimeException("Nie udało się zapisać zrzutu ekranu elementu.", e);
        }
    }

}
