package models.person_models;
import abstract_classes.Person;

public class Customer extends Person{

    private int purchaseCount = 0;

    //Diferentes contructos permitem que o usuário seja criado de formas diferentes, inclusive com poucas informações.
    public Customer(String name, String phoneNumber){
        super(name, phoneNumber);
    }
    public Customer(String name, String cpf, String email, String phoneNumber){
        super(name, cpf, email, phoneNumber);
    }
    public Customer(String id, String name, String cpf, String email, String phoneNumber){
        this(id, name, cpf, email, phoneNumber, 0);
    }

    public Customer(String id, String name, String cpf, String email, String phoneNumber, int purchaseCount){
        super(id, name, cpf, email, phoneNumber);
        if(purchaseCount < 0){
            throw new IllegalArgumentException(
                "A quantidade de compras não pode ser negativa"
            );
        }
        this.purchaseCount = purchaseCount;
    }

    public int getPurchaseCount(){
        return purchaseCount;
    }

    public void registerPurchase(){
        purchaseCount++;
    }

    public boolean hasPurchaseHistory() {
        return purchaseCount > 0;
    }

}
