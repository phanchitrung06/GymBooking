package test.gymbooking.objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "trainer")
public class trainer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "user_id")
    private int user_id;

    @Column(name = "exp")
    private String exp;

    @Column(name = "giatien")
    private float giatien;

    public trainer() {
    }

    public trainer(Integer id, int userId, String exp, float giatien) {
        this.id=id;
        this.user_id=userId;
        this.exp=exp;
        this.giatien=giatien;
    }

    //Get
    public Integer getId() {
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
    public void setId(Integer id )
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
