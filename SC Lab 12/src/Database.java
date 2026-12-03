import java.util.ArrayList;

public class Database {
    private ArrayList<CD> cds;
    private ArrayList<Video> videos;


    public Database() {
        cds = new ArrayList<>();
        videos = new ArrayList<>();
    }


    public void addCD(CD theCD) {
        cds.add(theCD);
    }


    public void addVideo(Video theVideo) {
        videos.add(theVideo);
    }


    public void list() {
        for (CD cd : cds) {
            cd.print();
            System.out.println();
        }
        for (Video video : videos) {
            video.print();
            System.out.println();
        }
    }
}