package model.menu;

public class MenuDish  implements MenuC {
	private int id_dish;
	private String name_dish;
	private double price_dish;
	private String des_dish ; // it's the description of the dish 
	
	public MenuDish(int id_dish, String name_dish,double price_dish,String des_dish ) {
		this.id_dish=id_dish;
		this.name_dish=name_dish;
		this.price_dish=price_dish;
		this.des_dish=des_dish;
	}
  public int getdish_id() {
	  return id_dish;
  }
  
  @Override  
  public String getname() {
	  return name_dish;
}
  
  public double getprice_dish() {
	  return (double) price_dish;
  }
	  public String getdes_dish() {
		  return des_dish;
}
	  public void setname_dish(String name_dish) {
		  this.name_dish=name_dish;
	  }
	  public void setprice_dish(double price_d) {
		  this.price_dish=price_d;
	  }
	  public void setdes_dish(String des_dish) {
		  this.des_dish=des_dish;
	  }
	  
	  @Override
public String displayC(String blank) {
return (blank +name_dish+blank+blank+price_dish+"DA\n"+ blank +des_dish+".");
}}
	  
	  