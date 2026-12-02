package base;

import models.RecordEntry;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.IPLRecordsPage;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class IPLRecordsTest extends BaseTest {

    private IPLRecordsPage recordsPage;

    @BeforeMethod
    public void initPage() {
        recordsPage = new IPLRecordsPage(driver);
    }

    // ---------- helpers ----------
    private void printTitle(String title) {
        System.out.println("------------------------- " + title + " -------------------------");
    }

    private void printCategories(Collection<String> categories) {
        categories.stream().sorted().forEach(System.out::println);
    }

    private Map<String, List<RecordEntry>> groupByCategory(List<RecordEntry> records) {
        return records.stream().collect(
                Collectors.groupingBy(RecordEntry::getCategory, LinkedHashMap::new, Collectors.toList()));
    }

    // ---------- Program 1: 1st and 2nd ranked players belong to the same team ----------
    @Test
    public void verifyFirstAndSecondPlayersFromSameTeam() {
        List<RecordEntry> records = recordsPage.collectAllRecords();
        Assert.assertFalse(records.isEmpty(), "No records scraped");

        printTitle("Categories where 1st and 2nd ranked players are from the same team");
        groupByCategory(records).forEach((category, list) -> {
            if (list.size() >= 2
                    && !list.get(0).getTeam().isEmpty()
                    && list.get(0).getTeam().equalsIgnoreCase(list.get(1).getTeam())) {
                System.out.println(category + " -> " + list.get(0).getTeam());
            }
        });
    }

    // ---------- Program 2: players appearing in both Batting and Bowling ----------
    @Test
    public void verifyPlayersListedInBattingAndBowling() {
        Set<String> batsmen = recordsPage.collectBattingRecords().stream()
                .map(RecordEntry::getPlayerName).collect(Collectors.toCollection(TreeSet::new));
        Set<String> bowlers = recordsPage.collectBowlingRecords().stream()
                .map(RecordEntry::getPlayerName).collect(Collectors.toCollection(TreeSet::new));

        Set<String> common = new TreeSet<>(batsmen);
        common.retainAll(bowlers);

        printTitle("Batsman Names");
        batsmen.forEach(System.out::println);
        printTitle("Bowler Names");
        bowlers.forEach(System.out::println);
        printTitle("Common Names in bowler and batsman");
        common.forEach(System.out::println);
    }

    // ---------- Program 3: categories where a given team has at least one player ----------
    @Test
    public void verifyCategoriesWithGivenTeamPlayer() {
        String team = "CSK";   // use the same text the site shows (CSK / Chennai Super Kings)
        List<RecordEntry> records = recordsPage.collectAllRecords();
        Assert.assertFalse(records.isEmpty(), "No records scraped");

        Set<String> categories = records.stream()
                .filter(e -> e.getTeam().equalsIgnoreCase(team))
                .map(RecordEntry::getCategory)
                .collect(Collectors.toCollection(TreeSet::new));

        printTitle("Categories with at least one " + team + " player");
        printCategories(categories);
    }

    // ---------- Program 4: same player in both 1st and 2nd positions ----------
    @Test
    public void verifySamePlayerInFirstAndSecondPosition() {
        List<RecordEntry> records = recordsPage.collectAllRecords();

        printTitle("Same player in 1st and 2nd position");
        groupByCategory(records).forEach((category, list) -> {
            if (list.size() >= 2
                    && list.get(0).getPlayerName().equalsIgnoreCase(list.get(1).getPlayerName())) {
                System.out.println(category + " -> " + list.get(0).getPlayerName());
            }
        });
    }

    // ---------- Program 5: categories where an RCB player is first ----------
    @Test
    public void verifyCategoriesWithRCBPlayerFirst() {
        String team = "RCB";
        List<RecordEntry> records = recordsPage.collectAllRecords();

        Set<String> categories = records.stream()
                .filter(e -> e.getRank() == 1)
                .filter(e -> e.getTeam().equalsIgnoreCase(team))
                .map(RecordEntry::getCategory)
                .collect(Collectors.toCollection(TreeSet::new));

        printTitle("Categories where " + team + " player is first");
        printCategories(categories);
    }

    // ---------- Program 6: Rohit Sharma categories + stats ----------
    @Test
    public void verifyRohitSharmaRecords() {
        String player = "Rohit Sharma";
        List<RecordEntry> records = recordsPage.collectAllRecords();

        printTitle(player + " - categories and stats");
        records.stream()
                .filter(e -> e.getPlayerName().equalsIgnoreCase(player))
                .forEach(e -> System.out.println(e.getSection() + " | " + e.getCategory()
                        + " | Rank " + e.getRank() + " | Team " + e.getTeam() + " | Stat " + e.getStat()));
    }

    // ---------- Program 7: players appearing in more than one category ----------
    @Test
    public void verifyPlayersInMultipleCategories() {
        List<RecordEntry> records = recordsPage.collectAllRecords();

        Map<String, Set<String>> playerToCategories = records.stream().collect(
                Collectors.groupingBy(RecordEntry::getPlayerName, TreeMap::new,
                        Collectors.mapping(RecordEntry::getCategory, Collectors.toCollection(TreeSet::new))));

        printTitle("Players in more than one category");
        playerToCategories.entrySet().stream()
                .filter(e -> e.getValue().size() > 1)
                .forEach(e -> System.out.println(e.getKey() + " -> " + e.getValue()));
    }

    // ---------- Program 8: Bowling section - Yuzvendra Chahal ----------
    @Test
    public void verifyChahalInBowlingRecords() {
        String player = "Yuzvendra Chahal";
        Set<String> categories = recordsPage.collectBowlingRecords().stream()
                .filter(e -> e.getPlayerName().equalsIgnoreCase(player))
                .map(RecordEntry::getCategory)
                .collect(Collectors.toSet());

        printTitle(player + " - Bowling categories");
        printCategories(categories);
    }

    // ---------- Program 9: Batting section - Virat Kohli ----------
    @Test
    public void verifyKohliInBattingRecords() {
        String player = "Virat Kohli";
        Set<String> categories = recordsPage.collectBattingRecords().stream()
                .filter(e -> e.getPlayerName().equalsIgnoreCase(player))
                .map(RecordEntry::getCategory)
                .collect(Collectors.toCollection(TreeSet::new));

        printTitle(player + " - Batting categories");
        printCategories(categories);
    }
}
