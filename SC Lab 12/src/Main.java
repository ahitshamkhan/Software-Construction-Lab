public class Main {
    public static void main(String[] args) {
        CD cd1 = new CD("Abbey Road", "The Beatles", 17, 47);
        CD cd2 = new CD("Thriller", "Michael Jackson", 9, 42);

        Video video1 = new Video("Inception", "Christopher Nolan", 148);
        Video video2 = new Video("The Godfather", "Francis Ford Coppola", 175);

        cd1.setOwn(true);

        Database db = new Database();

        db.addCD(cd1);
        db.addCD(cd2);
        db.addVideo(video1);
        db.addVideo(video2);
        db.list();

        System.out.println("========== TASK 2 ==========");
        CD cd3 = new CD("Dark Side of the Moon", "Pink Floyd", 10, 43);
        Database db2 = new Database();
        db2.addCD(cd3);
        System.out.println("-Before adding comment-");
        db2.list();
        cd3.setComment("Best album ever!");
        System.out.println("-After adding comment-");
        db2.list();

        System.out.println("TASK 3");
        CD cd4 = new CD("Back in Black", "AC/DC", 10, 42);
        System.out.println("Artist: " + cd4.getArtist());
        System.out.println("Tracks: " + cd4.getNumberOfTracks());
        cd4.setComment("Great rock album");
        cd4.setOwn(true);
        System.out.println("Comment: " + cd4.getComment());
        System.out.println("Own it: " + cd4.getOwn());

        cd4.print();
    }
}