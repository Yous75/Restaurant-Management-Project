
public class Customer {
    private int customerid;
    private String name;
    private String address;
    private int phone;

    public Customer(int customerid,String name,String address,int phone){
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

    public int getphone(){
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

    public void setPhone(int phone){
        this.phone=phone;
    }




}
