package models;

public class RecordEntry {

    private final String section;     // BATTING or BOWLING
    private final String category;    // record title
    private final int rank;           // 1 = first position
    private final String playerName;
    private final String team;
    private final String stat;

    public RecordEntry(String section, String category, int rank,
                       String playerName, String team, String stat) {
        this.section = section;
        this.category = category;
        this.rank = rank;
        this.playerName = playerName;
        this.team = team;
        this.stat = stat;
    }

    public String getSection()    { return section; }
    public String getCategory()   { return category; }
    public int getRank()          { return rank; }
    public String getPlayerName() { return playerName; }
    public String getTeam()       { return team; }
    public String getStat()       { return stat; }

    @Override
    public String toString() {
        return section + " | " + category + " | #" + rank + " | " + playerName + " | " + team + " | " + stat;
    }
}
