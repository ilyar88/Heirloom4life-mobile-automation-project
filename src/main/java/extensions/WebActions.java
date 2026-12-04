package extensions;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.time.Duration;
import java.util.regex.*;
import java.util.stream.Stream;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;
import io.qameta.allure.Allure;
import utilities.DataUtil;

public class WebActions {
	
	protected static WebDriver _driver;

	// Set by the driver's findElement(By) hook to the page-object method (and argument, if it has
	// one) that looked the element up, e.g. "chooseAccount(...)" or "record()".
	private static final ThreadLocal<String> lastElementLabel = new ThreadLocal<>();

	// The label of the last "Click on ..." step shown, so a click that immediately repeats on the
	// same target (e.g. waiting for a confirmation dialog's button with the same name) doesn't show
	// as a second, identical-looking step.
	private static final ThreadLocal<String> lastClickLabel = new ThreadLocal<>();

	public static void init(WebDriver driver) {
		_driver = driver;
		lastClickLabel.remove();
    }
	// Records which page-object call last looked up an element, so functionName() can report the
	// call instead of the raw locator.
	public static void describeElement(String label) {
		lastElementLabel.set(label);
	}
	// Returns a short, readable name for a WebElement: the page-object call that found it when
	// known, otherwise its locator.
	public static String functionName(WebElement elem) {
    	final Pattern LOCATOR_PAT =
                Pattern.compile(".*->\\s*[^:]+:\\s*(.*?)]");

    	String label = lastElementLabel.get();
    	if (label != null) return label;

        if (elem == null) return "<null>";
        String s = elem.toString();
        Matcher m = LOCATOR_PAT.matcher(s);
        return mask(m.matches() ? m.group(1).trim() : s.trim());
    }

	// Masks value with asterisks if it equals a configured secret (OS env var or .env file value);
	// otherwise returns it unchanged.
	public static String mask(String value) {
		boolean isSecret = Stream.concat(System.getenv().values().stream(), DataUtil.dotEnvValues().stream())
				.anyMatch(val -> value.equals(String.valueOf(val)));
		return isSecret ? "*".repeat(value.length()) : value;
	}

	// Masks this test's already-recorded Allure parameters (e.g. "arg0" from a @Test/@DataProvider
	// argument) in place, for any value that's a secret. Call at the top of the test method, after
	// AllureTestNg has attached the parameters but before they're otherwise shown in the report.
	public static void maskTestParameters() {
		Allure.getLifecycle().updateTestCase(tr -> tr.getParameters().forEach(p -> p.setValue(mask(p.getValue()))));
	}

	// A plain Allure step with no action, for reporting something noteworthy (e.g. a healed
	// locator) rather than an actual UI interaction.
	public static void warn(String message) {
		Allure.step(message, () -> { });
	}

	// Healenium's own Postgres (docker/docker-compose.yaml; backend 3.1.x keeps its tables in the
	// public schema). Overridable with HEALENIUM_DB_URL / HEALENIUM_DB_USER / HEALENIUM_DB_PASSWORD.
	private static final String HLM_DB_URL = env("HEALENIUM_DB_URL", "jdbc:postgresql://localhost:5432/healenium");
	private static final String HLM_DB_USER = env("HEALENIUM_DB_USER", "healenium_user");
	private static final String HLM_DB_PASSWORD = env("HEALENIUM_DB_PASSWORD", DataUtil.resolveEnv("${HEALENIUM_DB_PASSWORD}"));

	// Highest healing_result id already seen; -1 = baseline not taken yet.
	private static long lastHealingId = -1;

	private static String env(String name, String fallback) {
		String v = System.getenv(name);
		return v == null || v.isBlank() ? fallback : v;
	}

	// Takes the baseline for warnNewHeals(): heals recorded before this point are not reported again.
	// Call once when a browser driver is set up (Healenium is not used for mobile).
	public static synchronized void baselineHealing() {
		lastHealingId = -1;
		lastHealingId = queryHealing(false, new ArrayList<>());
	}

	// Reports every locator Healenium healed since the baseline (or the previous call) as an Allure step:
	// the page-object method, the original and the healed locator, and the similarity score. The step is
	// the only effect; the test is never failed. Does nothing if Healenium's database isn't reachable.
	// Returns the warnings it reported.
	public static synchronized List<String> warnNewHeals() {
		List<String> warnings = new ArrayList<>();
		if (lastHealingId >= 0) lastHealingId = queryHealing(true, warnings);
		return warnings;
	}

	private static long queryHealing(boolean report, List<String> warnings) {
		String sql = "SELECT hr.id, s.class_name, s.method_name, s.locator AS original_locator, "
				+ "hr.locator AS healed_locator, hr.score "
				+ "FROM public.healing_result hr "
				+ "JOIN public.healing h ON hr.healing_id = h.uid "
				+ "JOIN public.selector s ON h.selector_id = s.uid "
				+ "WHERE hr.success_healing = true AND hr.id > ? ORDER BY hr.id";
		long max = lastHealingId;
		DriverManager.setLoginTimeout(3);
		try (Connection conn = DriverManager.getConnection(HLM_DB_URL, HLM_DB_USER, HLM_DB_PASSWORD);
		     PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setLong(1, lastHealingId);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					max = Math.max(max, rs.getLong("id"));
					if (report) {
						String msg = "WARNING: Healenium healed a locator in " + rs.getString("class_name") + "."
								+ rs.getString("method_name") + " | original: " + rs.getString("original_locator")
								+ " | healed to: " + rs.getString("healed_locator")
								+ " | score: " + rs.getDouble("score");
						warnings.add(msg);
						warn(msg);
					}
				}
			}
		} catch (SQLException notReachable) {
			// Healenium's DB isn't running (or no driver wrapped); ignore.
		}
		return Math.max(max, 0);
	}

	public static void click(WebElement elem) {
		String label = "Click on " + functionName(elem);
		if (label.equals(lastClickLabel.get())) {
			elem.click();
		} else {
			lastClickLabel.set(label);
			Allure.step(label, () -> elem.click());
		}
	}

    public static void enterText(WebElement elem, String text) {
        Allure.step("Enter text " + functionName(elem) + ": " + mask(text), () -> {
        	try {
        	    elem.click();
        	} catch (Exception ignored) {
        	    // If element click failed continue to sendKeys
        	} finally {
        	    elem.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        	    elem.sendKeys(Keys.DELETE);
        	    elem.sendKeys(text);
        	}
        });
    }

    public static void selectOption(WebElement elem, String option, String value) {
            Select dropdown = new Select(elem);
            switch (option) {
                case "value":
                    dropdown.selectByValue(value);
                    break;
                case "index":
                    dropdown.selectByIndex(Integer.parseInt(value));
                    break;
                default:
                    throw new IllegalArgumentException("Invalid select type: " + option);
            }
            Allure.step("Select option " + functionName(elem) + ": "
            		+ dropdown.getFirstSelectedOption().getText(), () -> {
        });
    }   
    //Move to the element that can't be seen in the page
    public static void moveToElement(WebElement elem, int num) {
        Allure.step("Move mouse to " + functionName(elem), () -> {
            new Actions(_driver).moveToElement(elem).pause(Duration.ofMillis(num)).click().perform();
        });
    }

    public static String getText(WebElement elem) {
    	// Search for the first number in the text, if no number return all the text
        String text = elem.getText();
        Matcher num = Pattern.compile("-?\\d+").matcher(text);
        String r = num.find() ? num.group() : text;
        return Allure.step("Get text " + functionName(elem) + ": " + r, () -> r);
    }
}
