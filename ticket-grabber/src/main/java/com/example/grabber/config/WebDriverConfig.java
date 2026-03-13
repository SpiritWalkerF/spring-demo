package com.example.grabber.config;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

import java.time.Duration;

/**
 * Selenium WebDriver 配置
 *
 * @author Developer
 * @date 2024-01-01
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(SeleniumProperties.class)
public class WebDriverConfig {

    private final SeleniumProperties seleniumProperties;

    /**
     * 创建 WebDriver Bean（原型作用域）
     * 每次请求创建新的 WebDriver 实例
     */
    @Bean
    @Scope("prototype")
    public WebDriver webDriver() {
        log.info("Initializing WebDriver for browser: {}", seleniumProperties.getBrowser());

        WebDriver driver;
        switch (seleniumProperties.getBrowser().toLowerCase()) {
            case "firefox":
                driver = createFirefoxDriver();
                break;
            case "edge":
                driver = createEdgeDriver();
                break;
            case "chrome":
            default:
                driver = createChromeDriver();
                break;
        }

        // 设置隐式等待
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(seleniumProperties.getImplicitlyWait()));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(seleniumProperties.getPageLoadTimeout()));

        return driver;
    }

    /**
     * 创建 Chrome Driver
     */
    private WebDriver createChromeDriver() {
        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--window-size=1920,1080");

        // 无头模式
        if (seleniumProperties.getHeadless()) {
            options.addArguments("--headless=new");
        }

        // 禁用自动化特征检测
        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        return new ChromeDriver(options);
    }

    /**
     * 创建 Firefox Driver
     */
    private WebDriver createFirefoxDriver() {
        WebDriverManager.firefoxdriver().setup();

        FirefoxOptions options = new FirefoxOptions();
        options.addArguments("--width=1920", "--height=1080");

        if (seleniumProperties.getHeadless()) {
            options.addArguments("--headless");
        }

        return new FirefoxDriver(options);
    }

    /**
     * 创建 Edge Driver
     */
    private WebDriver createEdgeDriver() {
        WebDriverManager.edgedriver().setup();

        EdgeOptions options = new EdgeOptions();
        options.addArguments("--disable-gpu");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-blink-features=AutomationControlled");

        if (seleniumProperties.getHeadless()) {
            options.addArguments("--headless");
        }

        options.setExperimentalOption("excludeSwitches", new String[]{"enable-automation"});
        options.setExperimentalOption("useAutomationExtension", false);

        return new EdgeDriver(options);
    }
}
