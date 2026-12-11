package com.pharmacy.management.models;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
@Entity
@Table(name = "Stock")
public class Stock {
	 	@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private int drugID;
	    private String drugName;
	    private String drugCategory;
	    private String manufacturer;
	    private String manufacturedDate; 
	    private String expiredDate;
	    private int quantity;
	    private int price;
	    private String drugUse; 
	    private String sideEffect;
	    @Column(unique = true)
	    private String barcode;
        @ManyToOne
        @JoinColumn(name = "supplier_id")
        private Supplier supplier;
		public int getDrugID() {
			return drugID;
		}
		public void setDrugID(int drugID) {
			this.drugID = drugID;
		}
		public String getDrugName() {
			return drugName;
		}
		public void setDrugName(String drugName) {
			this.drugName = drugName;
		}
		public String getDrugCategory() {
			return drugCategory;
		}
		public void setDrugCategory(String drugCategory) {
			this.drugCategory = drugCategory;
		}
		public String getManufacturer() {
			return manufacturer;
		}
		public void setManufacturer(String manufacturer) {
			this.manufacturer = manufacturer;
		}
		public String getManufacturedDate() {
			return manufacturedDate;
		}
		public void setManufacturedDate(String manufacturedDate) {
			this.manufacturedDate = manufacturedDate;
		}
		public String getExpiredDate() {
			return expiredDate;
		}
		public void setExpiredDate(String expiredDate) {
			this.expiredDate = expiredDate;
		}
		public int getQuantity() {
			return quantity;
		}
		public void setQuantity(int quantity) {
			this.quantity = quantity;
		}
		public  int getPrice() {
			return price;
		}
		public void setPrice(int price) {
			this.price = price;
		}
		public String getDrugUse() {
			return drugUse;
		}
		public void setDrugUse(String drugUse) {
			this.drugUse = drugUse;
		}
		public String getSideEffect() {
			return sideEffect;
		}
		public void setSideEffect(String sideEffect) {
			this.sideEffect = sideEffect;
		}
		public String getBarcode() {
			return barcode;
		}
		public void setBarcode(String barcode) {
			this.barcode = barcode;
		}
	public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }
    public Supplier getSupplier() {
        return supplier;
    }	     
}

