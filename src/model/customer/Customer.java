package model.customer;

public class Customer {
    private int customerid;
    private String name;
    private String address;
    private String phone;

    public Customer(int customerid,String name,String address,String phone){
        this.address=address;
        this.customerid=customerid;
        this.name=name;
        this.phone=phone;
    }

    public int getCustomerid(){
        return customerid;
    }

   public  String getName(){
        return name;
    }

   public  String getAddress(){
        return address;
    }

    public String getphone(){
        return phone;

    }

   public  void setCustomerid(int customerid){
        this.customerid=customerid;
    }

    public void setName(String name){
        this.name=name;
    }

    public void setAddress(String address){
        this.address=address;
    }

    public void setPhone(String phone){
        this.phone=phone;
    }




}

