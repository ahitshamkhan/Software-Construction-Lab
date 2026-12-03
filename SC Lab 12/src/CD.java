public class CD extends Item {
    private String artist;
    private int numberOfTracks;

    public CD(String title, String artist, int numberOfTracks, int playingTime) {
        super(title, playingTime);
        this.artist = artist;
        this.numberOfTracks = numberOfTracks;
    }

    public String getArtist() {
        return artist;
    }

    public int getNumberOfTracks() {
        return numberOfTracks;
    }

    public void printShortSummary() {
        System.out.println("CD titled " + getTitle());
    }


    @Override
    public void print() {
        System.out.print("CD: ");
        super.print();
        System.out.println("    " + artist);
        System.out.println("    tracks: " + numberOfTracks);
    }
}