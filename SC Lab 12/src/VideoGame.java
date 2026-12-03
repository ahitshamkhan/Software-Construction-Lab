public class VideoGame extends Item {
    private String platform;
    private int maxPlayers;

    public VideoGame(String title, String platform, int maxPlayers, int playingTime) {
        super(title, playingTime);
        this.platform = platform;
        this.maxPlayers = maxPlayers;
    }

    public String getPlatform() {
        return platform;
    }

    public int getMaxPlayers() {
        return maxPlayers;
    }

    @Override
    public void print() {
        System.out.print("game: ");
        super.print();
        System.out.println("    platform: " + platform);
        System.out.println("    max players: " + maxPlayers);
    }
}