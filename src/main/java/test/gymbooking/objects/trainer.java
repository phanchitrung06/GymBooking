package test.gymbooking.objects;

public class trainer {
    private int id;
    private int user_id;
    private String exp;
    private float giatien;

    public trainer() {
    }

    public trainer(int id, int userId, String exp, float giatien) {
        this.id=id;
        this.user_id=userId;
        this.exp=exp;
        this.giatien=giatien;
    }

    //Get
    public int getId() {
        return id;
    }
    public int getUser_id() {
        return user_id;
    }
    public String getExp()
    {
        return exp;
    }
    public float getGiatien()
    {
        return giatien;
    }

    // Set
    public void setId(int id )
    {
        this.id=id;
    }
    public void setUser_id(int id)
    {
        this.user_id=id;
    }
    public void setExp(String exp)
    {
        this.exp=exp;
    }
    public void setGiatien(float giatien)
    {
        this.giatien=giatien;
    }

}
