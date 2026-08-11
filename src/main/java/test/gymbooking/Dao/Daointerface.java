package test.gymbooking.Dao;


import test.gymbooking.objects.booking;

import java.util.List;

public interface Daointerface<T> {
    public T them(T t);
    public T capnhat (int id,T t);
    public void xoa (int id);
    public List<T> getAll();
    public T getbyId (int id);

}
