public class CD {
    private String Title;
    private String Artist;
    private int NumberofTracks;
    private int PlayingTime;
    private boolean Gotit;
    private String Commnent;

    public CD(String title,String artist, int numberofTracks,int playingtime){
        this.Title=title;
        this.Artist=artist;
        this.NumberofTracks=numberofTracks;
        this.PlayingTime=playingtime;
        Gotit=false;
        Commnent=null;
    }

    public void setComment(String comment) {
        this.Commnent = comment;
    }

    public String getComment() {
        return Commnent;
    }

    public void setOwn(boolean ownIt) {
        Gotit = ownIt;
    }

    public boolean getOwn() {
        return Gotit;
    }

    public void print() {
        System.out.print("CD: " + Title + " (" + PlayingTime + " mins)");
        if (Gotit) {
            System.out.println("*");
        } else {
            System.out.println();
        }
        System.out.println("    " + Artist);
        System.out.println("    tracks: " + NumberofTracks);
        System.out.println("    " + Commnent);
    }

}
