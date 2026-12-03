public class Video extends Item {
    private String director;

    public Video(String title, String director, int playingTime) {
        super(title, playingTime);
        this.director = director;
    }

    public String getDirector() {
        return director;
    }

    @Override
    public void print() {
        System.out.print("video: ");
        super.print();
        System.out.println("    " + director);
    }
}