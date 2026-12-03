public class Item {
    private String title;
    private int playingTime;
    private boolean gotIt;
    private String comment;

    public Item(String title, int playingTime) {
        this.title = title;
        this.playingTime = playingTime;
        gotIt = false;
        comment = null;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getComment() {
        return comment;
    }

    public void setOwn(boolean ownIt) {
        gotIt = ownIt;
    }

    public boolean getOwn() {
        return gotIt;
    }

    public String getTitle() {
        return title;
    }

    public void print() {
        System.out.print(title + " (" + playingTime + " mins)");
        if (gotIt) {
            System.out.println("*");
        } else {
            System.out.println();
        }
        System.out.println("    " + comment);
    }
}
