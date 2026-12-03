public class Main {
    public static void main(String[] args) {
        CD cd1 = new CD("Abbey Road", "The Beatles", 17, 47);
        CD cd2 = new CD("Thriller", "Michael Jackson", 9, 42);

        Video video1 = new Video("Inception", "Christopher Nolan", 148);
        Video video2 = new Video("The Godfather", "Francis Ford Coppola", 175);

        cd1.setOwn(true);

        Database db = new Database();

        //db.addCD(cd1);
        //db.addCD(cd2);
        //db.addVideo(video1);
        //db.addVideo(video2);
        db.list();

        System.out.println("========== TASK 2 ==========");
        CD cd3 = new CD("Dark Side of the Moon", "Pink Floyd", 10, 43);
        Database db2 = new Database();
        //db2.addCD(cd3);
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

        System.out.println("=TASK 4 =");

        VideoGame game1 = new VideoGame("FIFA 25", "PlayStation 5", 4, 90);
        VideoGame game2 = new VideoGame("Minecraft", "PC", 8, 120);

        // Test VideoGame's own methods
        System.out.println("Platform: " + game1.getPlatform());
        System.out.println("Max players: " + game1.getMaxPlayers());

        // Test inherited methods (from Item)
        game1.setComment("Fun with friends");
        game1.setOwn(true);
        System.out.println("Comment: " + game1.getComment());
        System.out.println("Own it: " + game1.getOwn());
        System.out.println("Game 2 owned? " + game2.getOwn());   // default false

        // Test storing games in the database (with other item types)
        Database db3 = new Database();
        db3.addItem(cd1);
        db3.addItem(video1);
        db3.addItem(game1);
        db3.addItem(game2);

        db3.list();

        System.out.println("========== EXERCISE 8.6 ==========");

        CD cd5 = new CD("Hybrid Theory", "Linkin Park", 12, 38);
        Video video3 = new Video("Interstellar", "Christopher Nolan", 169);

        cd5.printShortSummary();
    }
}