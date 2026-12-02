package pages;

import models.RecordEntry;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

public class IPLRecordsPage extends BasePage {

    // ---------- Locators ----------
    private static final By POPUP_HOST = By.xpath("//div[@id='ad-reward-modal-host']");
    private static final By POPUP_CLOSEBUTTON = By.cssSelector("img");

    private static final By BATTING_RECORDS =
            By.xpath("//section[@id='batting-records']//article[@class='records-card']/a");
    private static final By BOWLING_RECORDS =
            By.xpath("//section[@id='bowling-records']//article[@class='records-card']/a");

    private static final By playerNames = By.xpath("//span[@class='records-detail-player__name']");
    // TODO verify: team element is the sibling right after the player name span
    private static final By playerTeam =
            By.xpath("//span[@class='records-detail-player__name']/following-sibling::*[1]");
    // TODO verify: element holding runs / wickets on the detail page
    private static final By playerStat =
            By.xpath("//span[contains(@class,'records-detail-player__value')]");

    private static final By recordTitle = By.id("records-detail-title");

    public IPLRecordsPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Actions ----------
    private void closePopUpIfPresent() {
        try {
            driver.findElement(POPUP_HOST).getShadowRoot().findElement(POPUP_CLOSEBUTTON).click();
        } catch (Exception ignored) {
        }
    }

    /** Opens every card of a section once, reads its detail page and navigates back. */
    private List<RecordEntry> collectRecords(By sectionCards, String section) {
        List<RecordEntry> entries = new ArrayList<>();
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(sectionCards, 0));
        int cardCount = driver.findElements(sectionCards).size();

        for (int i = 0; i < cardCount; i++) {
            wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(sectionCards, i));
            WebElement card = driver.findElements(sectionCards).get(i); // re-find => no stale element

            closePopUpIfPresent();
            scrollIntoView(card);
            card.click();

            String title = wait.until(ExpectedConditions.visibilityOfElementLocated(recordTitle))
                    .getText().trim();
            List<WebElement> names = driver.findElements(playerNames);
            List<WebElement> teams = driver.findElements(playerTeam);
            List<WebElement> stats = driver.findElements(playerStat);

            for (int r = 0; r < names.size(); r++) {
                entries.add(new RecordEntry(
                        section,
                        title,
                        r + 1,
                        names.get(r).getText().trim(),
                        r < teams.size() ? teams.get(r).getText().trim() : "",
                        r < stats.size() ? stats.get(r).getText().trim() : ""));
            }
            goBack();
        }
        return entries;
    }

    public List<RecordEntry> collectBattingRecords() {
        return collectRecords(BATTING_RECORDS, "BATTING");
    }

    public List<RecordEntry> collectBowlingRecords() {
        return collectRecords(BOWLING_RECORDS, "BOWLING");
    }

    public List<RecordEntry> collectAllRecords() {
        List<RecordEntry> all = new ArrayList<>(collectBattingRecords());
        all.addAll(collectBowlingRecords());
        return all;
    }
}
