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
    }
}